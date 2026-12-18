import { defineConfig } from '@playwright/test';

/**
 * E2E against the dev servers. The Angular dev server is started (or reused)
 * here; the Spring Boot backend and PostgreSQL must already be running:
 *   docker compose up -d postgres && mvn spring-boot:run
 */
export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 30_000,
  reporter: [['list']],
  use: {
    baseURL: 'http://localhost:4200',
    locale: 'en-US',
    trace: 'retain-on-failure'
  },
  webServer: {
    command: 'npm start',
    url: 'http://localhost:4200',
    reuseExistingServer: true,
    timeout: 120_000
  }
});
