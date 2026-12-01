package de.muenchen.oss.foerdermittel.backend.antrag.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class AntragMapper {

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    @Mapping(source = "projekt.bezStadtbezirk.stadtbezirk", target = "bezStadtbezirk")
    public abstract AntragResponseDTO toDTO(Antrag antrag);

    @Mapping(source = "projnr", target = "projekt.projnr")
    @Mapping(target = "id", ignore = true)
    public abstract Antrag toEntity(AntragCreateDTO antragCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract Antrag toEntity(AntragUpdateDTO antragUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract void update(Antrag source, @MappingTarget Antrag target);

}
