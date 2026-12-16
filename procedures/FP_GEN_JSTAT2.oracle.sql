create or replace PROCEDURE "FP_GEN_JSTAT2" (P_JAHR IN NUMBER, P_USER IN VARCHAR, P_RESULT OUT VARCHAR, P_NEUANLAGEN OUT NUMBER)  IS
--
TMP_MODULE VARCHAR(30) := 'FP_GEN_JSTAT2';
C1_FP_V_JAHRESSTATISTIK2      FP_V_JAHRESSTATISTIK2%ROWTYPE;
C2_FP_V_JAHRESSTATISTIK2      FP_V_JAHRESSTATISTIK2%ROWTYPE;
C3_FP_V_JAHRESSTATISTIK2      FP_V_JAHRESSTATISTIK2%ROWTYPE;
--
--
cursor C1 is select * from DBFP.FP_V_JAHRESSTATISTIK2 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 1  -- FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      and FUNKTION3 = 0  -- ohne Kindergarten
                                      )order by F_FB asc;
--
cursor C2 is select * from DBFP.FP_V_JAHRESSTATISTIK2 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 1  -- FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      and FUNKTION3 = 1  -- nur Kindergarten
                                      )order by F_FB asc;
--
cursor C3 is select * from DBFP.FP_V_JAHRESSTATISTIK2 where F_JAHR = P_JAHR and F_FB in 
  (select FB from FP_FOERDERBEREICHE where FUNKTION1 = 0  -- nicht FAG
                                      and FUNKTION2 = 1  -- Für Jahresstatistik
                                      )order by F_FB asc;  
--
--
BEGIN
-- zuerst die alten Sätze löschen
		delete from FP_JAHRESSTATISTIK2 where JSS_JAHR = P_JAHR;
-- dann die neuen einfügen
-- basiert immer auf View FP_V_JAHRESSTATISTIK2
-- kombiniert mit FUNKTIONX aus FB zur Gruppierung
--
  open C1;    
  loop 
          fetch C1 into C1_FP_V_JAHRESSTATISTIK2;
          exit when C1%NOTFOUND;
--       
         INSERT INTO FP_JAHRESSTATISTIK2 (
                     ID
                     ,JSS_JAHR
                     ,FOERDERBEREICH
                     ,ANZAHL_ABRUFE
                     ,ANZAHL_VN
                     ,ANZAHL_BEWILLIGUNGEN
                     ,VNGESKOSTEN
                     ,ANZAHL_ERST
                     ,A_SU_Z_ERST
                     ,A_SU_K_ERST
                     ,ANZAHL_FOLGE
                     ,A_SU_Z_FOLGE
                     ,A_SU_K_FOLGE
                     ,A_VOR_SU_Z_GESAMT
                     ,A_VOR_SU_K_GESAMT
                     ,ANZAHL_UNBED
                     ,FB
                     ,GRUPPE    )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C1_FP_V_JAHRESSTATISTIK2.F_BEZEICHNUNG,1,60)
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ABRUFE
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_VN
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_BEWILLIGUNGEN
                     ,C1_FP_V_JAHRESSTATISTIK2.V_VNGESKOSTEN
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ERST
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_ERST
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_SU_K_ERST
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_FOLGE
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_FOLGE
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_SU_K_FOLGE
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_VOR_SU_Z_GESAMT
                     ,C1_FP_V_JAHRESSTATISTIK2.V_A_VOR_SU_K_GESAMT
                     ,C1_FP_V_JAHRESSTATISTIK2.V_ANZAHL_UNBED
                     ,C1_FP_V_JAHRESSTATISTIK2.F_FB
                     ,1  );
      end loop;  close C1;
--
  open C2;    
  loop 
          fetch C2 into C2_FP_V_JAHRESSTATISTIK2;
          exit when C2%NOTFOUND;
