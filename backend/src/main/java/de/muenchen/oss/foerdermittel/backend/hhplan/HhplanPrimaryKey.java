package de.muenchen.oss.foerdermittel.backend.hhplan;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class HhplanPrimaryKey implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "hhj_jahr")
    private BigDecimal hhjJahr;

    @Column(name = "pro_projnr")
    private String proProjnr;

    public static String serialize(final HhplanPrimaryKey key) {
        if (key.hhjJahr == null) {
            throw new IllegalStateException("Haushaltsjahr darf nicht null sein");
        }
        if (key.proProjnr == null) {
            throw new IllegalStateException("Projektnummer darf nicht null sein");
        }

        return String.format("%s-%s", key.hhjJahr.toPlainString(), key.proProjnr);
    }

}
