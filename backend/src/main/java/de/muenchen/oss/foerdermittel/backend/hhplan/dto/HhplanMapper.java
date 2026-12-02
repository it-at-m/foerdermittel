
package de.muenchen.oss.foerdermittel.backend.hhplan.dto;

import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan;
import de.muenchen.oss.foerdermittel.backend.hhplan.HhplanPrimaryKey;
import de.muenchen.oss.foerdermittel.backend.hhplan.dao.HhplanDAO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = { HhplanPrimaryKey.class })
public abstract class HhplanMapper {

    @Mapping(source = "id.proProjnr", target = "proProjnr")
    @Mapping(source = "hhjJahr.hhjahr", target = "hhjJahr")
    @Mapping(source = "proProjnr.pname", target = "pname")
    @Mapping(source = "proProjnr.pstrasse", target = "pstrasse")
    @Mapping(source = "proProjnr.fobFb.fb", target = "fobFb")
    @Mapping(source = "proProjnr.bezStadtbezirk.stadtbezirk", target = "stadtbezirk")
    @Mapping(source = "proProjnr.bezStadtbezirk", target = "listenname")
    public abstract HhplanResponseDTO toDTO(Hhplan hhplan);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hhjJahr", ignore = true)
    @Mapping(target = "proProjnr", ignore = true)
    public abstract Hhplan toEntity(HhplanResponseDTO dto);

    public abstract List<HhplanFormContextDTO> toFormContext(List<HhplanDAO> hhplanList);

    protected String mapStadtbezirkToListenname(final Stadtbezirk stadtbezirk) {
        if (stadtbezirk == null || stadtbezirk.getStadtbezirkslisten() == null
                || stadtbezirk.getStadtbezirkslisten().isEmpty()) {
            return null;
        }

        return stadtbezirk.getStadtbezirkslisten().getFirst().getListenName().getKurzbez();
    }

}
