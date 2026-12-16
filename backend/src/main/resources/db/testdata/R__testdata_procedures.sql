/*
----------------------------------------
------- TEST DATA FOR PROCEDURES -------
----------------------------------------
Extends R__testdata.sql and must run after it (Flyway orders repeatables by description: "testdata" < "testdata procedures").
Adds only its own projects (projnr '11259NN', NN = FB), so it deletes and re-inserts them instead of truncating.

fp_gen_jstat1/2/3(2025, ...) must produce these rows, in this id order:
  gruppe 1 (FAG ohne KIGA): fb 6, fb 13
  gruppe 2 (FAG mit KIGA):  fb 12, fb 16
  gruppe 3 (nicht FAG):     fb 3, fb 11, fb 15
  not included:             fb 8 (FAG, but not in Jahresstatistik), fb 14 (not in Jahresstatistik)
Each project added here has, all in 2025: 1 Erstantrag (with Unbedenklichkeit), 1 Folgeantrag, 1 VN,
1 positive Bewilligung, 1 negative Bewilligung (Mittelverfall) and 1 Abruf.
Its amounts are multiples of the FB number N; fb 11 also carries 2025 data from R__testdata.sql (Erstanträge
3325101, 3225101, 1125101 and Abruf of 3225101), shown as "fb 11:".

jahresstatistik1:
  gesamtkosten N*100000 (fb 11: 2600000), zuwendungsfaehig N*50000 (fb 11: 1300000),
  b_zuschuss N*8000, b_darlehen N*800, b_konnexitaet N*80   (Bewilligung N*10000/1000/100 minus N*2000/200/20)
  e_zuschuss N*5000 (fb 11: 180000), e_darlehen N*500, e_konnexitaet N*50

jahresstatistik2:
  anzahl_abrufe 1, anzahl_vn 1, anzahl_bewilligungen 2, vngeskosten N*90000,
  anzahl_erst 1 (fb 11: 4), a_su_z_erst N*10000 (fb 11: 860000), a_su_k_erst N*100,
  anzahl_folge 1, a_su_z_folge N*3000, a_su_k_folge N*30,
  a_vor_su_z_gesamt N*20000, a_vor_su_k_gesamt N*200, anzahl_unbed 1
  gruppe 3 always has a_vor_su_z_gesamt, a_vor_su_k_gesamt and anzahl_unbed = 0 (as in the Oracle original).

jahresstatistik3:
  bzuwendung_z_plus N*10000, bzuwendung_d_plus N*1000, bzuwendung_k_plus N*100,
  bzuwendung_z_minus -N*2000, bzuwendung_d_minus -N*200, bzuwendung_k_minus -N*20,
  erh_z N*5000 (fb 11: 180000), erh_d N*500, erh_k N*50

fp_hh_init(2025, ...) uses the projects '11258NN' (fb 1 and 5, both outside the Jahresstatistik):
  1125801 fb 1                                   -> not included (fb 1)
  1125802 no Erstantrag                          -> not included
  1125803 vndat 2020, nothing in 2025            -> not included
  1125804 vndat 2024 (= Vorjahr)                 -> fipo 1234.567.8901.2, p_lna_kurzbez SL2, mitteleinplanung 90000,
                                                    bewilligung_voj 50000, bewilligung_hhj 20000,
                                                    erhalten_voj 30000, erhalten_hhj 10000,
                                                    baustandaktuell 30.00 (last Istkosten 2025/02 60000 of 200000)
  1125805 vndat 2019, Abruf with erh_z > 0 in 2025 -> fipo 0000.000.0000.0, p_lna_kurzbez SL2 (min of SL2),
                                                    mitteleinplanung 0, erhalten_hhj 5000,
                                                    baustandaktuell 100.00 (300000 of 100000, capped)
  1125806 vndat 2019, Bewilligung > 0 in 2025    -> p_lna_kurzbez NULL, mitteleinplanung 15000, bewilligung_hhj 15000,
                                                    baustandaktuell 0.33 (1000 of 300000)
  1125807 vndat 2019, only Bewilligung < 0 and Abruf with erh_z = 0 in 2025 -> not included
  It also inserts all projects of R__testdata.sql except 3225101 and 3325101 (already in hhplan 2025) and all
  '11259NN' projects above (vndat 2025): 19 rows in total.

fp_hh_update(2025, ...) run before fp_hh_init updates the 4 existing hhplan rows of 2025 (all values are stale)
and keeps an, n1, n2 and notizen:
  3225101 -> fipo 0000.000.0000.0, p_bez_stadtbezirk 1, p_lna_kurzbez SL1, mitteleinplanung 125000, erhalten_hhj 125000,
             everything else 0
  3325101 -> fipo 0000.000.0000.0, p_bez_stadtbezirk 1, p_lna_kurzbez SL1, everything else 0
  1125801 -> fipo 0000.000.0000.0, p_lna_kurzbez SL1, everything else 0 (updated although fp_hh_init skips fb 1)
  1125803 -> fipo 0000.000.0000.0, p_lna_kurzbez SL1, p_vndat 2020-06-01, mitteleinplanung 7000, bewilligung_voj 7000,
             baustandaktuell 25.00 (Istkosten 25000 of 100000)
Run after fp_hh_init it updates all 23 rows of 2025 to the values fp_hh_init calculates.
*/

