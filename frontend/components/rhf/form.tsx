"use client";

import type React from "react";
import type { FieldValues, UseFormReturn } from "react-hook-form";

import { FormProvider } from "react-hook-form";

type RHFFormProps<T extends FieldValues> = {
  methods: UseFormReturn<T>;
  onSubmit: (values: T) => void | Promise<void>;
  children: React.ReactNode;
  className?: string;
  id?: string;
};

export function Form<T extends FieldValues>({
  methods,
  onSubmit,
  children,
  className,
  id,
}: RHFFormProps<T>) {
  return (
    <FormProvider {...methods}>
      <form id={id} onSubmit={methods.handleSubmit(onSubmit)} className={className} noValidate>
        {children}
      </form>
    </FormProvider>
  );
}
