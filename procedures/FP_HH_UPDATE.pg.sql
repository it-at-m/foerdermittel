--------------------------------------------------------
--  fp_hh_update
--------------------------------------------------------

-- Aktualisiert die bestehende Haushaltsplanung (hhplan) eines Jahres aus den Projektdaten. Nur Updates.
-- Die Berechnungen sind dieselben wie in fp_hh_init.
CREATE OR REPLACE FUNCTION fp_hh_update(p_jahr NUMERIC, p_user VARCHAR) RETURNS INTEGER
    LANGUAGE plpgsql AS
$$
DECLARE
    v_aenderungen INTEGER;
BEGIN
    UPDATE hhplan h
    SET fipo              = COALESCE(p.fipo, '0000.000.0000.0'),
        p_pstrasse        = p.pstrasse,
        p_pname           = p.pname,
        p_fob_fb          = p.fob_fb,
        p_bez_stadtbezirk = p.bez_stadtbezirk,
        p_lna_kurzbez     = w.lna_kurzbez,
        p_vndat           = p.vndat,
        mitteleinplanung  = w.mitteleinplanung,
        bewilligung_voj   = w.bewilligung_voj,
        bewilligung_hhj   = w.bewilligung_hhj,
        erhalten_voj      = w.erhalten_voj,
        erhalten_hhj      = w.erhalten_hhj,
        -- Baustand in %: letzte Istkosten / Gesamtkosten lt. Erstantrag, höchstens 100
        baustandaktuell   = CASE
                                WHEN w.istkosten > 0 AND w.geskosten > 0
                                    THEN LEAST(ROUND(w.istkosten / (w.geskosten / 100), 2), 100)
                                ELSE 0
            END,
        aenderungsdatum   = LOCALTIMESTAMP,
        aenderungvon      = p_user
    FROM projekte p
             CROSS JOIN LATERAL (SELECT (SELECT MIN(l.lna_kurzbez)
                                         FROM stadtbezirkslisten l
                                         WHERE l.bez_stadtbezirk = p.bez_stadtbezirk) AS lna_kurzbez,
                                        -- ::NUMERIC(10) wie die NUMBER(10)-Variablen im Oracle-Original (Rundung, Überlauf)
                                        (SELECT COALESCE(SUM(COALESCE(m.b_geszuwendungen, 0)), 0)
                                         FROM v_mitteleinplanung m
                                         WHERE m.b_projnr = p.projnr)::NUMERIC(10) AS mitteleinplanung,
                                        (SELECT COALESCE(SUM(COALESCE(b.bzuwendung_z, 0)), 0)
                                         FROM bewilligungen b
                                         WHERE b.pro_projnr = p.projnr
                                           AND EXTRACT(YEAR FROM b.bdatum) < p_jahr)::NUMERIC(10) AS bewilligung_voj,
                                        (SELECT COALESCE(SUM(COALESCE(b.bzuwendung_z, 0)), 0)
                                         FROM bewilligungen b
                                         WHERE b.pro_projnr = p.projnr
                                           AND EXTRACT(YEAR FROM b.bdatum) = p_jahr)::NUMERIC(10) AS bewilligung_hhj,
                                        (SELECT COALESCE(SUM(COALESCE(a.erh_z, 0)), 0)
                                         FROM abrufe a
                                         WHERE a.pro_projnr = p.projnr
                                           AND EXTRACT(YEAR FROM a.erh_datum) < p_jahr)::NUMERIC(10) AS erhalten_voj,
                                        (SELECT COALESCE(SUM(COALESCE(a.erh_z, 0)), 0)
                                         FROM abrufe a
                                         WHERE a.pro_projnr = p.projnr
                                           AND EXTRACT(YEAR FROM a.erh_datum) = p_jahr)::NUMERIC(10) AS erhalten_hhj,
                                        -- letzter Monat wie im Original über den String JAHR||MM ermittelt
                                        COALESCE((SELECT i.istkosten
                                                  FROM projektistkosten i
                                                  WHERE i.pro_projnr = p.projnr
                                                  ORDER BY i.jahr::TEXT || LPAD(i.monat::TEXT, 2, '0') DESC
                                                  LIMIT 1), 0)::NUMERIC(10) AS istkosten,
                                        COALESCE((SELECT a.a1_geskosten
                                                  FROM v_projekterstantrag a
                                                  WHERE a.p_projnr = p.projnr
                                                  LIMIT 1), 0)::NUMERIC(10) AS geskosten) w
    WHERE h.hhj_jahr = p_jahr
      AND h.pro_projnr = p.projnr;

    -- entspricht P_AENDERUNGEN im Original (Anzahl der hhplan-Zeilen des Jahres)
    GET DIAGNOSTICS v_aenderungen = ROW_COUNT;
    RETURN v_aenderungen;
END;
$$;

COMMENT ON FUNCTION fp_hh_update(NUMERIC, VARCHAR) IS 'Aktualisiert die Haushaltsplanung eines Jahres aus den Projektdaten und liefert die Anzahl der aktualisierten Zeilen. Fehler werden als Exception geworfen (Rollback durch den Aufrufer).';
