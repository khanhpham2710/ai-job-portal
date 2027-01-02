/* eslint-disable @typescript-eslint/no-unsafe-argument */
/* eslint-disable @typescript-eslint/no-unsafe-assignment */
/* eslint-disable @typescript-eslint/no-explicit-any */

import { DEFAULT_PAGINATION } from "@/constants/pagination";
import { EFilterOperator } from "@/types/enum/query-builder.enum";

export type TFilterField<T extends string> = T;
export type TFilterCondition<T extends TFilterField<string> = string> = {
  field: T;
  operator: EFilterOperator | EFilterOperator[];
  type?: "searchAll";
  customFilterKey?: string;
  searchAllFields?: T[];
};

type TQueryBuilderConfig<T extends string = string> = {
  params: Record<string, any>;
  filterConditions: TFilterCondition<T>[];
  baseUrl: string;
};

type FilterValue = string | number | (string | number)[];
type QueryParams = Record<string, FilterValue>;

/**
 * Example Used.
 * @param config - Cấu hình query builder
 * @returns URL string đã build
 * @example
 * const query = QueryBuilder.buildQuery({
 *   params: { age: 25, gender: 'male', page: 1 },
 *   filterConditions: [{ field: 'gender', operator: EFilterOperator.EQUAL }],
 *   baseUrl: '/api/users'
 * });
 */
class QueryBuilder {
  // Static constants - accessible in static methods
  private static readonly PAGINATION_KEYS = {
    PAGE: "page",
    PAGE_SIZE: "pageSize",
  };

  private static readonly BLACK_LIST_QUERY_KEYS = new Set(["t", "filters"]);

  private static readonly MAPPING_QUERY_KEYS = {
    OFFSET: "offset",
    LIMIT: "limit",
    FILTER: "filter",
  };

  private static formatFilterValue(value: string | number): string {
    return `'${encodeURIComponent(value)}'`;
  }

  private static isValidValue(value: any): boolean {
    return value !== null && value !== undefined && value !== "";
  }

  // Filter building methods
  private static buildSingleFilter(condition: TFilterCondition, value: FilterValue): string {
    if (Array.isArray(value)) {
      return this.buildArrayFilter(condition, value);
    }

    return `${condition.field?.toLowerCase()}${condition.operator}${this.formatFilterValue(value)}`;
  }

  private static buildSearchAllFilter(
    filterConditions: TFilterCondition[],
    filterParams: Record<string, any>
  ): string {
    const searchAllField = filterConditions.find((x) => x.type === "searchAll");
    if (searchAllField) {
      const { searchAllFields, field } = searchAllField;

      const value = filterParams[field];
      if (this.isValidValue(value)) {
        if (Array.isArray(searchAllFields) && searchAllFields.length > 0) {
          const filtersSearchAll = searchAllFields
            .filter((item) => item !== field)
            .map(
              (item) =>
                `${item?.toLowerCase()}${EFilterOperator.LIKE}${this.formatFilterValue(value)}`
            )
            .filter(Boolean);
          return filtersSearchAll.length > 0
            ? `${this.MAPPING_QUERY_KEYS.FILTER}=${filtersSearchAll.join(" OR ")}`
            : "";
        }
        const filtersSearchAll = filterConditions
          .filter((item) => item.field !== field)
          .map(
            (item) =>
              `${item.field?.toLowerCase()}${EFilterOperator.LIKE}${this.formatFilterValue(value)}`
          )
          .filter(Boolean);
        return filtersSearchAll.length > 0
          ? `${this.MAPPING_QUERY_KEYS.FILTER}=${filtersSearchAll.join(" OR ")}`
          : "";
      }
    }
    return "";
  }

  private static buildArrayFilter(
    condition: TFilterCondition,
    values: (string | number)[]
  ): string {
    if (condition.operator === EFilterOperator.IN) {
      // const formattedValues = values.map((v) => this.formatFilterValue(v)).join(',');
      const formattedValues = values
        .flatMap((v) => String(v).split(";"))
        .map((v) => this.formatFilterValue(v))
        .join(",");
      return values.length > 0
        ? `${condition.field?.toLowerCase()}${EFilterOperator.IN}${formattedValues}`
        : "";
    }

    // Default to AND for array values
    return values
      .map((value, searchFieldIndex) => {
        const operator = Array.isArray(condition.operator)
          ? condition.operator[searchFieldIndex]
          : condition.operator;

        return `${condition.field?.toLowerCase()}${operator}${this.formatFilterValue(value)}`;
      })
      .join(" AND ");
  }

