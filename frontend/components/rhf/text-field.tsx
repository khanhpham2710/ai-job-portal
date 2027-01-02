"use client";

import { cn } from "cn";
import { Controller, useFormContext } from "react-hook-form";

import { Input } from "../ui/input";

export type RHFTextFieldProps = React.ComponentProps<"input"> & {
  name: string;
  displayError?: boolean;
};

export function RHFTextField({
  name,
  defaultValue,
  displayError = true,
  className,
  ...props
}: RHFTextFieldProps) {
  const { control } = useFormContext();

  return (
    <Controller
      name={name}
      control={control}
      defaultValue={defaultValue}
      render={({ field, fieldState: { error } }) => {
        const value = String(field.value ?? "");
        const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
          field.onChange(e.target.value);
        };

        return (
          <>
            <Input
              {...props}
              {...field}
              value={value}
              onChange={handleChange}
              aria-invalid={!!error}
              className={
                className ??
                cn(
                  "pl-10 h-11 transition-all",
                  error
                    ? "border-red-300 focus-visible:ring-red-500"
                    : "focus-visible:ring-primary focus-visible:border-primary"
                )
              }
            />
            {displayError && error && <p className="text-sm text-red-500">{error.message}</p>}
          </>
        );
      }}
    />
  );
}
