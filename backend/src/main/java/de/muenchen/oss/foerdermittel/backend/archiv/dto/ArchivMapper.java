package de.muenchen.oss.foerdermittel.backend.archiv.dto;

import de.muenchen.oss.foerdermittel.backend.archiv.Archiv;
import de.muenchen.oss.foerdermittel.backend.archiv.Archiv_;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class ArchivMapper {

    @Mapping(source = Archiv_.ID, target = "id")
    @Mapping(source = Archiv_.PROJEKT + "." + Projekt_.PROJNR, target = "projnr")
    @Mapping(source = Archiv_.PROJEKT + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Archiv_.PROJEKT + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Archiv_.PROJEKT + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = "fob_fb")
    public abstract ArchivResponseDTO toDTO(Archiv archiv);

    @Mapping(target = Archiv_.ID, ignore = true)
    @Mapping(target = Archiv_.PROJEKT, source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Archiv toEntity(ArchivCreateDTO archivCreateDTO);

    @Mapping(target = Archiv_.ID, ignore = true)
    @Mapping(target = Archiv_.PROJEKT, ignore = true)
    public abstract Archiv toEntity(ArchivUpdateDTO archivUpdateDTO);

    @Mapping(target = Archiv_.ID, ignore = true)
    @Mapping(target = Archiv_.PROJEKT, ignore = true)
    public abstract void update(Archiv source, @MappingTarget Archiv target);

}
