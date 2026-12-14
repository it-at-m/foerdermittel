package de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt_;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class UnterabschnittMapper {

    private static final String HAS_HA = "hasHa";

    @Mapping(source = Unterabschnitt_.UA, target = "id")
    @Mapping(source = Unterabschnitt_.UA, target = "ua")
    @Mapping(source = Unterabschnitt_.HAS_HA + "." + Hauptabschnitt_.HA, target = HAS_HA)
    @Mapping(source = Unterabschnitt_.HAS_HA + "." + Hauptabschnitt_.BEZEICHNUNG, target = "haBezeichnung")
    public abstract UnterabschnittResponseDTO toDTO(Unterabschnitt unterabschnitt);

    @Mapping(target = Unterabschnitt_.HAS_HA, source = HAS_HA, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Unterabschnitt toEntity(UnterabschnittCreateDTO unterabschnittCreateDTO);

    @Mapping(target = Unterabschnitt_.UA, ignore = true)
    @Mapping(target = Unterabschnitt_.HAS_HA, ignore = true)
    public abstract Unterabschnitt toEntity(UnterabschnittUpdateDTO unterabschnittUpdateDTO);

    @Mapping(target = Unterabschnitt_.UA, ignore = true)
    @Mapping(target = Unterabschnitt_.HAS_HA, ignore = true)
    public abstract void update(Unterabschnitt source, @MappingTarget Unterabschnitt target);

    public abstract List<UnterabschnittFormContextDTO> toFormContext(List<Unterabschnitt> unterabschnittList);

}
