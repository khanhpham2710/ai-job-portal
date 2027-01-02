"use client";

import type { TRegisterSchema } from "./authSchemas";

import React from "react";
import { Mail } from "lucide-react";
import { Lock } from "lucide-react";
import { User } from "lucide-react";
import { ArrowRight } from "lucide-react";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import { Form } from "@/components/rhf/form";
import { Field } from "@/components/rhf/field";

import AuthLayout from "./AuthLayout";
import RoleButton from "./RoleButton";
import { registerSchema } from "./authSchemas";
import { Label } from "../../components/ui/label";
import { Button } from "../../components/ui/button";

const Register = () => {
  const methods = useForm<TRegisterSchema>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      fullName: "",
      email: "",
      password: "",
      confirmPassword: "",
      role: "ROLE_JOB_SEEKER",
    },
  });

  const selectedRole = useWatch({ control: methods.control, name: "role" });

  const {
    setValue,
    formState: { errors, isSubmitting },
  } = methods;

  const handleSetRole = (role: string) => {
    setValue("role", role as "ROLE_JOB_SEEKER" | "ROLE_EMPLOYER");
  };

  const onSubmit = async (data: TRegisterSchema) => {
    // eslint-disable-next-line no-console
    console.log("register form data", data);
  };

  return (
    <AuthLayout
      title={"Create your account"}
      description={"Start your AI-powered job search journey"}
      footerText={"Already have an account? "}
      footerLinkText={"Login"}
      footerLink={"/login"}
    >
      <Form methods={methods} onSubmit={onSubmit} className="space-y-5">
        <div className="space-y-2">
          <Label>Full Name</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <User className="h-4 w-4" />
            </div>
            <Field.TextField
              id="fullName"
              type={"fullName"}
              placeholder="provide your fullname"
              name="fullName"
              displayError={false}
            />
          </div>
          {errors.fullName && <p className="text-sm text-red-500">{errors.fullName.message}</p>}
        </div>

        <div className="space-y-2">
          <Label>Email Address</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <Mail className="h-4 w-4" />
            </div>
            <Field.TextField
              id="email"
              type={"email"}
              placeholder="email"
              name="email"
              displayError={false}
            />
          </div>
          {errors.email && <p className="text-sm text-red-500">{errors.email.message}</p>}
        </div>

        <div className="space-y-2">
          <Label>Password</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <Lock className="h-4 w-4" />
            </div>
            <Field.TextField
              id="password"
              type={"password"}
              placeholder="provide your password"
              name="password"
              displayError={false}
            />
          </div>

          {errors.password && <p className="text-sm text-red-500">{errors.password.message}</p>}
        </div>

        <div className="space-y-2">
          <Label>Confirm Password</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <Lock className="h-4 w-4" />
            </div>
            <Field.TextField
              id="confirmPassword"
              type={"confirmPassword"}
              name="confirmPassword"
              placeholder="confirm your password"
              displayError={false}
            />
          </div>

          {errors.confirmPassword && (
            <p className="text-sm text-red-500">{errors.confirmPassword.message}</p>
          )}
        </div>

        <div className="space-y-3">
          <Label>Im am a</Label>
          <div className="grid grid-cols-2 gap-3">
            <RoleButton
              selectedRole={selectedRole}
              name={"Job Seeker"}
              description={"Find your dream job"}
              role={"ROLE_JOB_SEEKER"}
              setValue={handleSetRole}
            />
            <RoleButton
              selectedRole={selectedRole}
              name={"employer"}
              description={"Hire top talent"}
              role={"ROLE_EMPLOYER"}
              setValue={handleSetRole}
            />
          </div>
        </div>

        <Button disabled={isSubmitting} type="submit" className="w-full  shadow-md hover:shadow-lg">
          Register
          <ArrowRight className="ml-2 h-4 w-4 group-hover:translate-x-0.5 transition-transform" />
        </Button>
      </Form>
    </AuthLayout>
  );
};

export default Register;
