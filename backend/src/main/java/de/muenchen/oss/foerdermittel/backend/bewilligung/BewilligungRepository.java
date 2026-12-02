package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BewilligungRepository extends PagingAndSortingRepository<Bewilligung, Long>, ListCrudRepository<Bewilligung, Long>,
        InsertAndUpdateRepository<Bewilligung> {

    boolean existsByAntragId(Long antragId);

    @Query("""
            SELECT b.id
            FROM Bewilligung b
            JOIN b.antrag a
            JOIN b.projekt p
            ORDER BY b.id
            """)
    List<BigDecimal> findAllByOrderByBewilligungAsc();

}
