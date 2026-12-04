package de.muenchen.oss.foerdermittel.backend.benutzerhinweis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisCreateDTO;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisMapper;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisResponseDTO;
import de.muenchen.oss.foerdermittel.backend.benutzerhinweis.dto.BenutzerhinweisUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.common.NotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BenutzerhinweisServiceTest {
    private static final String TEST_STRING = "testString";

    @Mock
    private BenutzerhinweisRepository benutzerhinweisRepository;

    @Mock
    private BenutzerhinweisMapper benutzerhinweisMapper;

    @InjectMocks
    private BenutzerhinweisService unitUnderTest;

    @Nested
    class GetBenutzerhinweis {
        @Test
        void givenIdExists_thenReturnEntity() {
            // Given
            final String id = "test";
            final Benutzerhinweis entity = new Benutzerhinweis(id, TEST_STRING, TEST_STRING, TEST_STRING);
            when(benutzerhinweisRepository.findById(id)).thenReturn(Optional.of(entity));

            // When
            final Benutzerhinweis result = unitUnderTest.getBenutzerhinweis(id);

            // Then
            verify(benutzerhinweisRepository, times(1)).findById(id);
            assertThat(result).usingRecursiveComparison().isEqualTo(entity);
        }

        @Test
        void givenIdNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "test";
            when(benutzerhinweisRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.getBenutzerhinweis(id));

            // Then
            verify(benutzerhinweisRepository, times(1)).findById(id);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Benutzerhinweis.class.getSimpleName(), id));
        }
    }

    @Nested
    class CreateBenutzerhinweis {
        @Test
        void givenBenutzerhinweis_thenInsertEntityAndReturnResponse() {
            // Given
            final BenutzerhinweisCreateDTO createDTO = new BenutzerhinweisCreateDTO("test", TEST_STRING, TEST_STRING, TEST_STRING);
            final Benutzerhinweis entityToInsert = new Benutzerhinweis("test", TEST_STRING, TEST_STRING, TEST_STRING);
            final Benutzerhinweis savedEntity = new Benutzerhinweis("test", TEST_STRING, TEST_STRING, TEST_STRING);
            final BenutzerhinweisResponseDTO expectedResponse = new BenutzerhinweisResponseDTO("test", TEST_STRING, TEST_STRING, TEST_STRING);
            when(benutzerhinweisMapper.toEntity(createDTO)).thenReturn(entityToInsert);
            when(benutzerhinweisRepository.insert(entityToInsert)).thenReturn(savedEntity);
            when(benutzerhinweisMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BenutzerhinweisResponseDTO result = unitUnderTest.createBenutzerhinweis(createDTO);

            // Then
            verify(benutzerhinweisMapper, times(1)).toEntity(createDTO);
            verify(benutzerhinweisRepository, times(1)).insert(entityToInsert);
            verify(benutzerhinweisMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }
    }

    @Nested
    class UpdateBenutzerhinweis {
        @Test
        void givenEntityExists_thenUpdateEntityAndReturnResponse() {
            // Given
            final String id = "test";
            final BenutzerhinweisUpdateDTO updateDTO = new BenutzerhinweisUpdateDTO("updated", "updated", "updated");
            final Benutzerhinweis entityToUpdate = new Benutzerhinweis(null, "updated", "updated", "updated");
            final Benutzerhinweis foundEntity = new Benutzerhinweis(id, TEST_STRING, TEST_STRING, TEST_STRING);
            final Benutzerhinweis savedEntity = new Benutzerhinweis(id, "updated", "updated", "updated");
            final BenutzerhinweisResponseDTO expectedResponse = new BenutzerhinweisResponseDTO(id, "updated", "updated", "updated");
            when(benutzerhinweisRepository.findById(id)).thenReturn(Optional.of(foundEntity));
            when(benutzerhinweisMapper.toEntity(updateDTO)).thenReturn(entityToUpdate);
            when(benutzerhinweisRepository.update(foundEntity)).thenReturn(savedEntity);
            when(benutzerhinweisMapper.toDTO(savedEntity)).thenReturn(expectedResponse);

            // When
            final BenutzerhinweisResponseDTO result = unitUnderTest.updateBenutzerhinweis(updateDTO, id);

            // Then
            verify(benutzerhinweisRepository, times(1)).findById(id);
            verify(benutzerhinweisMapper, times(1)).toEntity(updateDTO);
            verify(benutzerhinweisMapper, times(1)).update(entityToUpdate, foundEntity);
            verify(benutzerhinweisRepository, times(1)).update(foundEntity);
            verify(benutzerhinweisMapper, times(1)).toDTO(savedEntity);
            assertThat(result).isSameAs(expectedResponse);
        }

        @Test
        void givenEntityNotExists_thenThrowNotFoundException() {
            // Given
            final String id = "test";
            final BenutzerhinweisUpdateDTO updateDTO = new BenutzerhinweisUpdateDTO(TEST_STRING, TEST_STRING, TEST_STRING);
            when(benutzerhinweisRepository.findById(id)).thenReturn(Optional.empty());

            // When
            final Exception exception = Assertions.assertThrows(NotFoundException.class, () -> unitUnderTest.updateBenutzerhinweis(updateDTO, id));

            // Then
            verify(benutzerhinweisRepository, times(1)).findById(id);
            verify(benutzerhinweisRepository, never()).update(any());
            verifyNoInteractions(benutzerhinweisMapper);
            assertThat(exception.getMessage()).isEqualTo(String.format("The %s with ID %s was not found.", Benutzerhinweis.class.getSimpleName(), id));
        }
    }

}
