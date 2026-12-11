package de.muenchen.oss.foerdermittel.backend.projekt;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektBasicDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektKrisofpDAO;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public interface ProjektRepository extends
        PagingAndSortingRepository<Projekt, String>,
        ListCrudRepository<Projekt, String>,
        JpaSpecificationExecutor<Projekt>,
        InsertAndUpdateRepository<Projekt> {

    @Query("SELECT p." + Projekt_.JAHR + ", p." + Projekt_.PNAME + ", p." + Projekt_.PSTRASSE + ", p." + Projekt_.KRISOFP + " FROM Projekt p")
    List<ProjektKrisofpDAO> findAllKrisofp();

    @Query("SELECT p." + Projekt_.PROJNR + ", p." + Projekt_.PNAME + ", p." + Projekt_.PSTRASSE + " FROM Projekt p order by p." + Projekt_.PROJNR)
    List<ProjektBasicDAO> findAllBasic();

    @Query("SELECT p." + Projekt_.PROJNR + " FROM Projekt p")
    List<String> findAllProjekte();

}
