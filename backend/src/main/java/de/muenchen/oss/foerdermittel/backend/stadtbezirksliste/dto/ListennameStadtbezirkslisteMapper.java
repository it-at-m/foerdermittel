package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Listenname;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.StadtbezirkslisteFormContext;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        uses = {
                NumberMapper.class,
                ListennameStadtbezirkslisteAssignmentMapper.class
        }
)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class ListennameStadtbezirkslisteMapper {

    @Mapping(source = "kurzbez", target = "id")
    @Mapping(source = "kurzbez", target = "kurzbez")
    @Mapping(source = "stadtbezirkslisten", target = "assignedStadtbezirke")
    public abstract StadtbezirkslisteResponseDTO toDTO(Listenname listenname);

    @Mapping(source = "assignedStadtbezirke", target = "stadtbezirkslisten")
    public abstract Listenname toEntity(ListennameCreateDTO listennameCreateDTO);

    @Mapping(target = "kurzbez", ignore = true)
    @Mapping(source = "assignedStadtbezirke", target = "stadtbezirkslisten")
    public abstract Listenname toEntity(ListennameUpdateDTO listennameUpdateDTO);

    @Mapping(target = "stadtbezirkslistenIds", ignore = true)
    public abstract StadtbezirkslisteFormContext toFormContext(Listenname listenname);

    public abstract List<ListennameStadtbezirkslisteFormContextDTO> toFormContext(List<Listenname> listennameList);
}