-- fb 11 (nicht FAG, KIGA) goes into the Jahresstatistik, so the existing projects of R__testdata.sql show up in gruppe 3
UPDATE foerderbereiche SET jahresstatistik = TRUE WHERE fb = 11;

DELETE FROM hhplan WHERE pro_projnr LIKE '11258__' OR pro_projnr LIKE '11259__';
DELETE FROM projektistkosten WHERE pro_projnr LIKE '11258__' OR pro_projnr LIKE '11259__';
DELETE FROM abrufe WHERE pro_projnr LIKE '11258__' OR pro_projnr LIKE '11259__';
DELETE FROM bewilligungen WHERE pro_projnr LIKE '11258__' OR pro_projnr LIKE '11259__';
DELETE FROM antraege WHERE pro_projnr LIKE '11258__' OR pro_projnr LIKE '11259__';
DELETE FROM projekte WHERE projnr LIKE '11258__' OR projnr LIKE '11259__';

CREATE TEMPORARY TABLE tmp_testdata_fb AS
SELECT fb, '11259' || LPAD(fb::TEXT, 2, '0') AS projnr
FROM (VALUES (3), (6), (8), (11), (12), (13), (15), (16)) AS t(fb);

INSERT INTO projekte (projnr, fob_fb, kur_kurzbez, uas_ua, jahr, lfdnr1, lfdnr2, pname, vndat, vnkosten, anlagevon)
SELECT projnr, fb, 'KB1', '11', '25', '9', LPAD(fb::TEXT, 2, '0'), 'Statistikprojekt FB ' || fb, DATE '2025-09-01',
       fb * 90000, 'Test-User'
FROM tmp_testdata_fb;

INSERT INTO antraege (pro_projnr, antragsdatum, antragstyp, geskosten, zwfkosten, a_su_z, a_su_d, a_su_k,
                      b_vor_su_z, b_vor_su_d, b_vor_su_k, unbeddat, anlagevon)
SELECT projnr, DATE '2025-02-01', 'E'::antraege_antragstyp, fb * 100000, fb * 50000, fb * 10000, fb * 1000, fb * 100,
       fb * 20000, fb * 2000, fb * 200, DATE '2025-03-01', 'Test-User'
FROM tmp_testdata_fb
UNION ALL
SELECT projnr, DATE '2025-08-01', 'F', fb * 100000, fb * 50000, fb * 3000, fb * 300, fb * 30, 0, 0, 0, NULL,
       'Test-User'
FROM tmp_testdata_fb;

INSERT INTO bewilligungen (pro_projnr, bdatum, afsatz, bfsatz, bzwfkosten, bzuwendung_z, bzuwendung_d, bzuwendung_k,
                           bzuwart, geszuwendungen, geskonnex, anlagevon)
SELECT projnr, DATE '2025-04-01', 0, 20, fb * 50000, fb * 10000, fb * 1000, fb * 100, 'G'::bewilligungen_bzuwart,
       fb * 11000, fb * 100, 'Test-User'
FROM tmp_testdata_fb
UNION ALL
SELECT projnr, DATE '2025-10-01', 0, 20, 0, fb * -2000, fb * -200, fb * -20, 'V', fb * 8800, fb * 80, 'Test-User'
FROM tmp_testdata_fb;

INSERT INTO abrufe (pro_projnr, abruf_z, abruf_d, abruf_k, abruf_datum, erh_z, erh_d, erh_k, erh_datum, anlagevon)
SELECT projnr, fb * 5000, fb * 500, fb * 50, DATE '2025-06-01', fb * 5000, fb * 500, fb * 50, DATE '2025-06-15',
       'Test-User'
FROM tmp_testdata_fb;

DROP TABLE tmp_testdata_fb;

-- projects for fp_hh_init (see header)
INSERT INTO projekte (projnr, fob_fb, kur_kurzbez, uas_ua, jahr, lfdnr1, lfdnr2, pname, pstrasse, bez_stadtbezirk, vndat,
                      fipo, anlagevon)
