import { isNil } from "lodash";
import isEqual from "lodash/isEqual";
import { useRef, useState, useEffect } from "react";

import { DEFAULT_PAGINATION } from "@/constants/pagination";

type TFilterWrapper<T> = {
  orderBy?: string;
  sort?: string;
} & T;

const useFilter = <T extends object>({ defaultValue }: { defaultValue: TFilterWrapper<T> }) => {
  const [filters, setFilter] = useState<TFilterWrapper<T>>(() => {
    const extra: Partial<T> = {};
    return { ...defaultValue, ...extra };
  });

  const [pagination, setPagination] = useState(DEFAULT_PAGINATION);

  const prevDefaultValue = useRef(defaultValue);

  useEffect(() => {
    // Only update if the actual values have changed, not just the reference

    if (!isEqual(prevDefaultValue.current, defaultValue)) {
      const extra: Partial<T> = {};

      setFilter({ ...defaultValue, ...extra });
      prevDefaultValue.current = defaultValue;
    }
  }, [defaultValue]);

  //   useEffect(() => {
  //     const { sort = "", orderBy = "" } = Object.fromEntries(searchParams.entries());
  //     setFilter((prev) => ({ ...prev, sort, orderBy }));
  //   }, [searchParams]);

  const handleChangePagination = ({ page, pageSize }: { page?: number; pageSize?: number }) => {
    const nextPagination = {
      ...pagination,
      ...(isNil(page) ? {} : { page }),
      ...(isNil(pageSize) ? {} : { pageSize }),
    };

    setPagination(nextPagination);
  };

  const handleChangeFilter = (data: T) => {
    const newFilters = { ...filters, ...data };
    setPagination((prev) => ({
      ...prev,
      page: 1,
    }));

    setFilter(newFilters);
  };

  const resetFilter = () => {
    setFilter(defaultValue);
    setPagination(DEFAULT_PAGINATION);
  };

  const handleChangeTab = () => {
    setPagination(DEFAULT_PAGINATION);
    setFilter(defaultValue);
  };

  return {
    // tab: tab as K,
    filters,
    pagination,
    handleChangePagination,
    handleChangeFilter,
    handleChangeTab,
    resetFilter,
  };
};
export default useFilter;
