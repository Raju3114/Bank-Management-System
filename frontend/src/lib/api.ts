/**
 * API client helper for NovaBank.
 *
 * Development: requests use relative paths (`/api/...`) and are proxied to the Java
 * backend by the Vite dev server (see vite.config.ts).
 *
 * Production:
 *  - Same-origin (default): the Java server serves both the built frontend and the
 *    REST API, so relative `/api/...` paths work with no configuration.
 *  - Split deployment: set `VITE_API_BASE_URL` at build time (e.g. `https://api.example.com`)
 *    and every request is prefixed with that base URL.
 */
const API_BASE = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '');

/**
 * fetch() wrapper that prefixes the configured API base URL.
 */
export async function apiFetch(path: string, init?: RequestInit): Promise<Response> {
  return fetch(`${API_BASE}${path}`, init);
}
