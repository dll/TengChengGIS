import { defineConfig, devices } from '@playwright/test';

// 支持通过 BASE_URL 指定被测地址（如 Tomcat 部署：http://localhost:8080/tingchenggis）
const BASE_URL = (process.env.BASE_URL || 'http://localhost:8092').replace(/\/+$/, '') + '/';

export default defineConfig({
  testDir: './e2e',
  timeout: 60000,
  retries: 1,
  use: {
    baseURL: BASE_URL,
    headless: true,
    screenshot: 'only-on-failure',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
  ],
});
