<template>
  <v-navigation-drawer
    v-model:rail="isRail"
    class="d-flex flex-column"
    color="grey-darken-4"
    :expand-on-hover="expandOnHover && !autocompleteMenuOpen"
    width="20%"
  >
    <div class="d-flex align-center px-2 pt-2">
      <span class="text-h6 ml-2 font-weight-bold">
        {{ isRail ? t("common.appAbbrev") : t("common.appName") }}
      </span>

      <v-spacer />

      <div
        class="d-flex align-center"
        :style="{ visibility: isRail ? 'hidden' : 'visible' }"
      >
        <theme-toggle-btn />
        <v-icon-btn
          v-tooltip:start="
            expandOnHover
              ? t('component.theNavigationDrawer.pin')
              : t('component.theNavigationDrawer.unpin')
          "
          color="accent"
          :icon="expandOnHover ? mdiPinOutline : mdiPin"
          variant="text"
          @click="expandOnHover = !expandOnHover"
        />
      </div>
    </div>

    <v-list class="pt-0">
      <v-list-item
        :prepend-avatar="avatarUrl"
        :subtitle="rolesText"
        :title="userInfoStore.userInfo?.name"
      />
    </v-list>

    <v-divider />

    <v-autocomplete
      v-if="!isRail"
      v-model="selectedTo"
      class="px-2 pt-2"
      density="compact"
      hide-details
      hide-no-data
      :items="searchableNavigationItems"
      :label="t('component.theNavigationDrawer.search')"
      theme="dark"
      variant="outlined"
      @update:menu="autocompleteMenuOpen = $event"
      @update:model-value="navigateToNavigationItem"
    />

    <v-list
      v-if="hasRole && !autocompleteMenuOpen"
      :color="isRail ? 'transparent' : 'accent'"
      density="compact"
      :items="navigationItems"
      nav
      open-strategy="single"
    />
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import type { NavigationItem } from "@/types/NavigationItem";

import {
  mdiChartBar,
  mdiDatabase,
  mdiFileChart,
  mdiMagnify,
  mdiNote,
  mdiPin,
  mdiPinOutline,
  mdiSitemap,
} from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";
import { VAutocomplete } from "vuetify/components";

import { getAvatarHref } from "@/apis/ad2imageavatar-client";
import ThemeToggleBtn from "@/components/common/ThemeToggleBtn.vue";
import useHasAnyRole from "@/composables/useHasAnyRole";
import { useUserInfoStore } from "@/stores/userinfo";
import { Role } from "@/types/Role";

const userInfoStore = useUserInfoStore();
const { t } = useI18n();

const hasRole = useHasAnyRole([
  Role.SACHBEARBEITUNG,
  Role.SACHBEARBEITUNG_HAUSHALT,
  Role.ADMIN,
]);

const rolesText = computed(() =>
  userInfoStore.currentRoles.length
    ? userInfoStore.currentRoles
        .map((role) => t(`common.roles.${role}`))
        .join(", ")
    : t("common.roles.noRole")
);

const isRail = ref(true);
const expandOnHover = ref(true);

const avatarUrl = computed(() => {
  return getAvatarHref(userInfoStore.userInfo?.preferred_username ?? "");
});

