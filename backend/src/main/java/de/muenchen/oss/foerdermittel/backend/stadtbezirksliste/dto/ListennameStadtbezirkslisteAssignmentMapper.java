package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Stadtbezirksliste;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        uses = NumberMapper.class
)
public abstract class ListennameStadtbezirkslisteAssignmentMapper {

    @Mapping(source = "id.stadtbezirk", target = "stadtbezirkId")
    @Mapping(source = "stadtbezirk.bezeichnung", target = "stadtbezirkBezeichnung")
    public abstract StadtbezirkslisteAssignmentResponseDTO toDTO(Stadtbezirksliste entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "listenName", ignore = true)
    @Mapping(target = "stadtbezirk.stadtbezirk", source = "stadtbezirkId")
    @Mapping(target = "stadtbezirk.bezeichnung", ignore = true)
    public abstract Stadtbezirksliste toEntity(StadtbezirkslisteAssignmentResponseDTO dto);

}
