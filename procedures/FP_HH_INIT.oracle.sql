create or replace PROCEDURE "FP_HH_INIT" (P_JAHR IN NUMBER, P_USER IN VARCHAR, P_RESULT OUT VARCHAR, P_NEUANLAGEN OUT NUMBER)  IS
--
-- Ziel:  Anlegen neuer Records für ein Haushaltsjahr. 
--        Nur Inserts in dieser Prozedur
TMP_MODULE VARCHAR(30) := 'FP_HH_INIT';
C1_PROJEKTE      FP_PROJEKTE%ROWTYPE;
--
TMP_ZAEHLER_EXIST NUMBER(10);
TMP_ZAEHLER   NUMBER(10);
TMP_JAHRMONAT varchar(6);
TMP_STADTBEZIRKSLISTE varchar(3);
TMP_ISTKOSTEN number(10);
TMP_GESKOSTEN number(10);
TMP_BAUSTAND number(10,2);
TMP_MITTELEINPLANUNG number(10);
TMP_BEW_Z_AKTJAHR number(10);
TMP_BEW_Z_ALTJAHR number(10);
TMP_ERH_Z_AKTJAHR number(10);
TMP_ERH_Z_ALTJAHR number(10);
--
--
-- CURSOR C1 über alle Projekte mit folgenden Kriterien:
-- Projekt noch nicht existent in Haushaltsplanung für dieses Jahr
-- Erstantrag E vorhanden  und  nicht FOB 1
-- und
-- VNDAT offen oder HHJAHR/Vorjahr oder
-- Bewilligung oder Auszahlung im HHJAHR mit > 0
-- 
cursor C1 is
SELECT * FROM FP_PROJEKTE P
WHERE  NOT exists
      (select 1 from FP_HHPLAN H where
               H.PRO_PROJNR = P.PROJNR  and
               H.HHJ_JAHR = P_JAHR)
      AND EXISTS
      (select 1 from FP_ANTRAEGE A where 
                   A.PRO_PROJNR = P.PROJNR  and
                   a.antragstyp = 'E') 
      AND p.fob_fb <> 1
      AND
      (
      P.VNDAT is null 
        OR
      to_char(P.VNDAT,'YYYY') = P_JAHR 
        OR
      to_char(P.VNDAT,'YYYY') = P_JAHR -1 
        OR EXISTS
      (Select 1 from FP_ABRUFE A WHERE 
                A.PRO_PROJNR = P.PROJNR  and
                (to_char(A.ERH_DATUM,'YYYY') = P_JAHR) and ERH_Z > 0)
        OR EXISTS
      (Select 1 from FP_BEWILLIGUNGEN B WHERE 
                B.PRO_PROJNR = P.PROJNR  and
                (to_char(B.BDATUM,'YYYY') = P_JAHR) and b.bzuwendung_z > 0)
      )
;
--
BEGIN
-- ermitteln, wieviele Sätze in diesem HHJHAR schon vorhanden sind
SELECT count(*) into TMP_ZAEHLER_EXIST from FP_HHPLAN where HHJ_JAHR = P_JAHR;
--
OPEN C1;    
  loop 
          fetch C1 into C1_PROJEKTE;
          exit when C1%NOTFOUND;
--
TMP_ZAEHLER := 0;
TMP_JAHRMONAT := null;
TMP_STADTBEZIRKSLISTE := null;
TMP_ISTKOSTEN := 0;
TMP_GESKOSTEN := 0;
TMP_BAUSTAND := 0;
TMP_MITTELEINPLANUNG := 0;
TMP_ERH_Z_AKTJAHR := 0;
TMP_ERH_Z_ALTJAHR := 0;
TMP_BEW_Z_AKTJAHR := 0;
TMP_BEW_Z_ALTJAHR := 0;
--
--
-- ------------------------------------------------------------------------
-- Stadtbezirksliste ermitteln
--
IF C1_PROJEKTE.BEZ_STADTBEZIRK is not null THEN
   select min(L.lna_kurzbez) into TMP_STADTBEZIRKSLISTE
   FROM fp_stadtbezirkslisten L
   WHERE    C1_PROJEKTE.BEZ_STADTBEZIRK  = l.bez_stadtbezirk;
END IF;
-- ------------------------------------------------------------------------
-- Mitteleinplanung ermitteln
--
SELECT NVL(SUM(NVL(B_GESZUWENDUNGEN,0)),0) into TMP_MITTELEINPLANUNG
      from FP_V_MITTELEINPLANUNG M where
      M.B_PROJNR = C1_PROJEKTE.PROJNR; 
-- -----------------------------------------------------------------------
-- Bewilligungen ermitteln
-- 1. alte Jahre
SELECT NVL(SUM(NVL(B.BZUWENDUNG_Z,0)),0) into TMP_BEW_Z_ALTJAHR  
    from FP_BEWILLIGUNGEN B WHERE 
    B.PRO_PROJNR = C1_PROJEKTE.PROJNR  and
    to_char(B.BDATUM,'YYYY') < P_JAHR
;
-- 2. Planungsjahr
SELECT NVL(SUM(NVL(B.BZUWENDUNG_Z,0)),0) into TMP_BEW_Z_AKTJAHR  
    from FP_BEWILLIGUNGEN B WHERE 
    B.PRO_PROJNR = C1_PROJEKTE.PROJNR  and
    to_char(B.BDATUM,'YYYY') = P_JAHR
