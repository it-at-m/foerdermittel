package de.muenchen.oss.foerdermittel.backend.termin.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.termin.Termin;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class TerminMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fob_fb")
    @Mapping(source = "projekt.bezStadtbezirk.stadtbezirk", target = "bez_stadtbezirk")
    public abstract TerminResponseDTO toDTO(Termin termin);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Termin toEntity(TerminCreateDTO terminCreateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    public abstract Termin toEntity(TerminUpdateDTO terminUpdateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projekt", ignore = true)
    public abstract void update(Termin source, @MappingTarget Termin target);

}
