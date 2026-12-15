import "@/apis/generated/foerdermittel-backend";

import {
  Antragstyp,
  Bzuwart,
  Krhzweck,
  Krisofp,
  ReportFormat,
  Krw
} from "@/apis/generated/foerdermittel-backend/models";
import i18n from "@/plugins/i18n";

type EnumObject = Record<string, string>;

export interface EnumListItem<T extends EnumObject> {
  title: string;
  value: T[keyof T];
}

export function enumToList<T extends EnumObject>(
  enumName: string,
  enumObject: T,
  includeEnumValue = false
): EnumListItem<T>[] {
  return (Object.values(enumObject) as T[keyof T][]).map((value) => {
    const title = i18n.global.t(`domain.enum.${enumName}.${value}`);

    return {
      title: includeEnumValue ? `${value}: ${title}` : title,
      value,
    };
  });
}

export const antragstypList = enumToList("antragstyp", Antragstyp, true);

export const bzuwartList = enumToList("bzuwart", Bzuwart, true);

export const krhzweckList = enumToList("krhzweck", Krhzweck);

export const krisofpList = enumToList("krisofp", Krisofp, true);

export const krwList = enumToList("krw", Krw, true);

export const reportFormatList = enumToList("reportFormat", ReportFormat);

export function getEnumOptions<T extends EnumObject>(
  list: readonly EnumListItem<T>[],
  supportedValues: readonly T[keyof T][],
  titles: Partial<Record<T[keyof T], string>> = {}
): EnumListItem<T>[] {
  return list
    .filter(({ value }) => supportedValues.includes(value))
    .map((item) => ({
      ...item,
      title: titles[item.value] ?? item.title,
    }));
}
