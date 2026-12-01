import type { ReportAuswertungBewilligungenFormContextZuwendungenEnum } from "@/apis/generated/foerdermittel-backend/models";

const bewilligungenBezeichnungen = new Map<
  ReportAuswertungBewilligungenFormContextZuwendungenEnum,
  string
>([
  ["G", "Gesamtzuwendung"],
  ["R", "Restzuwendung"],
  ["T", "Teilzuwendung"],
  ["V", "Mittelverfall"],
]);

export function getBzuwartTitle(
  item: ReportAuswertungBewilligungenFormContextZuwendungenEnum
): string {
  return item
    ? `${item} (${bewilligungenBezeichnungen.get(item) ?? item})`
    : "";
}
