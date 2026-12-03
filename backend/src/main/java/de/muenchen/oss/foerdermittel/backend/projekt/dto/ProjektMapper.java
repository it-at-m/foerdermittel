package de.muenchen.oss.foerdermittel.backend.projekt.dto;

import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektBasicDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektKrisofpDAO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class ProjektMapper {

    private static final String FOB_FB = "fobFb";
    private static final String UAS_UA = "uasUa";
    private static final String KUR_KURZBEZ = "kurKurzbez";
    private static final String BEZ_STADTBEZIRK = "bezStadtbezirk";
    private static final String KRN_KRHNAME = "krnKrhname";
    private static final String SGT_SIEDLUNGSGEBIET = "sgtSiedlungsgebiet";
    private static final String BPG_BAUPROGRAMM = "bpgBauprogramm";
    private static final String HH_PLAENE = "hhplaene";

    @Mapping(source = "projnr", target = "id")
    @Mapping(source = "fobFb.fb", target = FOB_FB)
    @Mapping(source = "uasUa.ua", target = UAS_UA)
    @Mapping(source = "kurKurzbez.kurzbez", target = KUR_KURZBEZ)
    @Mapping(source = "bezStadtbezirk.stadtbezirk", target = BEZ_STADTBEZIRK)
    @Mapping(source = "krnKrhname.krhname", target = KRN_KRHNAME)
    @Mapping(source = "sgtSiedlungsgebiet.siedlungsgebiet", target = SGT_SIEDLUNGSGEBIET)
    @Mapping(source = "bpgBauprogramm.bauprogramm", target = BPG_BAUPROGRAMM)
    public abstract ProjektResponseDTO toDTO(Projekt projekt);

    @Mapping(target = FOB_FB, ignore = true)
    @Mapping(target = UAS_UA, ignore = true)
    @Mapping(target = KUR_KURZBEZ, ignore = true)
    @Mapping(target = KRN_KRHNAME, ignore = true)
    @Mapping(target = BEZ_STADTBEZIRK, ignore = true)
    @Mapping(target = SGT_SIEDLUNGSGEBIET, ignore = true)
    @Mapping(target = BPG_BAUPROGRAMM, ignore = true)
    @Mapping(target = HH_PLAENE, ignore = true)
    public abstract Projekt toEntity(ProjektCreateDTO projektCreateDTO);

    @Mapping(target = "projnr", ignore = true)
    @Mapping(target = "jahr", ignore = true)
    @Mapping(target = "lfdnr1", ignore = true)
    @Mapping(target = "lfdnr2", ignore = true)
    @Mapping(target = UAS_UA, ignore = true)
    @Mapping(target = FOB_FB, ignore = true)
    @Mapping(target = KUR_KURZBEZ, ignore = true)
    @Mapping(target = KRN_KRHNAME, ignore = true)
    @Mapping(target = BEZ_STADTBEZIRK, ignore = true)
    @Mapping(target = SGT_SIEDLUNGSGEBIET, ignore = true)
    @Mapping(target = BPG_BAUPROGRAMM, ignore = true)
    @Mapping(target = HH_PLAENE, ignore = true)
    public abstract Projekt toEntity(ProjektUpdateDTO projektUpdateDTO);

    @Mapping(target = "projnr", ignore = true)
    @Mapping(target = "jahr", ignore = true)
    @Mapping(target = "lfdnr1", ignore = true)
    @Mapping(target = "lfdnr2", ignore = true)
    @Mapping(target = UAS_UA, ignore = true)
    @Mapping(target = FOB_FB, ignore = true)
    @Mapping(target = KUR_KURZBEZ, ignore = true)
    @Mapping(target = KRN_KRHNAME, ignore = true)
    @Mapping(target = BEZ_STADTBEZIRK, ignore = true)
    @Mapping(target = SGT_SIEDLUNGSGEBIET, ignore = true)
    @Mapping(target = BPG_BAUPROGRAMM, ignore = true)
    @Mapping(target = HH_PLAENE, ignore = true)
    public abstract void update(Projekt source, @MappingTarget Projekt target);

    public abstract List<ProjektFormContextDTO> toFormContext(List<Projekt> projektList);

    public abstract List<ProjektBasicFormContextDTO> toBasicFormContext(
            List<ProjektBasicDAO> projekte);

    public abstract List<ProjektKrisofpFormContextDTO> toKrisofpFormContext(
            List<ProjektKrisofpDAO> projekte);

    @Mapping(source = "fobFb.fb", target = FOB_FB)
    @Mapping(source = "bezStadtbezirk.stadtbezirk", target = BEZ_STADTBEZIRK)
    protected abstract ProjektFormContextDTO toFormContext(Projekt projekt);

}
