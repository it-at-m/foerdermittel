package de.muenchen.oss.foerdermittel.backend.siedlungsgebiet;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SiedlungsgebietRepository extends PagingAndSortingRepository<Siedlungsgebiet, BigDecimal>, ListCrudRepository<Siedlungsgebiet, BigDecimal>,
        InsertAndUpdateRepository<Siedlungsgebiet> {

    @Query("SELECT s." + Siedlungsgebiet_.SIEDLUNGSGEBIET + " FROM Siedlungsgebiet s")
    List<BigDecimal> findAllSiedlungsgebiete();

    List<Siedlungsgebiet> findAllByOrderBySiedlungsgebietAsc();
}
