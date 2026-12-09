package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.bewilligung.Bewilligung;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class BewilligungMapper {

    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fobFb")
    @Mapping(source = "antrag.id", target = "antId")
    @Mapping(source = "antrag.antragsdatum", target = "antragsdatum")
    @Mapping(source = "antrag.antragstyp", target = "antragstyp")
    @Mapping(source = "antrag.zwfkosten", target = "zwfkosten")
    @Mapping(source = "antrag.asuZ", target = "asuZ")
    @Mapping(source = "antrag.asuD", target = "asuD")
    @Mapping(source = "antrag.asuK", target = "asuK")
    @Mapping(source = "antrag.geskosten", target = "geskosten")
    @Mapping(source = "antrag.unbeddat", target = "unbeddat")
    public abstract BewilligungResponseDTO toDTO(Bewilligung bewilligung);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = "antrag", source = "antId", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Bewilligung toEntity(BewilligungCreateDTO bewilligungCreateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "antrag", ignore = true)
    @Mapping(target = "projnr", ignore = true)
    public abstract Bewilligung toEntity(BewilligungUpdateDTO bewilligungUpdateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "antrag", ignore = true)
    public abstract void update(Bewilligung source, @MappingTarget Bewilligung target);


}
