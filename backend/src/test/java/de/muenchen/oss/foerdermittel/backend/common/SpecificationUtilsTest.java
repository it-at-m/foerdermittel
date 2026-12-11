package de.muenchen.oss.foerdermittel.backend.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich;
import de.muenchen.oss.foerdermittel.backend.hauptabschnitt.Hauptabschnitt;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.metamodel.SingularAttribute;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

@SuppressWarnings("unchecked")
class SpecificationUtilsTest {

    @Test
    void givenContainsValueWithWildcards_thenEscapesWildcardsAndUsesTypedAttribute() {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        final SingularAttribute<Projekt, String> attribute = mock(SingularAttribute.class);
        final Root<Projekt> root = mock(Root.class);
        final Path<String> path = mock(Path.class);
        final CriteriaBuilder builder = mock(CriteriaBuilder.class);
        final Predicate predicate = mock(Predicate.class);
        when(root.get(attribute)).thenReturn(path);
        when(path.as(String.class)).thenReturn(path);
        when(builder.lower(path)).thenReturn(path);
        when(builder.like(path, "%a\\%b\\_c\\\\d%", '\\')).thenReturn(predicate);

        SpecificationUtils.addContains(specifications, "A%B_C\\D", attribute);

        assertThat(specifications).hasSize(1);
        assertThat(specifications.getFirst().toPredicate(root, null, builder)).isSameAs(predicate);
        verify(root).get(attribute);
    }

    @Test
    void givenPathWithThreeAttributes_thenContainsAndEqualsUseNestedPath() {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        final SingularAttribute<Projekt, Unterabschnitt> association = mock(SingularAttribute.class);
        final SingularAttribute<Unterabschnitt, Hauptabschnitt> nestedAssociation = mock(SingularAttribute.class);
        final SingularAttribute<Hauptabschnitt, String> attribute = mock(SingularAttribute.class);
        final Root<Projekt> root = mock(Root.class);
        final Path<Unterabschnitt> associationPath = mock(Path.class);
        final Path<Hauptabschnitt> nestedPath = mock(Path.class);
        final Path<String> path = mock(Path.class);
        final CriteriaBuilder builder = mock(CriteriaBuilder.class);
        final Predicate containsPredicate = mock(Predicate.class);
        final Predicate equalsPredicate = mock(Predicate.class);
        when(root.get(association)).thenReturn(associationPath);
        when(associationPath.get(nestedAssociation)).thenReturn(nestedPath);
        when(nestedPath.get(attribute)).thenReturn(path);
        when(path.as(String.class)).thenReturn(path);
        when(builder.lower(path)).thenReturn(path);
        when(builder.like(path, "%test%", '\\')).thenReturn(containsPredicate);
        when(builder.equal(path, "test")).thenReturn(equalsPredicate);

        SpecificationUtils.addContains(specifications, "test", association, nestedAssociation, attribute);
        SpecificationUtils.addEquals(specifications, "test", association, nestedAssociation, attribute);

        assertThat(specifications).hasSize(2);
        assertThat(specifications.get(0).toPredicate(root, null, builder)).isSameAs(containsPredicate);
        assertThat(specifications.get(1).toPredicate(root, null, builder)).isSameAs(equalsPredicate);
    }

    @Test
    void givenTypedAssociationAndValue_thenEqualsTraversesAssociationAndPreservesValue() {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        final SingularAttribute<Projekt, Foerderbereich> association = mock(SingularAttribute.class);
        final SingularAttribute<Foerderbereich, BigDecimal> attribute = mock(SingularAttribute.class);
        final Root<Projekt> root = mock(Root.class);
        final Path<Foerderbereich> associationPath = mock(Path.class);
        final Path<BigDecimal> path = mock(Path.class);
        final CriteriaBuilder builder = mock(CriteriaBuilder.class);
        final Predicate predicate = mock(Predicate.class);
        when(root.get(association)).thenReturn(associationPath);
        when(associationPath.get(attribute)).thenReturn(path);
        when(builder.equal(path, "99")).thenReturn(predicate);

        SpecificationUtils.addEquals(specifications, "99", association, attribute);

        assertThat(specifications).hasSize(1);
        assertThat(specifications.getFirst().toPredicate(root, null, builder)).isSameAs(predicate);
        verify(associationPath).get(attribute);
    }

    @Test
    void givenTypedDirectAttribute_thenEqualsUsesAttribute() {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        final SingularAttribute<Projekt, String> attribute = mock(SingularAttribute.class);
        final Root<Projekt> root = mock(Root.class);
        final Path<String> path = mock(Path.class);
        final CriteriaBuilder builder = mock(CriteriaBuilder.class);
        final Predicate predicate = mock(Predicate.class);
        when(root.get(attribute)).thenReturn(path);
        when(builder.equal(path, "name")).thenReturn(predicate);

        SpecificationUtils.addEquals(specifications, "name", attribute);

        assertThat(specifications).hasSize(1);
        assertThat(specifications.getFirst().toPredicate(root, null, builder)).isSameAs(predicate);
        verify(root).get(attribute);
    }

    @Test
    void givenNullAndBlankValues_thenNoSpecificationsAreAdded() {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        final SingularAttribute<Projekt, String> attribute = mock(SingularAttribute.class);

        SpecificationUtils.addContains(specifications, null, attribute);
        SpecificationUtils.addContains(specifications, " ", attribute);
        SpecificationUtils.addEquals(specifications, null, attribute);
        SpecificationUtils.addEquals(specifications, " ", attribute);

        assertThat(specifications).isEmpty();
    }
}
