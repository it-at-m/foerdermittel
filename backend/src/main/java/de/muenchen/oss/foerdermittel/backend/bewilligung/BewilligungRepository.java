package de.muenchen.oss.foerdermittel.backend.bewilligung;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BewilligungRepository extends PagingAndSortingRepository<Bewilligung, Long>,
        ListCrudRepository<Bewilligung, Long>,
        InsertAndUpdateRepository<Bewilligung> {

    boolean existsByAntragId(Long antragId);

    List<Bewilligung> findAllByOrderByIdAsc();

    Optional<Bewilligung> findFirstByAntragIdOrderByIdDesc(Long antragId);
}
