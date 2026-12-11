package de.muenchen.oss.foerdermittel.backend.projekt;

import static de.muenchen.oss.foerdermittel.backend.common.SpecificationUtils.addContains;
import static de.muenchen.oss.foerdermittel.backend.common.SpecificationUtils.addEquals;

import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung_;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt_;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class ProjektSpecifications {

    private ProjektSpecifications() {
    }

    public static Specification<Projekt> filter(final ProjektFilter filter) {
        final List<Specification<Projekt>> specifications = new ArrayList<>();
        addContains(specifications, filter.projnr(), Projekt_.projnr);
        addEquals(specifications, filter.fobFb(), Projekt_.fobFb, Foerderbereich_.fb);
        addEquals(specifications, filter.kurKurzbez(), Projekt_.kurKurzbez, Kurzbezeichnung_.kurzbez);
        addEquals(specifications, filter.uasUa(), Projekt_.uasUa, Unterabschnitt_.ua);
        addContains(specifications, filter.pname(), Projekt_.pname);
        addContains(specifications, filter.pstrasse(), Projekt_.pstrasse);

        return Specification.allOf(specifications);
    }

}
