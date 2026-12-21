package de.muenchen.oss.foerdermittel.backend.projekt.dto;

import de.muenchen.oss.foerdermittel.backend.bauleitung.Bauleitung_;
import de.muenchen.oss.foerdermittel.backend.bauprogramm.Bauprogramm_;
import de.muenchen.oss.foerdermittel.backend.common.ReferenceMapper;
import de.muenchen.oss.foerdermittel.backend.foerderbereich.Foerderbereich_;
import de.muenchen.oss.foerdermittel.backend.krankenhaus.Krankenhaus_;
import de.muenchen.oss.foerdermittel.backend.kurzbezeichnung.Kurzbezeichnung_;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt;
import de.muenchen.oss.foerdermittel.backend.projekt.Projekt_;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektBasicDAO;
import de.muenchen.oss.foerdermittel.backend.projekt.dao.ProjektKrisofpDAO;
import de.muenchen.oss.foerdermittel.backend.siedlungsgebiet.Siedlungsgebiet_;
import de.muenchen.oss.foerdermittel.backend.stadtbezirk.Stadtbezirk_;
import de.muenchen.oss.foerdermittel.backend.unterabschnitt.Unterabschnitt_;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = { ReferenceMapper.class })
public abstract class ProjektMapper {

    private static final String FOB_FB = "fobFb";
    private static final String UAS_UA = "uasUa";
    private static final String KUR_KURZBEZ = "kurKurzbez";
    private static final String BEZ_STADTBEZIRK = "bezStadtbezirk";
    private static final String KRN_KRHNAME = "krnKrhname";
    private static final String SGT_SIEDLUNGSGEBIET = "sgtSiedlungsgebiet";
    private static final String BPG_BAUPROGRAMM = "bpgBauprogramm";
    private static final String BAULEITUNG = "bauleitung";

    @Mapping(source = Projekt_.PROJNR, target = "id")
    @Mapping(source = Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = FOB_FB)
    @Mapping(source = Projekt_.UAS_UA + "." + Unterabschnitt_.UA, target = UAS_UA)
    @Mapping(source = Projekt_.KUR_KURZBEZ + "." + Kurzbezeichnung_.KURZBEZ, target = KUR_KURZBEZ)
    @Mapping(source = Projekt_.BEZ_STADTBEZIRK + "." + Stadtbezirk_.STADTBEZIRK, target = BEZ_STADTBEZIRK)
    @Mapping(source = Projekt_.KRN_KRHNAME + "." + Krankenhaus_.KRHNAME, target = KRN_KRHNAME)
    @Mapping(source = Projekt_.SGT_SIEDLUNGSGEBIET + "." + Siedlungsgebiet_.SIEDLUNGSGEBIET, target = SGT_SIEDLUNGSGEBIET)
    @Mapping(source = Projekt_.BPG_BAUPROGRAMM + "." + Bauprogramm_.BAUPROGRAMM, target = BPG_BAUPROGRAMM)
    @Mapping(source = Projekt_.BAULEITUNG + "." + Bauleitung_.BAULEITUNG, target = BAULEITUNG)
    public abstract ProjektResponseDTO toDTO(Projekt projekt);

    @Mapping(target = Projekt_.HHPLAENE, ignore = true)
    @Mapping(target = Projekt_.FOB_FB, source = FOB_FB, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.UAS_UA, source = UAS_UA, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.KUR_KURZBEZ, source = KUR_KURZBEZ, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.KRN_KRHNAME, source = KRN_KRHNAME, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BEZ_STADTBEZIRK, source = BEZ_STADTBEZIRK, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.SGT_SIEDLUNGSGEBIET, source = SGT_SIEDLUNGSGEBIET, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BPG_BAUPROGRAMM, source = BPG_BAUPROGRAMM, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BAULEITUNG, source = BAULEITUNG, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Projekt toEntity(ProjektCreateDTO projektCreateDTO);

    @Mapping(target = Projekt_.PROJNR, ignore = true)
    @Mapping(target = Projekt_.JAHR, ignore = true)
    @Mapping(target = Projekt_.LFDNR1, ignore = true)
    @Mapping(target = Projekt_.LFDNR2, ignore = true)
    @Mapping(target = Projekt_.HHPLAENE, ignore = true)
    @Mapping(target = Projekt_.UAS_UA, ignore = true)
    @Mapping(target = Projekt_.FOB_FB, source = FOB_FB, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.KUR_KURZBEZ, source = KUR_KURZBEZ, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.KRN_KRHNAME, source = KRN_KRHNAME, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BEZ_STADTBEZIRK, source = BEZ_STADTBEZIRK, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.SGT_SIEDLUNGSGEBIET, source = SGT_SIEDLUNGSGEBIET, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BPG_BAUPROGRAMM, source = BPG_BAUPROGRAMM, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    @Mapping(target = Projekt_.BAULEITUNG, source = BAULEITUNG, qualifiedByName = ReferenceMapper.RESOLVE_DATABASE)
    public abstract Projekt toEntity(ProjektUpdateDTO projektUpdateDTO);

    @Mapping(target = Projekt_.PROJNR, ignore = true)
    @Mapping(target = Projekt_.JAHR, ignore = true)
    @Mapping(target = Projekt_.LFDNR1, ignore = true)
    @Mapping(target = Projekt_.LFDNR2, ignore = true)
    @Mapping(target = Projekt_.HHPLAENE, ignore = true)
    @Mapping(target = Projekt_.UAS_UA, ignore = true)
    public abstract void update(Projekt source, @MappingTarget Projekt target);

    public abstract List<ProjektFormContextDTO> toFormContext(List<Projekt> projektList);

    public abstract List<ProjektBasicFormContextDTO> toBasicFormContext(
            List<ProjektBasicDAO> projekte);

    public abstract List<ProjektKrisofpFormContextDTO> toKrisofpFormContext(
            List<ProjektKrisofpDAO> projekte);

    @Mapping(source = Projekt_.FOB_FB + "." + Foerderbereich_.FB, target = FOB_FB)
    @Mapping(source = Projekt_.BEZ_STADTBEZIRK + "." + Stadtbezirk_.STADTBEZIRK, target = BEZ_STADTBEZIRK)
    protected abstract ProjektFormContextDTO toFormContext(Projekt projekt);

}
