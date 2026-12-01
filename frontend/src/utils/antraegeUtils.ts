import type { ReportAuswertungAntraegeFormContextAntraegeEnum } from "@/apis/generated/foerdermittel-backend/models";

const antraegeBezeichnungen = new Map<
  ReportAuswertungAntraegeFormContextAntraegeEnum,
  string
>([
  ["A", "Änderungsantrag"],
  ["E", "Erstantrag"],
  ["F", "Fortsetzungsantrag"],
  ["U", "Unbedenklichkeitsantrag"],
  ["V", "Schlussantrag (VN)"],
]);

export function getAntraegeTitle(
  item: ReportAuswertungAntraegeFormContextAntraegeEnum
): string {
  return item ? `${item} (${antraegeBezeichnungen.get(item) ?? item})` : "";
}
