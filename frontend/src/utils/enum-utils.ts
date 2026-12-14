import "@/apis/generated/foerdermittel-backend";

import {
  Antragstyp,
  Bzuwart,
  Krhzweck,
  Krisofp,
} from "@/apis/generated/foerdermittel-backend/models";

const antragstypBezeichnungen = new Map<Antragstyp, string>([
  [Antragstyp.A, "Änderungsantrag"],
  [Antragstyp.E, "Erstantrag"],
  [Antragstyp.F, "Fortsetzungsantrag"],
  [Antragstyp.U, "Unbedenklichkeitsantrag"],
  [Antragstyp.V, "Schlussantrag (VN)"],
]);

export function getAntragstypTitle(item: Antragstyp): string {
  return item ? `${item} (${antragstypBezeichnungen.get(item) ?? item})` : "";
}

export function getAntragstypValue(item: Antragstyp): string {
  return item;
}

const bzuwartBezeichnungen = new Map<Bzuwart, string>([
  [Bzuwart.G, "Gesamtzuwendung"],
  [Bzuwart.R, "Restzuwendung"],
  [Bzuwart.T, "Teilzuwendung"],
  [Bzuwart.V, "Mittelverfall"],
]);

export function getBzuwartTitle(item: Bzuwart): string {
  return item ? `${item} (${bzuwartBezeichnungen.get(item) ?? item})` : "";
}

export function getBzuwartValue(item: Bzuwart): string {
  return item;
}

const krisofpBezeichnungen = new Map<Krisofp, string>([
  [Krisofp.F, "FAGplus15"],
  [Krisofp.K, "KJP II"],
  [Krisofp.S, "Startchancen-Programm (SCP)"],
  [Krisofp.V, "Schulkindbetreuung - Bund (GaFöG)"],
  [Krisofp.W, "5. SIP - Schulkindbetreuung Land (Hortförd. GS)"],
  [Krisofp.X, "1.+2. SIP - KriSoFö 2008-2014"],
  [Krisofp.Y, "3. SIP - Kinderbetreuung 2015-2019"],
  [Krisofp.Z, "4. SIP - Kinderbetreuung 2017-2020/2021"],
]);

export function getKrisofpTitle(item: Krisofp): string {
  return item ? `${item} (${krisofpBezeichnungen.get(item) ?? item})` : "";
}

export function getKrisofpValue(item: Krisofp): string {
  return item;
}

const krhzweckBezeichnungen = new Map<Krhzweck, string>([
  [Krhzweck.J, "Jahreskrankenhausprogramm"],
  [Krhzweck.S, "Jahreskrankenhausprogramm"],
  [Krhzweck.R, "Jahreskrankenhausprogramm"],
]);

export function getKrhzweckTitle(item: Krhzweck): string {
  return `${item} (${krhzweckBezeichnungen.get(item) ?? item})`;
}

export function getKrhzweckValue(item: Krhzweck): string {
  return item;
}
