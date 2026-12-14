package de.muenchen.oss.foerdermittel.backend.istkosten.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.istkosten.Istkosten;
import de.muenchen.oss.foerdermittel.backend.istkosten.IstkostenPrimaryKey;
import de.muenchen.oss.foerdermittel.backend.istkosten.IstkostenPrimaryKey_;
import de.muenchen.oss.foerdermittel.backend.istkosten.Istkosten_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { IstkostenPrimaryKey.class, ReferenceMapper.class })
public abstract class IstkostenMapper {

    @Mapping(source = Istkosten_.ID + "." + IstkostenPrimaryKey_.PROJNR, target = "projnr")
    @Mapping(source = Istkosten_.ID + "." + IstkostenPrimaryKey_.JAHR, target = "jahr")
    @Mapping(source = Istkosten_.ID + "." + IstkostenPrimaryKey_.MONAT, target = "monat")
    @Mapping(source = Istkosten_.ID, target = "id")
    @Mapping(source = Istkosten_.PROJEKT + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Istkosten_.PROJEKT + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Istkosten_.PROJEKT + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = "fob_fb")
    public abstract IstkostenResponseDTO toDTO(Istkosten istkosten);

    @Mapping(target = Istkosten_.ID + "." + IstkostenPrimaryKey_.PROJNR, source = "projnr")
    @Mapping(target = Istkosten_.ID + "." + IstkostenPrimaryKey_.MONAT, source = "monat")
    @Mapping(target = Istkosten_.ID + "." + IstkostenPrimaryKey_.JAHR, source = "jahr")
    @Mapping(target = Istkosten_.PROJEKT, source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Istkosten toEntity(IstkostenCreateDTO istkostenCreateDTO);

    @Mapping(target = Istkosten_.PROJEKT, ignore = true)
    @Mapping(target = Istkosten_.ID, ignore = true)
    public abstract Istkosten toEntity(IstkostenUpdateDTO istkostenUpdateDTO);

    @Mapping(target = Istkosten_.PROJEKT, ignore = true)
    @Mapping(target = Istkosten_.ID, ignore = true)
    public abstract void update(Istkosten source, @MappingTarget Istkosten target);

}
