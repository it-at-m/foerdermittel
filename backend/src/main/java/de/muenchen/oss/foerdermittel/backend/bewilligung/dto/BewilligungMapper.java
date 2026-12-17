package de.muenchen.oss.foerdermittel.backend.bewilligung.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag_;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Bewilligung;
import de.muenchen.oss.foerdermittel.backend.bewilligung.Bewilligung_;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(uses = { ReferenceMapper.class })
public abstract class BewilligungMapper {

    @Mapping(source = Bewilligung_.PROJEKT + "." + Projekt_.PROJNR, target = "projnr")
    @Mapping(source = Bewilligung_.PROJEKT + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Bewilligung_.PROJEKT + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Bewilligung_.PROJEKT + "." + Projekt_.FOB_FB + ".fb", target = "fobFb")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ID, target = "antId")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ANTRAGSDATUM, target = "antragsdatum")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ANTRAGSTYP, target = "antragstyp")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ZWFKOSTEN, target = "zwfkosten")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ASU_Z, target = "asuZ")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ASU_D, target = "asuD")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.ASU_K, target = "asuK")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.GESKOSTEN, target = "geskosten")
    @Mapping(source = Bewilligung_.ANTRAG + "." + Antrag_.UNBEDDAT, target = "unbeddat")
    public abstract BewilligungResponseDTO toDTO(Bewilligung bewilligung);

    @Mapping(target = Bewilligung_.ID, ignore = true)
    @Mapping(target = Bewilligung_.PROJEKT, source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Bewilligung_.ANTRAG, source = "antId", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Bewilligung toEntity(BewilligungCreateDTO bewilligungCreateDTO);

    @Mapping(target = Bewilligung_.ID, ignore = true)
    @Mapping(target = Bewilligung_.PROJEKT, ignore = true)
    @Mapping(target = Bewilligung_.ANTRAG, ignore = true)
    @Mapping(target = Bewilligung_.PROJNR, ignore = true)
    public abstract Bewilligung toEntity(BewilligungUpdateDTO bewilligungUpdateDTO);

    @Mapping(target = Bewilligung_.ID, ignore = true)
    @Mapping(target = Bewilligung_.PROJEKT, ignore = true)
    @Mapping(target = Bewilligung_.ANTRAG, ignore = true)
    public abstract void update(Bewilligung source, @MappingTarget Bewilligung target);

    public abstract List<BewilligungResponseDTO> toFormContext(List<Bewilligung> bewilligungen);

    // Copy non-null values from the previous Bewilligung without overwriting existing target values with null.
    // Notizen, Aktenzeichen and Bewilligungsdatum are not included because they must be set anew.
    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = Bewilligung_.AFSATZ, source = Bewilligung_.AFSATZ)
    @Mapping(target = Bewilligung_.BFSATZ, source = Bewilligung_.BFSATZ)
    @Mapping(target = Bewilligung_.BZWFKOSTEN, source = Bewilligung_.BZWFKOSTEN)
    @Mapping(target = Bewilligung_.BZUWENDUNG_Z, source = Bewilligung_.BZUWENDUNG_Z)
    @Mapping(target = Bewilligung_.BZUWENDUNG_D, source = Bewilligung_.BZUWENDUNG_D)
    @Mapping(target = Bewilligung_.BZUWENDUNG_K, source = Bewilligung_.BZUWENDUNG_K)
    @Mapping(target = Bewilligung_.GESZUWENDUNGEN, source = Bewilligung_.GESZUWENDUNGEN)
    @Mapping(target = Bewilligung_.GESKONNEX, source = Bewilligung_.GESKONNEX)
    @Mapping(target = Bewilligung_.BZUWART, source = Bewilligung_.BZUWART)
    @Mapping(target = Bewilligung_.KRW, source = Bewilligung_.KRW)
    public abstract void copyValues(Bewilligung source, @MappingTarget Bewilligung target);
}
