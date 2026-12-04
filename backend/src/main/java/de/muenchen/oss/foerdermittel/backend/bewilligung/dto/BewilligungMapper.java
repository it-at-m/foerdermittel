package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.dto.AntragProjektFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Bewilligung;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface BewilligungMapper {

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    @Mapping(source = "antrag.id", target = "antId")
    @Mapping(source = "antrag.antragsdatum", target = "antragsdatum")
    @Mapping(source = "antrag.antragstyp", target = "antragstyp")
    @Mapping(source = "antrag.asuZ", target = "asuZ")
    @Mapping(source = "antrag.asuD", target = "asuD")
    @Mapping(source = "antrag.asuK", target = "asuK")
    @Mapping(source = "antrag.geskosten", target = "geskosten")
    @Mapping(source = "antrag.unbeddat", target = "unbeddat")
    BewilligungResponseDTO toDTO(Bewilligung bewilligung);

    @Mapping(source = "projnr", target = "projekt.projnr")
    @Mapping(source = "antId", target = "antrag.id")
    @Mapping(target = "id", ignore = true)
    Bewilligung toEntity(BewilligungCreateDTO bewilligungCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "antrag", ignore = true)
    @Mapping(target = "id", ignore = true)
    Bewilligung toEntity(BewilligungUpdateDTO bewilligungUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "antrag", ignore = true)
    @Mapping(target = "id", ignore = true)
    void update(Bewilligung source, @MappingTarget Bewilligung target);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "antrag.id", target = "antId")
    @Mapping(source = "projekt.projnr", target = "projnr")
    BewilligungFormContextDTO toFormContextDTO(Bewilligung bewilligung);

    default Long getAntId(AntragProjektFormContextDTO dto) {
        return dto.erstantragId() != null
                ? dto.erstantragId()
                : dto.unbedenklichkeitsantragId();
    }
}
