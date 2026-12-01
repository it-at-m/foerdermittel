package de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.dto;

import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class KurzbezeichnungMapper {

    @Mapping(source = "kurzbez", target = "id")
    @Mapping(source = "kurzbez", target = "kurzbez")
    public abstract KurzbezeichnungResponseDTO toDTO(Kurzbezeichnung kurzbezeichnung);

    public abstract Kurzbezeichnung toEntity(KurzbezeichnungCreateDTO kurzbezeichnungCreateDTO);

    @Mapping(target = "kurzbez", ignore = true)
    public abstract Kurzbezeichnung toEntity(KurzbezeichnungUpdateDTO kurzbezeichnungUpdateDTO);

    @Mapping(target = "kurzbez", ignore = true)
    public abstract void update(Kurzbezeichnung source, @MappingTarget Kurzbezeichnung target);

    public abstract List<KurzbezeichnungFormContextDTO> toFormContext(List<Kurzbezeichnung> kurzbezeichnungList);

}
