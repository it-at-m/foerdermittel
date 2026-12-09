package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.common.AuditableEntity;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "bewilligungen")
@SuppressWarnings("PMD.UnusedPrivateMethod")
public class Bewilligung extends AuditableEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // ========= //
    // Variables //
    // ========= //

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "ant_id",
            referencedColumnName = "id",
            nullable = false
    )
    @NotNull private Antrag antrag;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "pro_projnr",
            referencedColumnName = "projnr",
            nullable = false
    )
    @NotNull private Projekt projekt;

    @Column(name = "pro_projnr", insertable = false, updatable = false)
    private String projnr;

    @Column(name = "afsatz", precision = 8, scale = 2, nullable = false)
    private BigDecimal afsatz;

    @Column(name = "bfsatz", precision = 8, scale = 2, nullable = false)
    private BigDecimal bfsatz;

    @Column(name = "bzwfkosten", precision = 10, scale = 0)
    private BigDecimal bzwfkosten;

    @Column(name = "bzuwendung_z", precision = 10, scale = 0)
    private BigDecimal bzuwendungZ;

    @Column(name = "bzuwendung_d", precision = 10, scale = 0)
    private BigDecimal bzuwendungD;

    @Column(name = "bzuwendung_k", precision = 10, scale = 0)
    private BigDecimal bzuwendungK;

    @Column(name = "geszuwendungen", precision = 10, scale = 0)
    private BigDecimal geszuwendungen;

    @Column(name = "geskonnex", precision = 10, scale = 0)
    private BigDecimal geskonnex;

    @Column(name = "baktenzeichen")
    private String baktenzeichen;

    @Column(name = "notizen")
    private String notizen;

    @Column(name = "bdatum")
    private LocalDate bdatum;

    // The reference on projnr as well as this method to extract the projnr from antrag is necessary to mirror the database's schema since
    // the table bewilligungen has an extra column for projnr. Changes to the schema would also make changes to a number of database views necessary.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "bzuwart", columnDefinition = "bewilligungen_bzuwart")
    private Bzuwart bzuwart;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "krw", columnDefinition = "bewilligungen_krw")
    private Krw krw;

    //    The reference on projnr as well as this method to extract the projnr from antrag is necessary to mirror the database's schema since
    //    the table bewilligungen has an extra column for projnr. Changes to the schema would also make changes to a number of database views necessary.
    @PrePersist
    @PreUpdate
    private void setProjnrFromAntrag() {
        if (antrag == null
                || antrag.getProjekt() == null
                || antrag.getProjekt().getProjnr() == null) {
            throw new IllegalStateException(
                    "Eine Bewilligung benötigt einen Antrag mit Projekt und Projektnummer");
        }

        this.projnr = antrag.getProjekt().getProjnr();
    }

}
