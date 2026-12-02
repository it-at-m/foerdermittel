
package de.muenchen.oss.foerdermittel.backend.hhplan.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.hhplan.Hhplan;
import de.muenchen.oss.foerdermittel.backend.hhplan.dao.BasicHhplanDAO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteMapper;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        uses = {
                NumberMapper.class,
                ListennameStadtbezirkslisteMapper.class
        }
)
public abstract class HhplanMapper {

    @Mapping(
            target = "id",
            expression = "java(hhplan.getId().getHhjJahr().toPlainString() + \"-\" + hhplan.getId().getProProjnr())"
    )
    @Mapping(source = "id.proProjnr", target = "proProjnr")
    @Mapping(source = "hhjJahr.hhjahr", target = "hhjJahr")
    @Mapping(source = "proProjnr.pname", target = "pname")
    @Mapping(source = "proProjnr.pstrasse", target = "pstrasse")
    @Mapping(source = "proProjnr.fobFb.fb", target = "fobFb")
    @Mapping(source = "proProjnr.bezStadtbezirk.stadtbezirk", target = "stadtbezirk")
    @Mapping(source = "proProjnr.bezStadtbezirk", target = "listenname")
    @Mapping(source = "anlagevon", target = "anlagevon")
    @Mapping(source = "anlagedatum", target = "anlagedatum")
    @Mapping(source = "aenderungvon", target = "aenderungvon")
    @Mapping(source = "aenderungsdatum", target = "aenderungsdatum")
    public abstract HhplanResponseDTO toDTO(Hhplan hhplan);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hhjJahr", ignore = true)
    @Mapping(target = "proProjnr", ignore = true)
    public abstract Hhplan toEntity(HhplanResponseDTO dto);

    public abstract List<HhplanFormContextDTO> toFormContext(List<Hhplan> hhplanList);

    public abstract ReportHhplanFormContextDTO toFormContext(BasicHhplanDAO hhplan);

    public abstract List<HhplanFormContextDTO> toFormContextFromBasic(List<BasicHhplanDAO> hhplanList);

    @Mapping(source = "proProjnr.projnr", target = "proProjnr")
    @Mapping(source = "hhjJahr.hhjahr", target = "hhjJahr")
    protected abstract HhplanFormContextDTO toFormContext(Hhplan hhplan);

    protected String mapStadtbezirkToListenname(final Stadtbezirk stadtbezirk) {
        if (stadtbezirk == null || stadtbezirk.getStadtbezirkslisten() == null
                || stadtbezirk.getStadtbezirkslisten().isEmpty()) {
            return null;
        }

        return stadtbezirk.getStadtbezirkslisten().getFirst().getListenName().getKurzbez();
    }

}
