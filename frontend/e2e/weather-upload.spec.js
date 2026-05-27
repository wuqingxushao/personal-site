import { test, expect } from "@playwright/test";
import path from "node:path";
import { fileURLToPath } from "node:url";

const API = process.env.PLAYWRIGHT_API_URL ?? "http://localhost:8080";
const ADMIN_USER = process.env.E2E_ADMIN_USER ?? "admin";
const ADMIN_PASS = process.env.E2E_ADMIN_PASS ?? "admin123";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const fixtureImage = path.join(
  __dirname,
  "..",
  "design",
  "images",
  "weather-popover-ui-mockup.png"
);

async function apiHealthy(request) {
  try {
    const res = await request.get(`${API}/actuator/health`, { timeout: 5_000 });
    if (!res.ok()) return false;
    const body = await res.json();
    return body?.status === "UP";
  } catch {
    return false;
  }
}

test.describe("天气自定义背景上传", () => {
  test.beforeEach(async ({ request }, testInfo) => {
    const ok = await apiHealthy(request);
    testInfo.skip(!ok, "后端未启动或 health 非 UP");
  });

  test("管理员登录后可在天气面板上传全站背景", async ({ page }) => {
    await page.goto("/login");
    await page.getByPlaceholder("用户名").fill(ADMIN_USER);
    await page.getByPlaceholder("密码").fill(ADMIN_PASS);
    await page.getByRole("button", { name: /登录|登入/i }).click();
    await expect(page).toHaveURL(/\/admin/, { timeout: 15_000 });

    await page.goto("/");
    await page.getByRole("button", { name: "天气背景设置" }).click();
    await page.getByRole("button", { name: "自定义" }).click();

    const fileInput = page.locator(".weather-bg-file-input");
    await fileInput.setInputFiles(fixtureImage);

    await expect(page.getByText("上传中…")).toBeHidden({ timeout: 120_000 });
    await expect(page.locator(".weather-popover__error")).toHaveCount(0);
    await expect(page.getByRole("button", { name: "上传" })).toBeVisible();
  });
});
