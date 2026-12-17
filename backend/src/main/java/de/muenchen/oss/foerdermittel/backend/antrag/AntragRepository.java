package de.muenchen.oss.foerdermittel.backend.antrag;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragBasicFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AntragRepository extends PagingAndSortingRepository<Antrag, Long>, ListCrudRepository<Antrag, Long>,
        InsertAndUpdateRepository<Antrag> {

    // load Projekt with the fields the list shows in one query instead of N+1
    @Override
    @EntityGraph(attributePaths = { Antrag_.PROJEKT + "." + Projekt_.FOB_FB, Antrag_.PROJEKT + "." + Projekt_.BEZ_STADTBEZIRK })
    Page<Antrag> findAll(Pageable pageable);

    /// `id` is null on create, then no Antrag is excluded.
    @Query(
        "SELECT COUNT(a) > 0 FROM Antrag a WHERE a." + Antrag_.PROJEKT + "." + Projekt_.PROJNR
                + " = :projnr AND a." + Antrag_.ANTRAGSTYP + " = :antragstyp AND (:id IS NULL OR a." + Antrag_.ID + " <> :id)"
    )
    boolean existsOtherAntrag(@Param("projnr") String projnr, @Param("antragstyp") Antragstyp antragstyp, @Param("id") Long id);

    @Query(
        "SELECT a." + Antrag_.PROJEKT + "." + Projekt_.PROJNR + " AS projnr, a." + Antrag_.ANTRAGSTYP
                + " AS antragstyp, a." + Antrag_.ID + " AS id FROM Antrag a WHERE a." + Antrag_.ANTRAGSTYP + " IN :antragstypen"
    )
    List<UniqueAntrag> findUniqueAntraege(@Param("antragstypen") Collection<Antragstyp> antragstypen);

    @Query(
        "SELECT a." + Antrag_.ID
                + " AS antId, a." + Antrag_.ANTRAGSTYP
                + " AS antragstyp, a." + Antrag_.ANTRAGSDATUM
                + " AS antragsdatum, a." + Antrag_.GESKOSTEN
                + " AS geskosten, a." + Antrag_.ZWFKOSTEN
                + " AS zwfkosten, a." + Antrag_.ASU_Z
                + " AS asuZ, a." + Antrag_.ASU_D
                + " AS asuD, a." + Antrag_.ASU_K
                + " AS asuK, a." + Antrag_.PROJEKT + "." + Projekt_.PROJNR
                + " AS projnr, a." + Antrag_.PROJEKT + "." + Projekt_.PNAME
                + " AS pname, a." + Antrag_.PROJEKT + "." + Projekt_.PSTRASSE
                + " AS fobFb, a." + Antrag_.PROJEKT + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB
                + " FROM Antrag a ORDER BY a." + Antrag_.ID
    )
    List<AntragBasicFormContextDTO> findAllBasic();

}
