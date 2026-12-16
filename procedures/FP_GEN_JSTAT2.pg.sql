--------------------------------------------------------
--  fp_gen_jstat2
--------------------------------------------------------

CREATE OR REPLACE FUNCTION fp_gen_jstat2(p_jahr NUMERIC, p_user VARCHAR) RETURNS INTEGER
    LANGUAGE plpgsql AS
$$
DECLARE
    v_neuanlagen INTEGER;
BEGIN
    -- Kopfsatz anlegen bzw. Erstellung vermerken (ersetzt FP_PROTOKOLL, nötig für FK von jahresstatistik2)
    INSERT INTO jahresstatistik (jahr, jahresstatistik2_am, jahresstatistik2_von)
    VALUES (p_jahr, CURRENT_DATE, p_user)
    ON CONFLICT (jahr) DO UPDATE SET jahresstatistik2_am  = EXCLUDED.jahresstatistik2_am,
                                     jahresstatistik2_von = EXCLUDED.jahresstatistik2_von;

    DELETE FROM jahresstatistik2 WHERE jss_jahr = p_jahr;

    -- Gruppe (1) FAG ohne KIGA, (2) FAG KIGA, (3) alle anderen FB; IDs aufsteigend nach Gruppe, dann FB
    INSERT INTO jahresstatistik2 (jss_jahr, foerderbereich, anzahl_abrufe, anzahl_vn, anzahl_bewilligungen,
                                  vngeskosten, anzahl_erst, a_su_z_erst, a_su_k_erst, anzahl_folge, a_su_z_folge,
                                  a_su_k_folge, a_vor_su_z_gesamt, a_vor_su_k_gesamt, anzahl_unbed, fb, gruppe)
    SELECT p_jahr,
           SUBSTR(v.f_bezeichnung, 1, 60),
           v.v_anzahl_abrufe,
           v.v_anzahl_vn,
           v.v_anzahl_bewilligungen,
           v.v_vngeskosten,
           v.v_anzahl_erst,
           v.v_a_su_z_erst,
           v.v_a_su_k_erst,
           v.v_anzahl_folge,
           v.v_a_su_z_folge,
           v.v_a_su_k_folge,
           -- wie im Oracle-Original: für Gruppe 3 keine voraussichtlichen Summen und keine Unbedenklichkeitsanträge
           CASE WHEN g.gruppe = 3 THEN 0 ELSE v.v_a_vor_su_z_gesamt END,
           CASE WHEN g.gruppe = 3 THEN 0 ELSE v.v_a_vor_su_k_gesamt END,
           CASE WHEN g.gruppe = 3 THEN 0 ELSE v.v_anzahl_unbed END,
           v.f_fb,
           g.gruppe
    FROM v_jahresstatistik2 v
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

COMMENT ON FUNCTION fp_gen_jstat2(NUMERIC, VARCHAR) IS 'Erneuert die Jahresstatistik II für ein Jahr und liefert die Anzahl der neuen Zeilen. Fehler werden als Exception geworfen (Rollback durch den Aufrufer).';
