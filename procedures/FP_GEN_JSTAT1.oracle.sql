create or replace PROCEDURE "FP_GEN_JSTAT1" (P_JAHR IN NUMBER, P_USER IN VARCHAR, P_RESULT OUT VARCHAR, P_NEUANLAGEN OUT NUMBER)  IS
--
TMP_MODULE VARCHAR(30) := 'FP_GEN_JSTAT1';
C1_FP_V_JAHRESSTATISTIK1      FP_V_JAHRESSTATISTIK1%ROWTYPE;
C2_FP_V_JAHRESSTATISTIK1      FP_V_JAHRESSTATISTIK1%ROWTYPE;
C3_FP_V_JAHRESSTATISTIK1      FP_V_JAHRESSTATISTIK1%ROWTYPE;
--
cursor C1 is select * from DBFP.FP_V_JAHRESSTATISTIK1 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 1  -- FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      and FUNKTION3 = 0  -- ohne Kindergarten
                                      )order by F_FB asc;
--
cursor C2 is select * from DBFP.FP_V_JAHRESSTATISTIK1 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 1  -- FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      and FUNKTION3 = 1  -- nur Kindergarten
                                      )order by F_FB asc;
--
cursor C3 is select * from DBFP.FP_V_JAHRESSTATISTIK1 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 0  -- nicht FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      )order by F_FB asc;  
--
BEGIN
-- zuerst die alten Sätze löschen
		delete from FP_JAHRESSTATISTIK1 where JSS_JAHR = P_JAHR;
-- dann die neuen einfügen:
-- basiert immer auf View FP_V_JAHRESSTATISTIK1
-- kombiniert mit FUNKTIONX aus FB zur Gruppierung
-- 
  open C1;    
  loop 
          fetch C1 into C1_FP_V_JAHRESSTATISTIK1;
          exit when C1%NOTFOUND;
--       
         INSERT INTO FP_JAHRESSTATISTIK1 (
                     ID
                    ,JSS_JAHR
                    ,FOERDERBEREICH
                    ,GESAMTKOSTEN
                    ,ZUWENDUNGSFAEHIG
                    ,B_ZUSCHUSS
                    ,B_DARLEHEN
                    ,B_KONNEXITAET
                    ,E_ZUSCHUSS
                    ,E_DARLEHEN
                    ,E_KONNEXITAET
                    ,FB
                    ,GRUPPE     )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C1_FP_V_JAHRESSTATISTIK1.F_BEZEICHNUNG,1,60)
                     ,C1_FP_V_JAHRESSTATISTIK1.E_GESKOSTEN
                     ,C1_FP_V_JAHRESSTATISTIK1.E_ZWFKOSTEN
                     ,C1_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_Z
                     ,C1_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_D
                     ,C1_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_K
                     ,C1_FP_V_JAHRESSTATISTIK1.A_ERH_Z
                     ,C1_FP_V_JAHRESSTATISTIK1.A_ERH_D
                     ,C1_FP_V_JAHRESSTATISTIK1.A_ERH_K
                     ,C1_FP_V_JAHRESSTATISTIK1.F_FB
                     ,1  );
      end loop;  close C1;
--
  open C2;    
  loop 
          fetch C2 into C2_FP_V_JAHRESSTATISTIK1;
          exit when C2%NOTFOUND;
--         
         INSERT INTO FP_JAHRESSTATISTIK1 (
                     ID
                    ,JSS_JAHR
                    ,FOERDERBEREICH
                    ,GESAMTKOSTEN
                    ,ZUWENDUNGSFAEHIG
                    ,B_ZUSCHUSS
                    ,B_DARLEHEN
                    ,B_KONNEXITAET
                    ,E_ZUSCHUSS
                    ,E_DARLEHEN
                    ,E_KONNEXITAET
                    ,FB
                    ,GRUPPE     )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C2_FP_V_JAHRESSTATISTIK1.F_BEZEICHNUNG,1,60)
                     ,C2_FP_V_JAHRESSTATISTIK1.E_GESKOSTEN
                     ,C2_FP_V_JAHRESSTATISTIK1.E_ZWFKOSTEN
                     ,C2_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_Z
                     ,C2_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_D
                     ,C2_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_K
                     ,C2_FP_V_JAHRESSTATISTIK1.A_ERH_Z
                     ,C2_FP_V_JAHRESSTATISTIK1.A_ERH_D
                     ,C2_FP_V_JAHRESSTATISTIK1.A_ERH_K
                     ,C2_FP_V_JAHRESSTATISTIK1.F_FB
                     ,2  );
      end loop;  close C2;
--
  open C3;    
  loop 
          fetch C3 into C3_FP_V_JAHRESSTATISTIK1;
          exit when C3%NOTFOUND;
--         
         INSERT INTO FP_JAHRESSTATISTIK1 (
                     ID
                    ,JSS_JAHR
                    ,FOERDERBEREICH
                    ,GESAMTKOSTEN
                    ,ZUWENDUNGSFAEHIG
                    ,B_ZUSCHUSS
                    ,B_DARLEHEN
                    ,B_KONNEXITAET
                    ,E_ZUSCHUSS
                    ,E_DARLEHEN
                    ,E_KONNEXITAET
                    ,FB
                    ,GRUPPE     )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C3_FP_V_JAHRESSTATISTIK1.F_BEZEICHNUNG,1,60)
                     ,C3_FP_V_JAHRESSTATISTIK1.E_GESKOSTEN
                     ,C3_FP_V_JAHRESSTATISTIK1.E_ZWFKOSTEN
                     ,C3_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_Z
                     ,C3_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_D
                     ,C3_FP_V_JAHRESSTATISTIK1.B_BZUWENDUNG_K
                     ,C3_FP_V_JAHRESSTATISTIK1.A_ERH_Z
                     ,C3_FP_V_JAHRESSTATISTIK1.A_ERH_D
                     ,C3_FP_V_JAHRESSTATISTIK1.A_ERH_K
                     ,C3_FP_V_JAHRESSTATISTIK1.F_FB
                     ,3  );
      end loop;  close C3;
-- positiv protokollieren und dann alles committen
SELECT count(*) into P_NEUANLAGEN from FP_JAHRESSTATISTIK1 where JSS_JAHR = P_JAHR;
P_RESULT := 'ok';  -- muss so kodiert sein !
INSERT into FP_PROTOKOLL (LOG_ID,LOG_DATE,LOG_MODULE,LOG_GUI_USER,LOG_MESSAGE,LOG_ERROR_MESSAGE)
VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'Statistik I erneuert für Jahr '||P_JAHR||' Neue Zeilen: '||P_NEUANLAGEN, null);
commit;
--
EXCEPTION 
WHEN NO_DATA_FOUND THEN null;
WHEN OTHERS THEN
--negativ protokollieren und rollback
  rollback;
	P_RESULT := SQLCODE||': '||substr(SQLERRM,1,1000);
	P_NEUANLAGEN := 0;
  INSERT into FP_PROTOKOLL (LOG_ID,LOG_DATE,LOG_MODULE,LOG_GUI_USER,LOG_MESSAGE,LOG_ERROR_MESSAGE)
  VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'Fehler: Statistik I nicht erneuert für Jahr '||P_JAHR, P_RESULT);
  commit;
END;