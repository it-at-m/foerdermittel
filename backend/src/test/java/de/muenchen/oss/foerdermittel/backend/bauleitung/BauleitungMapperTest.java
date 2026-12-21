package de.muenchen.oss.foerdermittel.backend.bauleitung;

import static org.assertj.core.api.Assertions.assertThat;

import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungCreateDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungMapper;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungResponseDTO;
import de.muenchen.oss.foerdermittel.backend.bauleitung.dto.BauleitungUpdateDTO;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

public class BauleitungMapperTest {

    private final BauleitungMapper bauleitungMapper = Mappers.getMapper(BauleitungMapper.class);

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            // given
            Bauleitung entity = new Bauleitung("1", "test");

            // when
            BauleitungResponseDTO dto = bauleitungMapper.toDTO(entity);

            // then
            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(entity.getBauleitung());
            assertThat(dto.bauleitung()).isEqualTo(entity.getBauleitung());
            assertThat(dto.bezeichnung()).isEqualTo(entity.getBezeichnung());
        }

    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            // given
            BauleitungCreateDTO dto = new BauleitungCreateDTO("1", "Test 1");

            // when
            Bauleitung entity = bauleitungMapper.toEntity(dto);

            // then
            assertThat(entity).isNotNull();
            assertThat(entity.getBauleitung()).isEqualTo(dto.bauleitung());
            assertThat(entity.getBezeichnung()).isEqualTo(dto.bezeichnung());
        }

        @Test
        void givenUpdateDTO_thenReturnsCorrectEntity() {
            // given
            BauleitungUpdateDTO dto = new BauleitungUpdateDTO("Test 2");

            // when
            Bauleitung entity = bauleitungMapper.toEntity(dto);

            // then
            assertThat(entity).isNotNull();
            assertThat(entity.getBauleitung()).isNull();
            assertThat(entity.getBezeichnung()).isEqualTo(dto.bezeichnung());
        }

    }

    @Nested
    class ToFormContext {

        @Test
        void givenEntityList_thenReturnsCorrectFormContextDTOList() {
            final Bauleitung entity1 = new Bauleitung("1", "Test 1");
            final Bauleitung entity2 = new Bauleitung("2", "Test 2");

            final List<BauleitungFormContextDTO> dtos = bauleitungMapper.toFormContext(List.of(entity1, entity2));

            assertThat(dtos).containsExactly(
                    new BauleitungFormContextDTO(entity1.getBauleitung(), entity1.getBezeichnung()),
                    new BauleitungFormContextDTO(entity2.getBauleitung(), entity2.getBezeichnung()));
        }

        @Test
        void givenEmptyEntityList_thenReturnsEmptyList() {
            assertThat(bauleitungMapper.toFormContext(List.of())).isEmpty();
        }

        @Test
        void givenNullEntityList_thenReturnsNull() {
            assertThat(bauleitungMapper.toFormContext(null)).isNull();
        }
    }

}
