package de.muenchen.oss.foerdermittel.backend.antrag.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungAntragFormContextDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface AntragMapper {

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    @Mapping(source = "projekt.bezStadtbezirk.stadtbezirk", target = "bezStadtbezirk")
    AntragResponseDTO toDTO(Antrag antrag);

    @Mapping(source = "projnr", target = "projekt.projnr")
    @Mapping(target = "id", ignore = true)
    Antrag toEntity(AntragCreateDTO antragCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    Antrag toEntity(AntragUpdateDTO antragUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    void update(Antrag source, @MappingTarget Antrag target);

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    AntragProjektFormContextDTO toProjektFormContextDTO(Antrag antrag);

    @Mapping(source = "id", target = "antId")
    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    BewilligungAntragFormContextDTO toBewilligungAntragFormContextDTO(Antrag antrag);
}
