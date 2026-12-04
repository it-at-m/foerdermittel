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
                b.id AS id,
                b.antrag.id AS antId,
                b.projekt.projnr AS projnr
            FROM Bewilligung b
            ORDER BY b.id
            """)
    List<BewilligungFormContextDTO> findAllByOrderByBewilligungAsc();

}
