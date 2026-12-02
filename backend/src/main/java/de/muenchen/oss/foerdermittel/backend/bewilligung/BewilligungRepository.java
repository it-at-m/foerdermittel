package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BewilligungRepository extends PagingAndSortingRepository<Bewilligung, Long>, ListCrudRepository<Bewilligung, Long>,
        InsertAndUpdateRepository<Bewilligung> {

    boolean existsByAntragId(Long antragId);

    @Query("SELECT b.id FROM Bewilligung b")
    List<BigDecimal> findAllBewilligung();

    List<Bewilligung> findAllByOrderByBewilligungAsc();

}
