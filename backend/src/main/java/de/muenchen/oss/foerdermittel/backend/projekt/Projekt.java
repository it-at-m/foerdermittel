package de.muenchen.oss.foerdermittel.backend.projekt;

import de.muenchen.oss.foerdermittel.backend.bauleitung.Bauleitung;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm;
import de.muenchen.oss.foerdermittel.backend.common.AuditableEntity;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan_;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.Krankenhaus;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import de.muenchen.oss.foerdermittel.backend.validation.NotNullIfField;
import de.muenchen.oss.foerdermittel.backend.validation.ValidateFieldRelations;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@ValidateFieldRelations
@SuppressWarnings("PMD.TooManyFields")
@Table(name = "projekte")
public class Projekt extends AuditableEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // ========= //
    // Variables //
    // ========= //

    // Basisinformationen

    @Id
    @Column(nullable = false)
    @NotNull @Size(min = 7, max = 7) private String projnr;

    private String jahr;

    @Size(max = 50) private String projart;

    @Column(nullable = false)
    private Boolean refinanzierbar;

    @Column(nullable = false)
    private Boolean kauf;

    @Column(precision = 10)
    private BigDecimal kripplatz;

    @Column(precision = 10)
    private BigDecimal kigaplatz;

    @Column(precision = 10)
    private BigDecimal hortplatz;

    @Size(max = 4000) private String notizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "fob_fb",
            referencedColumnName = "fb"
    )
    private Foerderbereich fobFb;

    @Column(length = 1)
    private String lfdnr1;

    @Column(length = 2)
    private String lfdnr2;

    @Size(max = 100) private String pname;

    @Size(max = 100) private String pstrasse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bez_stadtbezirk", referencedColumnName = "stadtbezirk")
    private Stadtbezirk bezStadtbezirk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "uas_ua",
            referencedColumnName = "ua"
    )
    private Unterabschnitt uasUa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "kur_kurzbez",
            referencedColumnName = "kurzbez"
    )
    private Kurzbezeichnung kurKurzbez;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "sgt_siedlungsgebiet",
            referencedColumnName = "siedlungsgebiet"
    )
    private Siedlungsgebiet sgtSiedlungsgebiet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "bpg_bauprogramm",
            referencedColumnName = "bauprogramm"
    )
    private Bauprogramm bpgBauprogramm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "krn_krhname",
            referencedColumnName = "krhname"
    )
    private Krankenhaus krnKrhname;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "projekte_krisofp")
    private Krisofp krisofp;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "projekte_krhzweck")
    private Krhzweck krhzweck;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = Hhplan_.PRO_PROJNR)
    private List<Hhplan> hhplaene;

    // Baustand

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ble_bauleitung",
            referencedColumnName = "bauleitung"
    )
    private Bauleitung bauleitung;

    @Size(max = 30) private String bauleitungkontakt;

    private LocalDate bauvergabe1;

    private LocalDate baubeginn;

    private LocalDate baumitteilung;

    @NotNullIfField(field = "baubeendet")
    private LocalDate bauende;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @NotNullIfField(field = "bauende")
    @Column(columnDefinition = "projekte_baubeendet")
    private Baubeendet baubeendet;

    @Size(max = 2) private String psbaubuch;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(columnDefinition = "projekte_psbauref")
    private Psbauref psbauref;

    @Size(max = 6) private String psbaunr;

}
