package de.muenchen.oss.foerdermittel.backend.termin.dto;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import de.muenchen.oss.foerdermittel.backend.termin.Termin;
import de.muenchen.oss.foerdermittel.backend.termin.Termin_;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class TerminMapper {

    @Mapping(source = Termin_.ID, target = "id")
    @Mapping(source = Termin_.PROJEKT + "." + Projekt_.PROJNR, target = "projnr")
    @Mapping(source = Termin_.PROJEKT + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Termin_.PROJEKT + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Termin_.PROJEKT + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = "fob_fb")
    @Mapping(source = Termin_.PROJEKT + "." + Projekt_.BEZ_STADTBEZIRK + "." + Stadtbezirk_.STADTBEZIRK, target = "bez_stadtbezirk")
    public abstract TerminResponseDTO toDTO(Termin termin);

    @Mapping(target = Termin_.ID, ignore = true)
    @Mapping(target = Termin_.PROJEKT, source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Termin toEntity(TerminCreateDTO terminCreateDTO);

    @Mapping(target = Termin_.ID, ignore = true)
    @Mapping(target = Termin_.PROJEKT, ignore = true)
    public abstract Termin toEntity(TerminUpdateDTO terminUpdateDTO);

    @Mapping(target = Termin_.ID, ignore = true)
    @Mapping(target = Termin_.PROJEKT, ignore = true)
    public abstract void update(Termin source, @MappingTarget Termin target);

}
