package de.muenchen.oss.foerdermittel.backend.stadtbezirksliste;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameCreateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteFormContextDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameStadtbezirkslisteMapper;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.ListennameUpdateDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteAssignmentResponseDTO;
import de.muenchen.oss.foerdermittel.backend.stadtbezirksliste.dto.StadtbezirkslisteResponseDTO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ListennameStadtbezirkslisteMapperTest {

    @Mock
    private ReferenceMapper referenceMapper;

    @InjectMocks
    private final ListennameStadtbezirkslisteMapper mapper = Mappers.getMapper(ListennameStadtbezirkslisteMapper.class);

    @Nested
    class ToDTO {

        @Test
        void givenEntity_thenReturnsCorrectDTO() {
            // given
            Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Altstadt");

            Stadtbezirksliste entity = new Stadtbezirksliste();
            entity.setId(new StadtbezirkslistePrimaryKey("SL1", BigDecimal.ONE));
            entity.setStadtbezirk(stadtbezirk);
            entity.setBezeichnung("Test");

            // when
            StadtbezirkslisteAssignmentResponseDTO dto = mapper.toDTO(entity);

            // then
            assertThat(dto).isNotNull();
            assertThat(dto.stadtbezirkId()).isEqualTo(BigDecimal.ONE);
            assertThat(dto.stadtbezirkBezeichnung()).isEqualTo("Altstadt");
            assertThat(dto.bezeichnung()).isEqualTo("Test");
        }
    }

    @Nested
    class ToEntity {

        @Test
        void givenDTO_thenReturnsCorrectEntity() {
            // given
            StadtbezirkslisteAssignmentResponseDTO dto = new StadtbezirkslisteAssignmentResponseDTO(
                    BigDecimal.ONE,
                    "Altstadt",
                    "Test");
            Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Database name");
            when(referenceMapper.resolve(BigDecimal.ONE, Stadtbezirk.class)).thenReturn(stadtbezirk);

            // when
            Stadtbezirksliste entity = mapper.toEntity(dto);

            // then
            assertThat(entity).isNotNull();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getListenName()).isNull();
            assertThat(entity.getStadtbezirk()).isSameAs(stadtbezirk);
            assertThat(entity.getBezeichnung()).isEqualTo("Test");
        }
    }

    @Test
    void givenListenname_thenMapsAssignmentsToResponse() {
        Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Altstadt");
        Stadtbezirksliste assignment = new Stadtbezirksliste(new StadtbezirkslistePrimaryKey("SL1", BigDecimal.ONE), null, stadtbezirk, "Test");
        Listenname entity = new Listenname("SL1", "Liste", List.of(assignment));

        StadtbezirkslisteResponseDTO dto = mapper.toDTO(entity);

        assertThat(dto.id()).isEqualTo("SL1");
        assertThat(dto.kurzbez()).isEqualTo("SL1");
        assertThat(dto.bezeichnung()).isEqualTo("Liste");
        assertThat(dto.assignedStadtbezirke()).isEqualTo(List.of(new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.ONE, "Altstadt", "Test")));
    }

    @Test
    void givenCreateDTO_thenMapsAndLinksAssignments() {
        StadtbezirkslisteAssignmentResponseDTO assignmentDTO = new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.ONE, "Altstadt", "Test");
        ListennameCreateDTO dto = new ListennameCreateDTO("SL1", "Liste", List.of(assignmentDTO));
        Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Database name");
        when(referenceMapper.resolve(BigDecimal.ONE, Stadtbezirk.class)).thenReturn(stadtbezirk);

        Listenname entity = mapper.toEntity(dto);

        assertThat(entity.getKurzbez()).isEqualTo("SL1");
        assertThat(entity.getBezeichnung()).isEqualTo("Liste");
        assertThat(entity.getStadtbezirkslisten().size()).isEqualTo(1);
        Stadtbezirksliste assignment = entity.getStadtbezirkslisten().getFirst();
        assertThat(assignment.getId()).isEqualTo(new StadtbezirkslistePrimaryKey("SL1", BigDecimal.ONE));
        assertThat(assignment.getListenName()).isSameAs(entity);
        assertThat(assignment.getStadtbezirk()).isSameAs(stadtbezirk);
        assertThat(assignment.getBezeichnung()).isEqualTo("Test");
        assertThat(mapper.toDTO(entity).assignedStadtbezirke().getFirst().stadtbezirkBezeichnung()).isEqualTo("Database name");
    }

    @Test
    void givenUpdateDTO_thenMapsAndLinksAssignmentsToExistingEntity() {
        StadtbezirkslisteAssignmentResponseDTO assignmentDTO = new StadtbezirkslisteAssignmentResponseDTO(BigDecimal.ONE, "Altstadt", "Test");
        ListennameUpdateDTO dto = new ListennameUpdateDTO("Neue Liste", List.of(assignmentDTO));
        Listenname target = new Listenname("SL1", "Alte Liste", new ArrayList<>());
        Stadtbezirk stadtbezirk = new Stadtbezirk(BigDecimal.ONE, "Database name");
        when(referenceMapper.resolve(BigDecimal.ONE, Stadtbezirk.class)).thenReturn(stadtbezirk);

        Listenname source = mapper.toEntity(dto);
        mapper.update(source, target);

        assertThat(source.getKurzbez()).isNull();
        assertThat(target.getKurzbez()).isEqualTo("SL1");
        assertThat(target.getBezeichnung()).isEqualTo("Neue Liste");
        assertThat(target.getStadtbezirkslisten().size()).isEqualTo(1);
        Stadtbezirksliste assignment = target.getStadtbezirkslisten().getFirst();
        assertThat(assignment.getListenName()).isSameAs(target);
        assertThat(assignment.getId()).isEqualTo(new StadtbezirkslistePrimaryKey("SL1", BigDecimal.ONE));
        assertThat(assignment.getStadtbezirk()).isSameAs(stadtbezirk);
        assertThat(assignment.getBezeichnung()).isEqualTo("Test");
    }

    @Nested
    class ToFormContext {

        @Test
        void givenEntityList_thenReturnsCorrectFormContextDTOList() {
            // given
            Listenname entity1 = new Listenname("SL1", "Test 1", List.of());
            Listenname entity2 = new Listenname("SL2", "Test 2", List.of());

            List<Listenname> entities = List.of(entity1, entity2);

            // when
            List<ListennameStadtbezirkslisteFormContextDTO> dtos = mapper.toFormContext(entities);

            // then
            assertThat(dtos.size()).isEqualTo(2);

            assertThat(dtos.get(0).kurzbez()).isEqualTo(entity1.getKurzbez());
            assertThat(dtos.get(0).bezeichnung()).isEqualTo(entity1.getBezeichnung());

            assertThat(dtos.get(1).kurzbez()).isEqualTo(entity2.getKurzbez());
            assertThat(dtos.get(1).bezeichnung()).isEqualTo(entity2.getBezeichnung());
        }
    }
}
