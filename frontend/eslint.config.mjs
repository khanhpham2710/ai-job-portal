import nextTs from "eslint-config-next/typescript";
import prettierPlugin from "eslint-plugin-prettier";
import perfectionist from "eslint-plugin-perfectionist";
import unusedImports from "eslint-plugin-unused-imports";
import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";

const eslintConfig = defineConfig([
  ...nextVitals,
  ...nextTs,

  {
    plugins: {
      perfectionist,
      "unused-imports": unusedImports,
      prettier: prettierPlugin,
    },

    rules: {
      // ==========================================
      // General
      // ==========================================
      "no-alert": "off",
      camelcase: "off",
      "no-console": "error",
      "no-unused-vars": "off",
      "no-nested-ternary": "off",
      "no-param-reassign": "off",
      "no-underscore-dangle": "off",
      "no-restricted-exports": "off",
      "no-promise-executor-return": "off",
      "import/prefer-default-export": "off",
      "prefer-destructuring": ["warn", { object: true, array: false }],

      // ==========================================
      // TypeScript
      // ==========================================
      "@typescript-eslint/naming-convention": "off",
      "@typescript-eslint/no-use-before-define": "off",
      "@typescript-eslint/consistent-type-exports": "off",
      "@typescript-eslint/consistent-type-imports": "error",
      "@typescript-eslint/no-shadow": "off",
      "@typescript-eslint/explicit-function-return-type": "off",

      // Unused variables
      "@typescript-eslint/no-unused-vars": [
        "error",
        {
          args: "after-used",
          argsIgnorePattern: "^_",
          varsIgnorePattern: "^_",
          caughtErrors: "none",
        },
      ],

      "@typescript-eslint/no-explicit-any": [
        "error",
        { fixToUnknown: false, ignoreRestArgs: false },
      ],

      // ==========================================
      // React
      // ==========================================
      "react/no-children-prop": "off",
      "react/react-in-jsx-scope": "off",
      "react/no-array-index-key": "off",
      "react/require-default-props": "off",
      "react/jsx-props-no-spreading": "off",
      "react/function-component-definition": "off",
      "react/jsx-no-duplicate-props": ["warn", { ignoreCase: false }],
      "react/jsx-no-useless-fragment": "off",
      "react/no-unstable-nested-components": ["warn", { allowAsProps: true }],
      "react/prop-types": "off",
      "react/no-unused-prop-types": "off",

      // ==========================================
      // Accessibility
      // ==========================================
      "jsx-a11y/anchor-is-valid": "off",
      "jsx-a11y/control-has-associated-label": "off",

      // ==========================================
      // Unused imports
      // ==========================================
      "unused-imports/no-unused-imports": "error",

      // ==========================================
      // Perfectionist
      // ==========================================
      "perfectionist/sort-exports": ["warn", { order: "asc", type: "line-length" }],
      "perfectionist/sort-named-imports": ["warn", { order: "asc", type: "line-length" }],
      "perfectionist/sort-named-exports": ["warn", { order: "asc", type: "line-length" }],
      "perfectionist/sort-imports": [
        "warn",
        {
          order: "asc",
          type: "line-length",
          newlinesBetween: 1,
          groups: [
            "side-effect",
            "style",
            "type",
            ["builtin", "external"],
            "internal",
            "@components",
            "@public",
            ["parent", "sibling", "index"],
            "unknown",
          ],
          customGroups: [
            {
              groupName: "@components",
              anyOf: [{ elementNamePattern: "^@/components/" }],
            },
            {
              groupName: "@public",
              anyOf: [{ elementNamePattern: "^public/" }],
            },
          ],
          internalPattern: ["^@/.*", "^src/.*"],
        },
      ],

      // ==========================================
      // Prettier
      // ==========================================
      "prettier/prettier": "error",

      // ==========================================
      // Other
      // ==========================================
      "consistent-return": "off",
    },
  },

  // ==========================================
  // Chặn any ngầm (cần type information)
  // ==========================================
  {
    files: ["**/*.{ts,tsx,mts,cts}"],
    languageOptions: {
      parserOptions: {
        projectService: true,
        tsconfigRootDir: import.meta.dirname,
      },
    },
    rules: {
      "@typescript-eslint/no-unsafe-assignment": "error",
      "@typescript-eslint/no-unsafe-argument": "error",
      "@typescript-eslint/no-unsafe-call": "error",
      "@typescript-eslint/no-unsafe-member-access": "error",
      "@typescript-eslint/no-unsafe-return": "error",
      "@typescript-eslint/no-unsafe-type-assertion": "error",
      "@typescript-eslint/use-unknown-in-catch-callback-variable": "error",
    },
  },

  // ==========================================
  // Ignore files
  // ==========================================
  globalIgnores([
    ".next/**",
    "out/**",
    "build/**",
    "next-env.d.ts",
    "node_modules/**",
    "components/ui/**",
  ]),
]);

export default eslintConfig;
