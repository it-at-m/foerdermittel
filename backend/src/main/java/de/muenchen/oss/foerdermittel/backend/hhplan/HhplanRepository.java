
package de.muenchen.oss.foerdermittel.backend.hhplan;

import de.muenchen.oss.foerdermittel.backend.common.InsertAndUpdateRepository;
import de.muenchen.oss.foerdermittel.backend.hhjahr.Hhjahr_;
import de.muenchen.oss.foerdermittel.backend.hhplan.dao.HhplanDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HhplanRepository extends
        PagingAndSortingRepository<Hhplan, HhplanPrimaryKey>,
        ListCrudRepository<Hhplan, HhplanPrimaryKey>,
        InsertAndUpdateRepository<Hhplan> {

    @Query(
        "SELECT h." + Hhplan_.ID + "." + HhplanPrimaryKey_.HHJ_JAHR + " FROM Hhplan h ORDER BY h."
                + Hhplan_.ID + "." + HhplanPrimaryKey_.HHJ_JAHR
    )
    List<BigDecimal> findAllHhplan();

    @Query(
        "SELECT DISTINCT h." + Hhplan_.ID + "." + HhplanPrimaryKey_.HHJ_JAHR + ", h." + Hhplan_.ID + "."
                + HhplanPrimaryKey_.PRO_PROJNR + ", h." + Hhplan_.FIPO + " FROM Hhplan h ORDER BY h." + Hhplan_.FIPO
    )
    List<HhplanDAO> findReportHhplan();

    @Query(
        "SELECT DISTINCT h FROM Hhplan h "
                + "JOIN FETCH h." + Hhplan_.PRO_PROJNR + " p "
                + "LEFT JOIN FETCH p." + Projekt_.FOB_FB + " "
                + "LEFT JOIN FETCH p." + Projekt_.BEZ_STADTBEZIRK + " b "
                + "WHERE h." + Hhplan_.ID + "." + HhplanPrimaryKey_.HHJ_JAHR + " IN :hhjahre"
    )
    List<Hhplan> findAllByHhjJahrIn(@Param("hhjahre") List<BigDecimal> hhjahre);

    @EntityGraph(
            attributePaths = {
                    Hhplan_.PRO_PROJNR,
                    Hhplan_.PRO_PROJNR + "." + Projekt_.FOB_FB,
                    Hhplan_.PRO_PROJNR + "." + Projekt_.BEZ_STADTBEZIRK,
                    Hhplan_.HHJ_JAHR
            }
    )
    @Query("SELECT h FROM Hhplan h WHERE h." + Hhplan_.HHJ_JAHR + "." + Hhjahr_.HHJAHR + " = :hhjahr")
    Page<Hhplan> findAllByHhjJahr(
            @Param("hhjahr") BigDecimal hhjahr,
            Pageable pageable);
}
