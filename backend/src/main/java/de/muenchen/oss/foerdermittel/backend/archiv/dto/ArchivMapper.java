package de.muenchen.oss.foerdermittel.backend.archiv.dto;

import de.muenchen.oss.foerdermittel.backend.archiv.Archiv;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class ArchivMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "projekt.projnr", target = "projnr")
    @Mapping(source = "projekt.pname", target = "pname")
    @Mapping(source = "projekt.pstrasse", target = "pstrasse")
    @Mapping(source = "projekt.fobFb.fb", target = "fob_fb")
    public abstract ArchivResponseDTO toDTO(Archiv archiv);

    @Mapping(source = "projnr", target = "projekt.projnr")
    @Mapping(target = "id", ignore = true)
    public abstract Archiv toEntity(ArchivCreateDTO archivCreateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract Archiv toEntity(ArchivUpdateDTO archivUpdateDTO);

    @Mapping(target = "projekt", ignore = true)
    @Mapping(target = "id", ignore = true)
    public abstract void update(Archiv source, @MappingTarget Archiv target);

}
