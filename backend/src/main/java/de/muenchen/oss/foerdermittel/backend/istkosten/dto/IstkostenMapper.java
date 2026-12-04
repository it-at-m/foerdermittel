package de.muenchen.oss.foerdermittel.backend.istkosten.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.istkosten.Istkosten;
import de.muenchen.oss.foerdermittel.backend.istkosten.IstkostenPrimaryKey;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { IstkostenPrimaryKey.class, ReferenceMapper.class })
public abstract class IstkostenMapper {

    @Mapping(source = "id.projnr", target = "projnr")
    @Mapping(source = "id.jahr", target = "jahr")
    @Mapping(source = "id.monat", target = "monat")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fob_fb")
    public abstract IstkostenResponseDTO toDTO(Istkosten istkosten);

    @Mapping(target = "id.projnr", source = "projnr")
    @Mapping(target = "id.monat", source = "monat")
    @Mapping(target = "id.jahr", source = "jahr")
    @Mapping(target = "projekt", source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Istkosten toEntity(IstkostenCreateDTO istkostenCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract Istkosten toEntity(IstkostenUpdateDTO istkostenUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract void update(Istkosten source, @MappingTarget Istkosten target);

}
