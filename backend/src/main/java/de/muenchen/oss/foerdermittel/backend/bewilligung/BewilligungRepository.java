package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BewilligungRepository extends PagingAndSortingRepository<Bewilligung, Long>, ListCrudRepository<Bewilligung, Long>,
        InsertAndUpdateRepository<Bewilligung> {

    boolean existsByAntragId(Long antragId);

    List<Bewilligung> findAllByOrderByIdAsc();

    @Query("""
            SELECT
                b.antrag.id AS antId,
                b.projekt.projnr AS projnr,
                b.projekt.pname AS pname,
                b.projekt.pstrasse AS pstrasse,
                b.antrag.antragstyp AS antragstyp
            FROM Bewilligung b
            ORDER BY b.id ASC
            """)
    List<BewilligungFormContextDTO> findAllByOrderByBewilligungAsc();
}
