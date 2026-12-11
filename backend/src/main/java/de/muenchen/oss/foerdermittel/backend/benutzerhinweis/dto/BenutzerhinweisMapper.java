package de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto;

import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.Benutzerhinweis;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.Benutzerhinweis_;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class BenutzerhinweisMapper {

    public abstract BenutzerhinweisResponseDTO toDTO(Benutzerhinweis benutzerhinweis);

    public abstract Benutzerhinweis toEntity(BenutzerhinweisCreateDTO benutzerhinweisCreateDTO);

    @Mapping(target = Benutzerhinweis_.VIEW_ID, ignore = true)
    public abstract Benutzerhinweis toEntity(BenutzerhinweisUpdateDTO benutzerhinweisUpdateDTO);

    @Mapping(target = Benutzerhinweis_.VIEW_ID, ignore = true)
    public abstract void update(Benutzerhinweis source, @MappingTarget Benutzerhinweis target);

}
