--------------------------------------------------------
--  fp_gen_jstat3
--------------------------------------------------------

CREATE OR REPLACE FUNCTION fp_gen_jstat3(p_jahr NUMERIC, p_user VARCHAR) RETURNS INTEGER
    LANGUAGE plpgsql AS
$$
DECLARE
    v_neuanlagen INTEGER;
BEGIN
    -- Kopfsatz anlegen bzw. Erstellung vermerken (ersetzt FP_PROTOKOLL, nötig für FK von jahresstatistik3)
    INSERT INTO jahresstatistik (jahr, jahresstatistik3_am, jahresstatistik3_von)
    VALUES (p_jahr, CURRENT_DATE, p_user)
    ON CONFLICT (jahr) DO UPDATE SET jahresstatistik3_am  = EXCLUDED.jahresstatistik3_am,
                                     jahresstatistik3_von = EXCLUDED.jahresstatistik3_von;

    DELETE FROM jahresstatistik3 WHERE jss_jahr = p_jahr;

    -- Gruppe (1) FAG ohne KIGA, (2) FAG KIGA, (3) alle anderen FB; IDs aufsteigend nach Gruppe, dann FB
    INSERT INTO jahresstatistik3 (jss_jahr, foerderbereich, bzuwendung_z_plus, bzuwendung_z_minus,
                                  bzuwendung_d_plus, bzuwendung_d_minus, bzuwendung_k_plus, bzuwendung_k_minus,
                                  erh_z, erh_d, erh_k, fb, gruppe)
    SELECT p_jahr,
           SUBSTR(v.f_bezeichnung, 1, 60),
           v.v_bzuwendung_z_plus,
           v.v_bzuwendung_z_minus,
           v.v_bzuwendung_d_plus,
           v.v_bzuwendung_d_minus,
           v.v_bzuwendung_k_plus,
           v.v_bzuwendung_k_minus,
           v.v_erh_z,
           v.v_erh_d,
           v.v_erh_k,
           v.f_fb,
           g.gruppe
    FROM v_jahresstatistik3 v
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

COMMENT ON FUNCTION fp_gen_jstat3(NUMERIC, VARCHAR) IS 'Erneuert die Jahresstatistik III für ein Jahr und liefert die Anzahl der neuen Zeilen. Fehler werden als Exception geworfen (Rollback durch den Aufrufer).';