--       
         INSERT INTO FP_JAHRESSTATISTIK2 (
                     ID
                     ,JSS_JAHR
                     ,FOERDERBEREICH
                     ,ANZAHL_ABRUFE
                     ,ANZAHL_VN
                     ,ANZAHL_BEWILLIGUNGEN
                     ,VNGESKOSTEN
                     ,ANZAHL_ERST
                     ,A_SU_Z_ERST
                     ,A_SU_K_ERST
                     ,ANZAHL_FOLGE
                     ,A_SU_Z_FOLGE
                     ,A_SU_K_FOLGE
                     ,A_VOR_SU_Z_GESAMT
                     ,A_VOR_SU_K_GESAMT
                     ,ANZAHL_UNBED
                     ,FB
                     ,GRUPPE    )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C2_FP_V_JAHRESSTATISTIK2.F_BEZEICHNUNG,1,60)
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ABRUFE
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_VN
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_BEWILLIGUNGEN
                     ,C2_FP_V_JAHRESSTATISTIK2.V_VNGESKOSTEN
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ERST
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_ERST
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_SU_K_ERST
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_FOLGE
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_FOLGE
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_SU_K_FOLGE
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_VOR_SU_Z_GESAMT
                     ,C2_FP_V_JAHRESSTATISTIK2.V_A_VOR_SU_K_GESAMT
                     ,C2_FP_V_JAHRESSTATISTIK2.V_ANZAHL_UNBED
                     ,C2_FP_V_JAHRESSTATISTIK2.F_FB
                     ,2  );
      end loop;  close C2;
--
  open C3;    
  loop 
          fetch C3 into C3_FP_V_JAHRESSTATISTIK2;
          exit when C3%NOTFOUND;
--       
         INSERT INTO FP_JAHRESSTATISTIK2 (
                     ID
                     ,JSS_JAHR
                     ,FOERDERBEREICH
                     ,ANZAHL_ABRUFE
                     ,ANZAHL_VN
                     ,ANZAHL_BEWILLIGUNGEN
                     ,VNGESKOSTEN
                     ,ANZAHL_ERST
                     ,A_SU_Z_ERST
                     ,A_SU_K_ERST
                     ,ANZAHL_FOLGE
                     ,A_SU_Z_FOLGE
                     ,A_SU_K_FOLGE
                     ,A_VOR_SU_Z_GESAMT
                     ,A_VOR_SU_K_GESAMT
                     ,ANZAHL_UNBED
                     ,FB
                     ,GRUPPE    )
          VALUES   (  FP_S_JSS.nextval
                     ,P_JAHR
                     ,substr(C3_FP_V_JAHRESSTATISTIK2.F_BEZEICHNUNG,1,60)
                     ,C3_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ABRUFE
                     ,C3_FP_V_JAHRESSTATISTIK2.V_ANZAHL_VN
                     ,C3_FP_V_JAHRESSTATISTIK2.V_ANZAHL_BEWILLIGUNGEN
                     ,C3_FP_V_JAHRESSTATISTIK2.V_VNGESKOSTEN
                     ,C3_FP_V_JAHRESSTATISTIK2.V_ANZAHL_ERST
                     ,C3_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_ERST
                     ,C3_FP_V_JAHRESSTATISTIK2.V_A_SU_K_ERST
                     ,C3_FP_V_JAHRESSTATISTIK2.V_ANZAHL_FOLGE
                     ,C3_FP_V_JAHRESSTATISTIK2.V_A_SU_Z_FOLGE
                     ,C3_FP_V_JAHRESSTATISTIK2.V_A_SU_K_FOLGE
                     ,0
                     ,0
                     ,0
                     ,C3_FP_V_JAHRESSTATISTIK2.F_FB
                     ,3  );
      end loop;  close C3;
-- positiv protokollieren und dann alles committen
SELECT count(*) into P_NEUANLAGEN from FP_JAHRESSTATISTIK2 where JSS_JAHR = P_JAHR;
P_RESULT := 'ok';  -- muss so kodiert sein !
INSERT into FP_PROTOKOLL (LOG_ID,LOG_DATE,LOG_MODULE,LOG_GUI_USER,LOG_MESSAGE,LOG_ERROR_MESSAGE)
VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'Statistik II erneuert für Jahr '||P_JAHR||' Neue Zeilen: '||P_NEUANLAGEN, null);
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
  VALUES  (FP_S_LOG.nextval, sysdate, TMP_MODULE, P_USER, 'Fehler: Statistik II nicht erneuert für Jahr '||P_JAHR, P_RESULT);
  commit;
END;