VALUES ('1125801', 1, 'KB1', '11', '25', '8', '01', 'HH-Projekt FB 1', 'Teststraße 1', 1, NULL, NULL, 'Test-User'),
       ('1125802', 5, 'KB1', '11', '25', '8', '02', 'HH-Projekt ohne Erstantrag', 'Teststraße 2', 1, NULL, NULL,
        'Test-User'),
       ('1125803', 5, 'KB1', '11', '25', '8', '03', 'HH-Projekt VN 2020', 'Teststraße 3', 1, DATE '2020-06-01', NULL,
        'Test-User'),
       ('1125804', 5, 'KB1', '11', '25', '8', '04', 'HH-Projekt VN Vorjahr', 'Teststraße 4', 2, DATE '2024-05-01',
        '1234.567.8901.2', 'Test-User'),
       ('1125805', 5, 'KB1', '11', '25', '8', '05', 'HH-Projekt Abruf', 'Teststraße 5', 3, DATE '2019-06-01', NULL,
        'Test-User'),
       ('1125806', 5, 'KB1', '11', '25', '8', '06', 'HH-Projekt Bewilligung', 'Teststraße 6', NULL, DATE '2019-06-01',
        NULL, 'Test-User'),
       ('1125807', 5, 'KB1', '11', '25', '8', '07', 'HH-Projekt nur negative Beträge', 'Teststraße 7', 1,
        DATE '2019-06-01', NULL, 'Test-User');

INSERT INTO antraege (pro_projnr, antragsdatum, antragstyp, geskosten, zwfkosten, a_su_z, a_su_d, a_su_k,
                      b_vor_su_z, b_vor_su_d, b_vor_su_k, anlagevon)
VALUES ('1125801', DATE '2023-01-10', 'E', 100000, 50000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125802', DATE '2023-01-10', 'F', 100000, 50000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125803', DATE '2018-01-10', 'E', 100000, 50000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125804', DATE '2022-01-10', 'E', 200000, 100000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125805', DATE '2018-01-10', 'E', 100000, 50000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125806', DATE '2018-01-10', 'E', 300000, 150000, 0, 0, 0, 0, 0, 0, 'Test-User'),
       ('1125807', DATE '2018-01-10', 'E', 100000, 50000, 0, 0, 0, 0, 0, 0, 'Test-User');

-- in id order: the 2025 Bewilligung of 1125804 is its latest one and therefore its Mitteleinplanung
INSERT INTO bewilligungen (pro_projnr, ant_id, bdatum, afsatz, bfsatz, bzwfkosten, bzuwendung_z, bzuwendung_d,
                           bzuwendung_k, bzuwart, geszuwendungen, geskonnex, anlagevon)
SELECT b.projnr, a.id, b.bdatum, 0, 50, 100000, b.z, 0, 0, b.art::bewilligungen_bzuwart, b.ges, 0, 'Test-User'
FROM (VALUES (1, '1125804', DATE '2024-03-01', 50000, 'T', 70000),
             (2, '1125804', DATE '2025-03-01', 20000, 'T', 90000),
             (3, '1125806', DATE '2025-03-01', 15000, 'G', 15000),
             (4, '1125807', DATE '2025-03-01', -5000, 'V', 0),
             (5, '1125803', DATE '2023-03-01', 7000, 'G', 7000)) AS b(nr, projnr, bdatum, z, art, ges)
         JOIN antraege a ON a.pro_projnr = b.projnr AND a.antragstyp = 'E'
ORDER BY b.nr;

INSERT INTO abrufe (pro_projnr, abruf_z, abruf_d, abruf_k, abruf_datum, erh_z, erh_d, erh_k, erh_datum, anlagevon)
VALUES ('1125804', 30000, 0, 0, DATE '2024-06-01', 30000, 0, 0, DATE '2024-06-15', 'Test-User'),
       ('1125804', 10000, 0, 0, DATE '2025-06-01', 10000, 0, 0, DATE '2025-06-15', 'Test-User'),
       ('1125805', 5000, 0, 0, DATE '2025-06-01', 5000, 0, 0, DATE '2025-06-15', 'Test-User'),
       ('1125807', 0, 0, 0, DATE '2025-06-01', 0, 0, 0, DATE '2025-06-15', 'Test-User');

INSERT INTO projektistkosten (pro_projnr, jahr, monat, istkosten)
VALUES ('1125804', 2024, 11, 40000),
       ('1125804', 2024, 12, 50000),
       ('1125804', 2025, 2, 60000),
       ('1125805', 2025, 1, 300000),
       ('1125806', 2025, 1, 1000),
       ('1125803', 2025, 3, 25000);

-- existing hhplan rows with stale values for fp_hh_update (see header)
INSERT INTO hhplan (hhj_jahr, fipo, pro_projnr, p_pstrasse, p_pname, p_fob_fb, p_bez_stadtbezirk, p_lna_kurzbez,
                    p_vndat, mitteleinplanung, bewilligung_voj, bewilligung_hhj, erhalten_voj, erhalten_hhj,
                    baustandaktuell, an, n1, n2, notizen, anlagevon)
VALUES (2025, '9999.999.9999.9', '1125801', 'Alt', 'Alt', 2, 3, 'XX', DATE '2001-01-01', 1, 2, 3, 4, 5, 6, 111, 222,
        333, 'bleibt erhalten', 'Test-User'),
       (2025, '9999.999.9999.9', '1125803', 'Alt', 'Alt', 2, 3, 'XX', DATE '2001-01-01', 1, 2, 3, 4, 5, 6, 444, 555,
        666, NULL, 'Test-User');