;
-- -----------------------------------------------------------------------
-- erhaltene Zuwendungen ermitteln
-- 1. alte Jahre
SELECT NVL(SUM(NVL(ERH_Z,0)),0) into TMP_ERH_Z_ALTJAHR  from FP_ABRUFE WHERE 
PRO_PROJNR = C1_PROJEKTE.PROJNR  and
to_char(ERH_DATUM,'YYYY') < P_JAHR
;
-- 2. Planungsjahr
SELECT NVL(SUM(NVL(ERH_Z,0)),0) into TMP_ERH_Z_AKTJAHR  from FP_ABRUFE WHERE 
PRO_PROJNR = C1_PROJEKTE.PROJNR  and
to_char(ERH_DATUM,'YYYY') = P_JAHR
;
-- ------------------------------------------------------------------------
-- BAUSTAND ermitteln
-- 1. letzte Istkosten ermitteln falls vorhanden
SELECT  MAX(TO_CHAR(I.JAHR||lpad(I.MONAT,2,0)))   INTO   tmp_jahrmonat
    FROM FP_PROJEKTISTKOSTEN I
    WHERE I.PRO_PROJNR = C1_PROJEKTE.PROJNR  and exists
          (select 1 from FP_PROJEKTISTKOSTEN Y where
           Y.PRO_PROJNR = C1_PROJEKTE.PROJNR) ;
IF TMP_JAHRMONAT is not null then 
SELECT ISTKOSTEN INTO TMP_ISTKOSTEN
       FROM FP_PROJEKTISTKOSTEN I
    WHERE I.PRO_PROJNR = C1_PROJEKTE.PROJNR and TO_CHAR(I.JAHR||lpad(I.MONAT,2,0)) = TMP_JAHRMONAT;
END IF;
-- 2. Beantragte Gesamtkosten und vorauss. Zuwendung lt. Erstantrag einlesen falls vorhanden
select count(*) into tmp_zaehler from FP_V_PROJEKTERSTANTRAG A WHERE A.P_PROJNR = C1_PROJEKTE.PROJNR;
IF tmp_zaehler > 0 then
SELECT nvl(A1_GESKOSTEN,0) INTO  TMP_GESKOSTEN
   FROM FP_V_PROJEKTERSTANTRAG A  WHERE 
   A.P_PROJNR = C1_PROJEKTE.PROJNR   and rownum = 1;
END IF;
-- 3. BAUSTAND errechnen(%)
IF TMP_ISTKOSTEN > 0  and TMP_GESKOSTEN > 0 then
	 TMP_BAUSTAND := round((TMP_ISTKOSTEN/(TMP_GESKOSTEN/100)),2);
END IF;
IF TMP_BAUSTAND > 100 then TMP_BAUSTAND := 100; END IF;
--
-- ------------------------------------------------------------------------

INSERT INTO FP_HHPLAN (
 HHJ_JAHR
,FIPO
,PRO_PROJNR
,P_PSTRASSE
,P_PNAME
,P_FOB_FB
,P_BEZ_STADTBEZIRK
,P_LNA_KURZBEZ
,P_VNDAT
,MITTELEINPLANUNG
,BEWILLIGUNG_VOJ
,BEWILLIGUNG_HHJ
,ERHALTEN_VOJ
,ERHALTEN_HHJ
,BAUSTANDAKTUELL
,AN
,N1
,N2
,ANLAGEDATUM
,ANLAGEVON
)

          VALUES   (  P_JAHR
                     ,nvl(C1_PROJEKTE.FIPO,'0000.000.0000.0')
                     ,C1_PROJEKTE.PROJNR
                     ,C1_PROJEKTE.PSTRASSE
                     ,C1_PROJEKTE.PNAME
                     ,C1_PROJEKTE.FOB_FB
                     ,C1_PROJEKTE.BEZ_STADTBEZIRK
                     ,TMP_STADTBEZIRKSLISTE
                     ,C1_PROJEKTE.VNDAT
                     ,TMP_MITTELEINPLANUNG
                     ,round((TMP_BEW_Z_ALTJAHR),0) -- Bew in alten Jahren 
                     ,round((TMP_BEW_Z_AKTJAHR),0) -- Bew im HH-Jahr
                     ,round((TMP_ERH_Z_ALTJAHR),0) -- Zuw in alten Jahren 
                     ,round((TMP_ERH_Z_AKTJAHR),0) -- Zuw im HH-Jahr
                     ,nvl(TMP_BAUSTAND,0)
                     ,0
                     ,0
                     ,0
                     ,sysdate
                     ,P_USER
                     ) ;
end loop;  close C1;
--
-- positiv protokollieren und dann alles committen
SELECT count(*) - TMP_ZAEHLER_EXIST into P_NEUANLAGEN from FP_HHPLAN where HHJ_JAHR = P_JAHR;
P_RESULT := 'ok';  -- muss so kodiert sein !
INSERT into FP_PROTOKOLL (LOG_ID,LOG_DATE,LOG_MODULE,LOG_GUI_USER,LOG_MESSAGE,LOG_ERROR_MESSAGE)
VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'HH eingefügt für Jahr '||P_JAHR||' Neue Zeilen: '||P_NEUANLAGEN, null);
commit;
--
EXCEPTION 
--WHEN NO_DATA_FOUND THEN null;
WHEN OTHERS THEN
--negativ protokollieren und rollback
  rollback;
	P_RESULT := SQLCODE||': '||substr(SQLERRM,1,1000);
	P_NEUANLAGEN := 0;
  INSERT into FP_PROTOKOLL (LOG_ID,LOG_DATE,LOG_MODULE,LOG_GUI_USER,LOG_MESSAGE,LOG_ERROR_MESSAGE)
  VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'Fehler: HH nicht eingefügt für Jahr '||P_JAHR, P_RESULT);
  commit;
END;