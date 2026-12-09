package de.muenchen.oss.foerdermittel.backend.antrag.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.bewilligung.dto.BewilligungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(uses = { ReferenceMapper.class })
public abstract class AntragMapper {

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    @Mapping(source = "projekt.bezStadtbezirk.stadtbezirk", target = "bezStadtbezirk")
    public abstract AntragResponseDTO toDTO(Antrag antrag);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Antrag toEntity(AntragCreateDTO antragCreateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    public abstract Antrag toEntity(AntragUpdateDTO antragUpdateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    public abstract void update(Antrag source, @MappingTarget Antrag target);

    @Mapping(source = "id", target = "antId")
    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "antragstyp", target = "antragstyp")
    public abstract BewilligungFormContextDTO toFormContext(Antrag antrag);

    public abstract List<BewilligungFormContextDTO> toFormContext(List<Antrag> antraege);
}
