
package de.muenchen.oss.foerdermittel.backend.hhplan.dto;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.hhjahr.Hhjahr_;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan;
import de.muenchen.oss.foerdermittel.backend.hhplan.HhplanPrimaryKey;
import de.muenchen.oss.foerdermittel.backend.hhplan.HhplanPrimaryKey_;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan_;
import de.muenchen.oss.foerdermittel.backend.hhplan.dao.HhplanDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = { HhplanPrimaryKey.class })
public abstract class HhplanMapper {

    @Mapping(source = Hhplan_.ID + "." + HhplanPrimaryKey_.PRO_PROJNR, target = "proProjnr")
    @Mapping(source = Hhplan_.HHJ_JAHR + "." + Hhjahr_.HHJAHR, target = "hhjJahr")
    @Mapping(source = Hhplan_.PRO_PROJNR + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Hhplan_.PRO_PROJNR + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Hhplan_.PRO_PROJNR + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = "fobFb")
    @Mapping(source = Hhplan_.PRO_PROJNR + "." + Projekt_.BEZ_STADTBEZIRK + "." + Stadtbezirk_.STADTBEZIRK, target = "stadtbezirk")
    public abstract HhplanResponseDTO toDTO(Hhplan hhplan);

    public abstract List<HhplanFormContextDTO> toFormContext(List<HhplanDAO> hhplanList);

}
