package de.muenchen.oss.foerdermittel.backend.foerderbereich;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoerderbereichRepository extends PagingAndSortingRepository<Foerderbereich, BigDecimal>, ListCrudRepository<Foerderbereich, BigDecimal>,
        InsertAndUpdateRepository<Foerderbereich> {

    @Query("SELECT f." + Foerderbereich_.FB + " FROM Foerderbereich f ORDER BY f." + Foerderbereich_.FB)
    List<BigDecimal> findAllFb();

    List<Foerderbereich> findAllByOrderByFbAsc();
}
