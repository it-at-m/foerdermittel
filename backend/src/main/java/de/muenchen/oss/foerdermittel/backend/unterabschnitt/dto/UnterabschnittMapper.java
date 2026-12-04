package de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class UnterabschnittMapper {

    private static final String HAS_HA = "hasHa";

    @Mapping(source = "ua", target = "id")
    @Mapping(source = "ua", target = "ua")
    @Mapping(source = "hasHa.ha", target = HAS_HA)
    @Mapping(source = "hasHa.bezeichnung", target = "haBezeichnung")
    public abstract UnterabschnittResponseDTO toDTO(Unterabschnitt unterabschnitt);

    @Mapping(target = HAS_HA, source = HAS_HA, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Unterabschnitt toEntity(UnterabschnittCreateDTO unterabschnittCreateDTO);

    @Mapping(target = "ua", ignore = true)
    @Mapping(target = HAS_HA, ignore = true)
    public abstract Unterabschnitt toEntity(UnterabschnittUpdateDTO unterabschnittUpdateDTO);

    @Mapping(target = "ua", ignore = true)
    @Mapping(target = HAS_HA, ignore = true)
    public abstract void update(Unterabschnitt source, @MappingTarget Unterabschnitt target);

    public abstract List<UnterabschnittFormContextDTO> toFormContext(List<Unterabschnitt> unterabschnittList);

}
