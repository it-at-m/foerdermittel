package de.muenchen.oss.foerdermittel.backend.unterabschnitt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittCreateDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittMapper;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittResponseDTO;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.dto.UnterabschnittUpdateDTO;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UnterabschnittMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private UnterabschnittMapper unterabschnittMapper = Mappers.getMapper(UnterabschnittMapper.class);

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            // Given
            final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("H", "test");
            final Unterabschnitt entity = new Unterabschnitt("K", "test", hauptabschnitt);

            // When
            final UnterabschnittResponseDTO dto = unterabschnittMapper.toDTO(entity);

            // Then
            assertThat(dto).isNotNull();
            assertThat(dto.id()).isEqualTo(entity.getUa());
            assertThat(dto.ua()).isEqualTo(entity.getUa());
            assertThat(dto.bezeichnung()).isEqualTo(entity.getBezeichnung());
            assertThat(dto.hasHa()).isEqualTo(hauptabschnitt.getHa());
            assertThat(dto.haBezeichnung()).isEqualTo(hauptabschnitt.getBezeichnung());
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenCreateDTO_thenReturnsCorrectEntity() {
            // Given
            final UnterabschnittCreateDTO dto = new UnterabschnittCreateDTO("K", "Test 1", "H");
            final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("H", "Hauptabschnitt");
            when(referenceMapper.resolve(dto.hasHa(), Hauptabschnitt.class)).thenReturn(hauptabschnitt);

            // When
            final Unterabschnitt entity = unterabschnittMapper.toEntity(dto);

            // Then
            assertThat(entity).isNotNull();
            assertThat(entity.getUa()).isEqualTo(dto.ua());
            assertThat(entity.getBezeichnung()).isEqualTo(dto.bezeichnung());
            assertThat(entity.getHasHa()).isSameAs(hauptabschnitt);
            verify(referenceMapper).resolve(dto.hasHa(), Hauptabschnitt.class);
        }

        @Test
        void givenUnknownHauptabschnitt_thenThrowNotFoundException() {
            final UnterabschnittCreateDTO dto = new UnterabschnittCreateDTO("K", "Test 1", "H");
            when(referenceMapper.resolve(dto.hasHa(), Hauptabschnitt.class)).thenThrow(new NotFoundException(Hauptabschnitt.class, dto.hasHa()));

            assertThrows(NotFoundException.class, () -> unterabschnittMapper.toEntity(dto));
        }

        @Test
        void givenUpdateDTO_thenReturnsCorrectEntity() {
            // Given
            final UnterabschnittUpdateDTO dto = new UnterabschnittUpdateDTO("Test 2");

            // When
            final Unterabschnitt entity = unterabschnittMapper.toEntity(dto);

            // Then
            assertThat(entity).isNotNull();
            assertThat(entity.getUa()).isNull();
            assertThat(entity.getBezeichnung()).isEqualTo(dto.bezeichnung());
            assertThat(entity.getHasHa()).isNull();
        }
    }

    @Test
    void givenUpdateSource_thenPreservesUaAndHauptabschnitt() {
        final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("H", "Hauptabschnitt");
        final Unterabschnitt target = new Unterabschnitt("K", "Original", hauptabschnitt);
        final Unterabschnitt source = new Unterabschnitt("L", "Updated", new Hauptabschnitt("I", "Other"));

        unterabschnittMapper.update(source, target);

        assertThat(target.getUa()).isEqualTo("K");
        assertThat(target.getHasHa()).isSameAs(hauptabschnitt);
        assertThat(target.getBezeichnung()).isEqualTo("Updated");
    }

    @Nested
    class ToFormContext {

        @Test
        void givenEntityList_thenReturnsCorrectFormContextDTOList() {
            // Given
            final Hauptabschnitt hauptabschnitt = new Hauptabschnitt("H", "Hauptabschnitt");
            final Unterabschnitt entity1 = new Unterabschnitt("K1", "Unterabschnitt 1", hauptabschnitt);
            final Unterabschnitt entity2 = new Unterabschnitt("K2", "Unterabschnitt 2", hauptabschnitt);

            final List<Unterabschnitt> entities = List.of(entity1, entity2);

            // When
            final List<UnterabschnittFormContextDTO> dtos = unterabschnittMapper.toFormContext(entities);

            // Then
            assertThat(dtos).hasSize(2);

            assertThat(dtos.get(0).ua()).isEqualTo(entity1.getUa());
            assertThat(dtos.get(0).bezeichnung()).isEqualTo(entity1.getBezeichnung());

            assertThat(dtos.get(1).ua()).isEqualTo(entity2.getUa());
            assertThat(dtos.get(1).bezeichnung()).isEqualTo(entity2.getBezeichnung());
        }

    }

}