const navigationItems: NavigationItem[] = [
  {
    title: t("model.projekt.modelName", 2),
    props: {
      prependIcon: mdiSitemap,
    },
    children: [
      {
        title: t("model.projekt.modelName", 2),
        props: {
          to: "/projekte",
        },
      },
      {
        title: t("model.antrag.modelName", 2),
        props: {
          to: "/antraege",
        },
      },
      {
        title: t("model.bewilligung.modelName", 2),
      },
      {
        title: t("model.abruf.modelName", 2),
      },
      {
        title: t("model.termin.modelName", 2),
        props: {
          to: "/termine",
        },
      },
      {
        title: t("model.istkosten.modelName"),
        props: {
          to: "/istkosten",
        },
      },
      {
        title: t("model.archiv.modelName"),
        props: {
          to: "/archiv",
        },
      },
      {
        title: t("model.haushaltsplanung.modelName", 2),
        props: {
          to: "/haushaltsplanung",
        },
      },
    ],
  },
  {
    title: t("common.word.management"),
    props: {
      prependIcon: mdiNote,
    },
    children: [
      {
        title: t("model.staedtebaufoerderung.modelName", 2),
      },
      {
        title: t("model.euinformation.modelName", 2),
      },
      {
        title: t("model.geplantemassnahme.modelName", 2),
      },
      {
        title: t("model.ablageindex.modelName", 2),
      },
    ],
  },
  {
    title: t("common.action.search"),
    props: {
      prependIcon: mdiMagnify,
    },
    children: [
      {
        title: t("model.projekt.modelName", 2),
      },
      {
        title: t("model.antrag.modelName", 2),
      },
      {
        title: t("model.bewilligung.modelName", 2),
      },
      {
        title: t("model.abruf.modelName", 2),
      },
      {
        title: t("domain.verwendungsNachweis", 2),
      },
      {
        title: t("domain.kinderbetreuungsEinrichtung", 2),
      },
      {
        title: t("model.haushaltsplanung.modelName", 2),
      },
    ],
  },
  {
    title: t("common.word.statistic", 2),
    props: {
      prependIcon: mdiChartBar,
    },
    children: [
      {
        title: t("model.projekt.modelName", 2),
      },
      {
        title: t("domain.statistic.fagJahresStatistik"),
      },
      {
        title: t("domain.statistic.fbJahresStatistik"),
      },
      {
        title: t("domain.statistic.generateJahresStatistik"),
      },
    ],
  },
  {
    title: t("common.word.report", 2),
    props: {
      prependIcon: mdiFileChart,
    },
    children: [
      {
        title: t("domain.report.projektUebersicht"),
        props: {
          to: "/report/projektuebersicht",
        },
      },
      {
        title: t("domain.report.projektUebersichtManagement"),
        props: {
          to: "/report/projektuebersichtms",
        },
      },
      {
        title: t("domain.report.annahmeAnordnungSAP"),
        props: {
          to: "/report/annahmeanordnungsap",
        },
      },
      {
        title: t("domain.report.auswertungProjekt.modelName"),
        props: {
          to: "/report/auswertungprojekte",
        },
      },
      {
        title: t("domain.report.checklisten"),
      },
      {
        title: t("model.antrag.modelName", 2),
        props: {
          to: "/report/auswertungantraege",
        },
      },
      {
        title: t("model.bewilligung.modelName", 2),
        props: {
          to: "/report/auswertungbewilligungen",
        },
      },
      {
        title: t("model.abruf.modelName", 2),
        props: {
          to: "/report/auswertungabrufe",
        },
      },
      {
        title: t("domain.verwendungsNachweis", 2),
        props: {
          to: "/report/auswertungverwendungsnachweis",
        },
      },
      {
        title: t("model.termin.modelName", 2),
        props: {
          to: "/report/auswertungtermine",
        },
      },
      {
        title: t("model.istausgaben.modelName"),
        props: {
          to: "/report/auswertungistausgaben",
        },
      },
      {
        title: t("model.archiv.modelName"),
        props: {
          to: "/report/auswertungarchiv",
        },
      },
      {
        title: t("domain.report.unbedenklichkeitsAntrag", 2),
        props: {
          to: "/report/unbedenklichkeitsantraege",
        },
      },
      {
        title: t("domain.report.ausstBewilligungProjekt"),
        props: {
          to: "/report/ausstehendebewilligungen",
        },
      },
      {
        title: t("domain.report.ausstBewilligungFoerderbereich"),
        props: {
          to: "/report/ausstehendebewilligungenfb",
        },
      },
      {
        title: t("domain.report.ausstGenehmigungVorzBeginn"),
        props: {
          to: "/report/vorzeitigerbaubeginn",
        },
      },
      {
        title: t("domain.report.bewilligungAuszahlungProjekt.modelName"),
        props: {
          to: "/report/bewilligungauszahlungprojekt",
        },
      },
      {
        title: t("domain.report.bewilligungAuzahlungVergleich"),
        props: {
          to: "/report/bewilligungauszahlungvergleich",
        },
      },
      {
        title: t("domain.report.fortsetzungsAntrag.modelName", 2),
        props: {
          to: "/report/fortsetzungsantrag",
        },
      },
      {
        title: t("domain.kinderbetreuungsEinrichtung", 2),
      },
      {
        title: t("model.haushaltsplanung.modelName", 2),
        props: {
          to: "/report/haushaltsplanung",
        },
      },
      {
        title: t("model.staedtebaufoerderung.modelName", 2),
        props: {
          to: "/report/staedtebaufoerderungen",
        },
      },
      {
        title: t("model.euinformation.modelName", 2),
        props: {
          to: "/report/euinformationen",
        },
      },
      {
        title: t("model.geplantemassnahme.modelName", 2),
      },
      {
        title: t("model.ablageindex.modelName", 2),
        props: {
          to: "/report/stichworte",
        },
      },
      {
        title: t("model.benutzerhinweis.modelName", 2),
      },
    ],
  },
  {
    title: t("common.word.masterdata"),
    props: {
      prependIcon: mdiDatabase,
    },
    children: [
      {
        title: t("model.bauleitung.modelName", 2),
        props: {
          to: "/bauleitungen",
        },
      },
      {
        title: t("model.bauprogramm.modelName", 2),
        props: {
          to: "/bauprogramme",
        },
      },
      {
        title: t("model.foerderbereich.modelName", 2),
        props: {
          to: "/foerderbereiche",
        },
      },
      {
        title: t("model.krankenhaus.modelName", 2),
        props: {
          to: "/krankenhaeuser",
        },
      },
      {
        title: t("model.kurzbezeichnung.modelName", 2),
        props: {
          to: "/kurzbezeichnungen",
        },
      },
      {
        title: t("model.publikation.modelName", 2),
        props: {
          to: "/publikationen",
        },
      },
      {
        title: t("model.referat.modelName", 2),
        props: {
          to: "/referate",
        },
      },
      {
        title: t("model.siedlungsgebiet.modelName", 2),
        props: {
          to: "/siedlungsgebiete",
        },
      },
      {
        title: t("model.stadtbezirk.modelName", 2),
        props: {
          to: "/stadtbezirke",
        },
      },
      {
        title: t("model.stadtbezirksliste.modelName", 2),
        props: {
          to: "/stadtbezirkslisten",
        },
      },
      {
        title: t("model.stichwortbereich.modelName", 2),
        props: {
          to: "/stichwortbereiche",
        },
      },
      {
        title: t("model.traeger.modelName"),
        props: {
          to: "/traeger",
        },
      },
      {
        title: t("model.hauptabschnitt.modelName", 2),
        props: {
          to: "/hauptabschnitte",
        },
      },
      {
        title: t("model.unterabschnitt.modelName", 2),
        props: {
          to: "/unterabschnitte",
        },
      },
    ],
  },
];

const selectedTo = ref<string | null>(null);

const searchableNavigationItems = computed(() =>
  navigationItems.flatMap((parent) => {
    const children = (parent.children ?? [])
      .filter(
        (child) =>
          child.props?.to && child.props.to !== router.currentRoute.value.path
      )
      .map((child) => ({
        title: child.title,
        value: child.props?.to,
      }));

    if (!children.length) {
      return [];
    }

    return [
      {
        type: "subheader" as const,
        title: parent.title,
      },
      ...children,
    ];
  })
);

const autocompleteMenuOpen = ref(false);

const router = useRouter();
function navigateToNavigationItem(route: string | null) {
  selectedTo.value = null;
  if (route) {
    router.push(route);
  }
}
</script>
