--------------------------------------------------------
--  fp_hh_init
--------------------------------------------------------

-- Legt für ein Haushaltsjahr die Haushaltsplanung (hhplan) aller Projekte an, die dort noch fehlen. Nur Inserts.
CREATE OR REPLACE FUNCTION fp_hh_init(p_jahr NUMERIC, p_user VARCHAR) RETURNS INTEGER
    LANGUAGE plpgsql AS
$$
DECLARE
    v_neuanlagen INTEGER;
BEGIN
    INSERT INTO hhplan (hhj_jahr, fipo, pro_projnr, p_pstrasse, p_pname, p_fob_fb, p_bez_stadtbezirk, p_lna_kurzbez,
                        p_vndat, mitteleinplanung, bewilligung_voj, bewilligung_hhj, erhalten_voj, erhalten_hhj,
                        baustandaktuell, an, n1, n2, anlagevon)
    SELECT p_jahr,
           COALESCE(p.fipo, '0000.000.0000.0'),
           p.projnr,
           p.pstrasse,
           p.pname,
           p.fob_fb,
           p.bez_stadtbezirk,
           (SELECT MIN(l.lna_kurzbez) FROM stadtbezirkslisten l WHERE l.bez_stadtbezirk = p.bez_stadtbezirk),
           p.vndat,
           -- ::NUMERIC(10) wie die NUMBER(10)-Variablen im Oracle-Original (Rundung, Überlauf)
           (SELECT COALESCE(SUM(COALESCE(m.b_geszuwendungen, 0)), 0)
            FROM v_mitteleinplanung m
            WHERE m.b_projnr = p.projnr)::NUMERIC(10),
           (SELECT COALESCE(SUM(COALESCE(b.bzuwendung_z, 0)), 0)
            FROM bewilligungen b
            WHERE b.pro_projnr = p.projnr
              AND EXTRACT(YEAR FROM b.bdatum) < p_jahr)::NUMERIC(10),
           (SELECT COALESCE(SUM(COALESCE(b.bzuwendung_z, 0)), 0)
            FROM bewilligungen b
            WHERE b.pro_projnr = p.projnr
              AND EXTRACT(YEAR FROM b.bdatum) = p_jahr)::NUMERIC(10),
           (SELECT COALESCE(SUM(COALESCE(a.erh_z, 0)), 0)
            FROM abrufe a
            WHERE a.pro_projnr = p.projnr
              AND EXTRACT(YEAR FROM a.erh_datum) < p_jahr)::NUMERIC(10),
           (SELECT COALESCE(SUM(COALESCE(a.erh_z, 0)), 0)
            FROM abrufe a
            WHERE a.pro_projnr = p.projnr
              AND EXTRACT(YEAR FROM a.erh_datum) = p_jahr)::NUMERIC(10),
           -- Baustand in %: letzte Istkosten / Gesamtkosten lt. Erstantrag, höchstens 100
           CASE
               WHEN k.istkosten > 0 AND k.geskosten > 0
                   THEN LEAST(ROUND(k.istkosten / (k.geskosten / 100), 2), 100)
               ELSE 0
               END,
           0,
           0,
           0,
           p_user
    FROM projekte p
             CROSS JOIN LATERAL (SELECT
                                     -- letzter Monat wie im Original über den String JAHR||MM ermittelt
                                     COALESCE((SELECT i.istkosten
                                               FROM projektistkosten i
                                               WHERE i.pro_projnr = p.projnr
                                               ORDER BY i.jahr::TEXT || LPAD(i.monat::TEXT, 2, '0') DESC
                                               LIMIT 1), 0)::NUMERIC(10) AS istkosten,
                                     COALESCE((SELECT a.a1_geskosten
                                               FROM v_projekterstantrag a
                                               WHERE a.p_projnr = p.projnr
                                               LIMIT 1), 0)::NUMERIC(10) AS geskosten) k
    WHERE NOT EXISTS (SELECT 1 FROM hhplan h WHERE h.pro_projnr = p.projnr AND h.hhj_jahr = p_jahr)
      AND EXISTS (SELECT 1 FROM antraege a WHERE a.pro_projnr = p.projnr AND a.antragstyp = 'E')
      AND p.fob_fb <> 1
      AND (p.vndat IS NULL
        OR EXTRACT(YEAR FROM p.vndat) IN (p_jahr, p_jahr - 1)
        OR EXISTS (SELECT 1
                   FROM abrufe a
                   WHERE a.pro_projnr = p.projnr
                     AND EXTRACT(YEAR FROM a.erh_datum) = p_jahr
                     AND a.erh_z > 0)
        OR EXISTS (SELECT 1
                   FROM bewilligungen b
                   WHERE b.pro_projnr = p.projnr
                     AND EXTRACT(YEAR FROM b.bdatum) = p_jahr
                     AND b.bzuwendung_z > 0));

    GET DIAGNOSTICS v_neuanlagen = ROW_COUNT;
    RETURN v_neuanlagen;
END;
$$;

COMMENT ON FUNCTION fp_hh_init(NUMERIC, VARCHAR) IS 'Legt die Haushaltsplanung eines Jahres für alle noch fehlenden Projekte an und liefert die Anzahl der neuen Zeilen. Fehler werden als Exception geworfen (Rollback durch den Aufrufer).';
