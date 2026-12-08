package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Listenname;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Stadtbezirksliste;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.StadtbezirkslistePrimaryKey;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class ListennameStadtbezirkslisteMapper {

    @Mapping(source = "kurzbez", target = "id")
    @Mapping(source = "kurzbez", target = "kurzbez")
    @Mapping(source = "stadtbezirkslisten", target = "assignedStadtbezirke")
    public abstract StadtbezirkslisteResponseDTO toDTO(Listenname listenname);

    @Mapping(source = "id.stadtbezirk", target = "stadtbezirkId")
    @Mapping(source = "stadtbezirk.bezeichnung", target = "stadtbezirkBezeichnung")
    public abstract StadtbezirkslisteAssignmentResponseDTO toDTO(Stadtbezirksliste entity);

    @Mapping(source = "assignedStadtbezirke", target = "stadtbezirkslisten")
    public abstract Listenname toEntity(ListennameCreateDTO listennameCreateDTO);

    @Mapping(target = "kurzbez", ignore = true)
    @Mapping(source = "assignedStadtbezirke", target = "stadtbezirkslisten")
    public abstract Listenname toEntity(ListennameUpdateDTO listennameUpdateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "listenName", ignore = true)
    @Mapping(target = "stadtbezirk", source = "stadtbezirkId", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Stadtbezirksliste toEntity(StadtbezirkslisteAssignmentResponseDTO dto);

    @Mapping(target = "kurzbez", ignore = true)
    public abstract void update(Listenname source, @MappingTarget Listenname target);

    @AfterMapping
    protected void linkAssignments(final Listenname source, @MappingTarget final Listenname target) {
        linkAssignments(target);
    }

    @AfterMapping
    protected void linkAssignments(final ListennameCreateDTO source, @MappingTarget final Listenname target) {
        linkAssignments(target);
    }

    private void linkAssignments(final Listenname target) {
        if (target.getStadtbezirkslisten() == null) {
            return;
        }
        target.getStadtbezirkslisten().forEach(assignment -> {
            assignment.setListenName(target);
            assignment.setId(new StadtbezirkslistePrimaryKey(
                    target.getKurzbez(),
                    assignment.getStadtbezirk().getStadtbezirk()));
        });
    }

    public abstract List<ListennameStadtbezirkslisteFormContextDTO> toFormContext(List<Listenname> listennameList);
}
