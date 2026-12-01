package de.muenchen.oss.foerdermittel.backend.termin.dto;

import de.muenchen.oss.foerdermittel.backend.termin.Termin;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class TerminMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fob_fb")
    @Mapping(source = "projekt.bezStadtbezirk.stadtbezirk", target = "bez_stadtbezirk")
    public abstract TerminResponseDTO toDTO(Termin termin);

    @Mapping(source = "projnr", target = "projekt.projnr")
    @Mapping(target = "id", ignore = true)
    public abstract Termin toEntity(TerminCreateDTO terminCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract Termin toEntity(TerminUpdateDTO terminUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract void update(Termin source, @MappingTarget Termin target);

}
