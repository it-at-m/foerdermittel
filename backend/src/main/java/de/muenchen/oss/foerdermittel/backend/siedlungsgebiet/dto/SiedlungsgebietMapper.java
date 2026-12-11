package de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.dto;

import de.muenchen.oss.foerdermittel.backend.common.NumberMapper;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet_;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = NumberMapper.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals")
public abstract class SiedlungsgebietMapper {

    @Mapping(source = Siedlungsgebiet_.SIEDLUNGSGEBIET, target = "id", qualifiedByName = "bigDecimalToIntegerString")
    @Mapping(source = Siedlungsgebiet_.SIEDLUNGSGEBIET, target = "siedlungsgebiet")
    public abstract SiedlungsgebietResponseDTO toDTO(Siedlungsgebiet siedlungsgebiet);

    public abstract Siedlungsgebiet toEntity(SiedlungsgebietCreateDTO siedlungsgebietCreateDTO);

    @Mapping(target = Siedlungsgebiet_.SIEDLUNGSGEBIET, ignore = true)
    public abstract Siedlungsgebiet toEntity(SiedlungsgebietUpdateDTO siedlungsgebietUpdateDTO);

    @Mapping(target = Siedlungsgebiet_.SIEDLUNGSGEBIET, ignore = true)
    public abstract void update(Siedlungsgebiet source, @MappingTarget Siedlungsgebiet target);

    public abstract List<SiedlungsgebietFormContextDTO> toFormContext(List<Siedlungsgebiet> siedlungsgebietList);

}
