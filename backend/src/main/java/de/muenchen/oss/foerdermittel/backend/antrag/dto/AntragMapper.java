package de.muenchen.oss.foerdermittel.backend.antrag.dto;

import de.muenchen.oss.foerdermittel.backend.antrag.Antrag;
import de.muenchen.oss.foerdermittel.backend.antrag.Antrag_;
import de.muenchen.oss.foerdermittel.backend.antrag.dao.AntragDAO;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class AntragMapper {

    @Mapping(source = Antrag_.PROJEKT + "." + Projekt_.PROJNR, target = "projnr")
    @Mapping(source = Antrag_.PROJEKT + "." + Projekt_.PNAME, target = "pname")
    @Mapping(source = Antrag_.PROJEKT + "." + Projekt_.PSTRASSE, target = "pstrasse")
    @Mapping(source = Antrag_.PROJEKT + "." + Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = "fobFb")
    @Mapping(source = Antrag_.PROJEKT + "." + Projekt_.BEZ_STADTBEZIRK + "." + Stadtbezirk_.STADTBEZIRK, target = "bezStadtbezirk")
    public abstract AntragResponseDTO toDTO(Antrag antrag);

    @Mapping(target = Antrag_.ID, ignore = true)
    @Mapping(target = Antrag_.PROJEKT, source = "projnr", qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Antrag toEntity(AntragCreateDTO antragCreateDTO);

    @Mapping(target = Antrag_.ID, ignore = true)
    @Mapping(target = Antrag_.PROJEKT, ignore = true)
    public abstract Antrag toEntity(AntragUpdateDTO antragUpdateDTO);

    @Mapping(target = Antrag_.ID, ignore = true)
    @Mapping(target = Antrag_.PROJEKT, ignore = true)
    public abstract void update(Antrag source, @MappingTarget Antrag target);

    public abstract List<AntragBasicFormContextDTO> toBasicFormContext(List<AntragDAO> antraege);

}
