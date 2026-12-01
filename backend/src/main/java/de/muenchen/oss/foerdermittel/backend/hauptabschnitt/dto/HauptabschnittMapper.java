package de.muenchen.oss.foerdermittel.backend.hauptabschnitt.dto;

import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class HauptabschnittMapper {

    @Mapping(source = "ha", target = "id")
    @Mapping(source = "ha", target = "ha")
    public abstract HauptabschnittResponseDTO toDTO(Hauptabschnitt hauptabschnitt);

    public abstract Hauptabschnitt toEntity(HauptabschnittCreateDTO hauptabschnittCreateDTO);

    @Mapping(target = "ha", ignore = true)
    public abstract Hauptabschnitt toEntity(HauptabschnittUpdateDTO hauptabschnittUpdateDTO);

    @Mapping(target = "ha", ignore = true)
    public abstract void update(Hauptabschnitt source, @MappingTarget Hauptabschnitt target);

    public abstract List<HauptabschnittFormContextDTO> toFormContext(List<Hauptabschnitt> hauptabschnittList);

}
