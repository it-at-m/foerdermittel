package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Listenname;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Listenname_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Stadtbezirksliste;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.StadtbezirkslistePrimaryKey;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.StadtbezirkslistePrimaryKey_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.Stadtbezirksliste_;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class ListennameStadtbezirkslisteMapper {

    @Mapping(source = Listenname_.KURZBEZ, target = "id")
    @Mapping(source = Listenname_.KURZBEZ, target = "kurzbez")
    @Mapping(source = Listenname_.STADTBEZIRKSLISTEN, target = "assignedStadtbezirke")
    public abstract StadtbezirkslisteResponseDTO toDTO(Listenname listenname);

    @Mapping(source = Stadtbezirksliste_.ID + "." + StadtbezirkslistePrimaryKey_.STADTBEZIRK, target = "stadtbezirkId")
    @Mapping(source = Stadtbezirksliste_.STADTBEZIRK + "." + Stadtbezirk_.BEZEICHNUNG, target = "stadtbezirkBezeichnung")
    public abstract StadtbezirkslisteAssignmentResponseDTO toDTO(Stadtbezirksliste entity);

    @Mapping(source = "assignedStadtbezirke", target = Listenname_.STADTBEZIRKSLISTEN)
    public abstract Listenname toEntity(ListennameCreateDTO listennameCreateDTO);

    @Mapping(target = Listenname_.KURZBEZ, ignore = true)
    @Mapping(source = "assignedStadtbezirke", target = Listenname_.STADTBEZIRKSLISTEN)
    public abstract Listenname toEntity(ListennameUpdateDTO listennameUpdateDTO);

    @Mapping(target = Stadtbezirksliste_.ID, ignore = true)
    @Mapping(target = Stadtbezirksliste_.LISTEN_NAME, ignore = true)
    @Mapping(target = Stadtbezirksliste_.STADTBEZIRK, source = "stadtbezirkId", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Stadtbezirksliste toEntity(StadtbezirkslisteAssignmentResponseDTO dto);

    @Mapping(target = Listenname_.KURZBEZ, ignore = true)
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
