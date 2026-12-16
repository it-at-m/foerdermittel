--------------------------------------------------------
--  fp_gen_jstat1
--------------------------------------------------------

CREATE OR REPLACE FUNCTION fp_gen_jstat1(p_jahr NUMERIC, p_user VARCHAR) RETURNS INTEGER
    LANGUAGE plpgsql AS
$$
DECLARE
    v_neuanlagen INTEGER;
BEGIN
    -- Kopfsatz anlegen bzw. Erstellung vermerken (ersetzt FP_PROTOKOLL, nötig für FK von jahresstatistik1)
    INSERT INTO jahresstatistik (jahr, jahresstatistik1_am, jahresstatistik1_von)
    VALUES (p_jahr, CURRENT_DATE, p_user)
    ON CONFLICT (jahr) DO UPDATE SET jahresstatistik1_am  = EXCLUDED.jahresstatistik1_am,
                                     jahresstatistik1_von = EXCLUDED.jahresstatistik1_von;

    DELETE FROM jahresstatistik1 WHERE jss_jahr = p_jahr;

    -- Gruppe (1) FAG ohne KIGA, (2) FAG KIGA, (3) alle anderen FB; IDs aufsteigend nach Gruppe, dann FB
    INSERT INTO jahresstatistik1 (jss_jahr, foerderbereich, gesamtkosten, zuwendungsfaehig,
                                  b_zuschuss, b_darlehen, b_konnexitaet,
                                  e_zuschuss, e_darlehen, e_konnexitaet, fb, gruppe)
    SELECT p_jahr,
           SUBSTR(v.f_bezeichnung, 1, 60),
           v.e_geskosten,
           v.e_zwfkosten,
           v.b_bzuwendung_z,
           v.b_bzuwendung_d,
           v.b_bzuwendung_k,
           v.a_erh_z,
           v.a_erh_d,
           v.a_erh_k,
           v.f_fb,
           g.gruppe
    FROM v_jahresstatistik1 v
             JOIN foerderbereiche f ON f.fb = v.f_fb
             CROSS JOIN LATERAL (SELECT CASE
                                            WHEN NOT f.finanzausgleich THEN 3
                                            WHEN f.kindergarten THEN 2
                                            ELSE 1
                                            END AS gruppe) g
    WHERE v.f_jahr = p_jahr
      AND f.jahresstatistik
    ORDER BY g.gruppe, v.f_fb;

    GET DIAGNOSTICS v_neuanlagen = ROW_COUNT;
    RETURN v_neuanlagen;
END;
$$;

COMMENT ON FUNCTION fp_gen_jstat1(NUMERIC, VARCHAR) IS 'Erneuert die Jahresstatistik I für ein Jahr und liefert die Anzahl der neuen Zeilen. Fehler werden als Exception geworfen (Rollback durch den Aufrufer).';
