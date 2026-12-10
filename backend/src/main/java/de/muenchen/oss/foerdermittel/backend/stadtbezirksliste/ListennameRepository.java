package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ListennameRepository extends PagingAndSortingRepository<Listenname, String>, ListCrudRepository<Listenname, String>,
        InsertAndUpdateRepository<Listenname> {

    @Query("SELECT l." + Listenname_.KURZBEZ + " FROM Listenname l")
    List<String> findAllKurzBezn();

    List<Listenname> findAllByOrderByKurzbezAsc();
}
