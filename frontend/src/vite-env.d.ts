/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Base URL of the Shrnk backend. Defaults to http://localhost:8080. */
  readonly VITE_API_URL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}

// Self-hosted font packages ship CSS with no type declarations.
declare module '@fontsource-variable/*';
declare module '@fontsource/*';
