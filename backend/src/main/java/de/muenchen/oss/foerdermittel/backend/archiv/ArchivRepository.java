package de.muenchen.oss.foerdermittel.backend.archiv;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface ArchivRepository extends PagingAndSortingRepository<Archiv, Long>, ListCrudRepository<Archiv, Long>,
        InsertAndUpdateRepository<Archiv> {

    @Query("SELECT a." + Archiv_.ID + " FROM Archiv a")
    List<Long> findAllWithProjekt();
}
