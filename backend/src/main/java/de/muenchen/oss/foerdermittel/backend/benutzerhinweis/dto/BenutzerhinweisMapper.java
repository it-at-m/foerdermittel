package de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto;

import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.Benutzerhinweis;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class BenutzerhinweisMapper {

    public abstract BenutzerhinweisResponseDTO toDTO(Benutzerhinweis benutzerhinweis);

    public abstract Benutzerhinweis toEntity(BenutzerhinweisCreateDTO benutzerhinweisCreateDTO);

    @Mapping(target = "viewId", ignore = true)
    public abstract Benutzerhinweis toEntity(BenutzerhinweisUpdateDTO benutzerhinweisUpdateDTO);

    @Mapping(target = "viewId", ignore = true)
    public abstract void update(Benutzerhinweis source, @MappingTarget Benutzerhinweis target);

}
