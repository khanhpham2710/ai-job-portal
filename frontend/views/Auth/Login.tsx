"use client";

import type { TLoginSchema } from "./authSchemas";

import { useForm } from "react-hook-form";
import { Mail, Lock, ArrowRight } from "lucide-react";
import { zodResolver } from "@hookform/resolvers/zod";

import { useLogin } from "@/api/mutation/auth";

import { Form } from "@/components/rhf/form";
import { Label } from "@/components/ui/label";
import { Field } from "@/components/rhf/field";
import { Button } from "@/components/ui/button";

import AuthLayout from "./AuthLayout";
import { loginSchema } from "./authSchemas";

const Login = () => {
  const methods = useForm<TLoginSchema>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: "",
      password: "",
    },
  });

  const {
    formState: { errors, isSubmitting },
  } = methods;

  const { mutateAsync } = useLogin();

  const onSubmit = async (data: TLoginSchema) => {
    const res = await mutateAsync(data);

    if (res.status === "success") {
      // eslint-disable-next-line no-console
      console.log(res.data.result.user);
    } else {
      // eslint-disable-next-line no-console
      console.log(res.data.message);
    }
  };

  return (
    <AuthLayout
      title="Welcome back"
      description="Sign in to continue your job search journey"
      footerText="Don't have an account? "
      footerLinkText="Create account"
      footerLink="/register"
    >
      <Form methods={methods} onSubmit={onSubmit} className="space-y-5">
        <div className="space-y-2">
          <Label htmlFor="email">Email Address</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <Mail className="h-4 w-4" />
            </div>

            <Field.TextField
              id="email"
              name="email"
              type="email"
              placeholder="Email"
              displayError={false}
            />
          </div>

          {errors.email && <p className="text-sm text-red-500">{errors.email.message}</p>}
        </div>
        <div className="space-y-2">
          <Label htmlFor="password">Password</Label>

          <div className="relative group">
            <div className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 group-focus-within:text-primary transition-colors">
              <Lock className="h-4 w-4" />
            </div>

            <Field.TextField
              id="password"
              name="password"
              type="password"
              placeholder="Provide your password"
              displayError={false}
            />
          </div>

          {errors.password && <p className="text-sm text-red-500">{errors.password.message}</p>}
        </div>

        <Button type="submit" disabled={isSubmitting} className="w-full shadow-md hover:shadow-lg">
          {isSubmitting ? "Signing in..." : "Sign In"}
          <ArrowRight className="ml-2 h-4 w-4 transition-transform group-hover:translate-x-0.5" />
        </Button>
      </Form>
    </AuthLayout>
  );
};

export default Login;
