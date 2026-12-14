import "@/apis/generated/foerdermittel-backend";

import {
  Antragstyp,
  Bzuwart,
  Krhzweck,
  Krisofp,
} from "@/apis/generated/foerdermittel-backend/models";
import i18n from "@/plugins/i18n";

type EnumObject = Record<string, string>;

export interface EnumListItem<T extends EnumObject> {
  title: string;
  value: T[keyof T];
}

export function enumToList<T extends EnumObject>(
  enumName: string,
  enumObject: T
): EnumListItem<T>[] {
  return (Object.values(enumObject) as T[keyof T][]).map((value) => ({
    title: i18n.global.t(`domain.enum.${enumName}.${value}`),
    value,
  }));
}

export const antragstypList = enumToList("antragstyp", Antragstyp);

export const bzuwartList = enumToList("bzuwart", Bzuwart);

export const krhzweckList = enumToList("krhzweck", Krhzweck);

export const krisofpList = enumToList("krisofp", Krisofp);