  private static buildFilterString(
    filterConditions: TFilterCondition[],
    filterParams: Record<string, any>
  ): string {
    const filters = filterConditions
      .filter((i) => i.type !== "searchAll")
      .map((condition) => {
        const value = condition?.customFilterKey
          ? filterParams[condition?.customFilterKey]
          : filterParams[condition.field];

        return this.isValidValue(value) ? this.buildSingleFilter(condition, value) : "";
      })
      .filter(Boolean);

    return filters.length > 0 ? `${this.MAPPING_QUERY_KEYS.FILTER}=${filters.join(" AND ")}` : "";
  }

  private static transformPaginationParam(
    key: string,
    value: string | number,
    queryParams: QueryParams
  ): string {
    if (key === this.PAGINATION_KEYS.PAGE) {
      const page = Number(value || DEFAULT_PAGINATION.page) - 1;
      const pageSize = Number(queryParams?.pageSize || DEFAULT_PAGINATION.pageSize);
      const offsetValue = page * pageSize;
      return `${this.MAPPING_QUERY_KEYS.OFFSET}=${encodeURIComponent(offsetValue)}`;
    }

    if (key === this.PAGINATION_KEYS.PAGE_SIZE) {
      const pageSize = Number(value || DEFAULT_PAGINATION.pageSize);
      return `${this.MAPPING_QUERY_KEYS.LIMIT}=${encodeURIComponent(pageSize)}`;
    }

    return "";
  }

  private static formatQueryParam(
    key: string,
    value: FilterValue,
    queryParams: QueryParams
  ): string {
    if (key === this.PAGINATION_KEYS.PAGE || key === this.PAGINATION_KEYS.PAGE_SIZE) {
      return this.transformPaginationParam(key, value as string | number, queryParams);
    }

    if (Array.isArray(value)) {
      return `${key}=[${value.join("|")}]`;
    }

    return `${key}=${encodeURIComponent(String(value))}`;
  }

  private static buildQueryString(queryParams: QueryParams): string {
    const queryParamStrings = Object.entries(queryParams)
      .filter(([, value]) => this.isValidValue(value))
      .map(([key, value]) => this.formatQueryParam(key, value as FilterValue, queryParams))
      .filter(Boolean);

    return queryParamStrings.join("&");
  }

  private static separateParameters(
    params: Record<string, any>,
    filterFields: Set<string>
  ): { filterParams: Record<string, any>; queryParams: Record<string, any> } {
    const filterParams: Record<string, any> = {};
    const queryParams: Record<string, any> = {};

    Object.entries(params).forEach(([key, value]) => {
      if (filterFields.has(key)) {
        filterParams[key] = value;
      } else {
        queryParams[key] = value;
      }
    });

    return { filterParams, queryParams };
  }

  public static buildQuery<T extends TFilterField<string>>(config: TQueryBuilderConfig<T>): string {
    const { filterConditions, baseUrl } = config;

    const filterFields = new Set(
      filterConditions
        .flatMap((condition) => [condition.field, condition.customFilterKey])
        .filter(Boolean) as string[]
    );

    const { filterParams, queryParams } = this.separateParameters(config.params, filterFields);

    this.BLACK_LIST_QUERY_KEYS.forEach((key) => {
      if (key in queryParams) {
        delete queryParams[key];
      }
    });

    const queryString = this.buildQueryString(queryParams);
    const filterString = this.buildFilterString(filterConditions, filterParams);
    const filterSearchLike = this.buildSearchAllFilter(filterConditions, filterParams);

    const urlParts = [baseUrl];
    const queryParts = [queryString, filterString, filterSearchLike].filter(Boolean);

    if (queryParts.length > 0) {
      const separator = baseUrl.includes("?") ? "&" : "?";
      urlParts.push(separator, queryParts.join("&"));
    }

    return urlParts.join("");
  }

  //   public static buildSortParamsFromSortingState(sortingState?: MRT_SortingState): {
  //     sort: string;
  //     orderBy: string;
  //   } {
  //     return sortingState && Array.isArray(sortingState) && sortingState.length > 0
  //       ? {
  //           sort: sortingState[0].id?.toLowerCase() ?? "",
  //           orderBy: sortingState[0].desc ? "desc" : "asc",
  //         }
  //       : {
  //           sort: "",
  //           orderBy: "",
  //         };
  //   }
}

export default QueryBuilder;
