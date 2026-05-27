import { test, expect } from "@playwright/test";

const API = process.env.PLAYWRIGHT_API_URL ?? "http://localhost:8080";
const ADMIN_USER = process.env.E2E_ADMIN_USER ?? "admin";
const ADMIN_PASS = process.env.E2E_ADMIN_PASS ?? "admin123";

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

test.describe("访客端页面", () => {
  const publicPaths = [
    { path: "/", titlePart: "首页" },
    { path: "/writing", titlePart: "日志" },
    { path: "/work", titlePart: "作品" },
    { path: "/lab", titlePart: "实验室" },
    { path: "/contact", titlePart: "联系" },
  ];

  for (const { path, titlePart } of publicPaths) {
    test(`${path} 可打开且标题含「${titlePart}」`, async ({ page }) => {
      await page.goto(path);
      await expect(page).toHaveTitle(new RegExp(titlePart));
      await expect(page.locator("header.site-header")).toBeVisible();
    });
  }

  test("主导航可切换各栏目", async ({ page }) => {
    await page.goto("/");
    const labels = ["日志", "作品", "实验室", "联系"];
    for (const label of labels) {
      await page.getByRole("navigation", { name: "主导航" }).getByRole("link", { name: label }).click();
      await expect(page.locator("header.site-header")).toBeVisible();
    }
  });

  test("未知路径显示 404", async ({ page }) => {
    await page.goto("/this-route-does-not-exist-e2e");
    await expect(page.getByRole("heading", { name: "404" })).toBeVisible();
    await expect(page.getByText("页面不存在")).toBeVisible();
  });
});

test.describe("认证与路由守卫", () => {
  test("未登录访问 /admin 会跳到登录页", async ({ page }) => {
    await page.goto("/admin");
    await expect(page).toHaveURL(/\/login/);
    await expect(page).toHaveURL(/redirect=\/admin/);
  });

  test("登录页空提交显示字段错误", async ({ page }) => {
    await page.goto("/login");
    await page.getByRole("button", { name: /登录|登入/i }).click();
    await expect(page.locator(".field-error").first()).toBeVisible();
  });

  test("注册页可打开", async ({ page }) => {
    await page.goto("/register");
    await expect(page).toHaveTitle(/注册/);
  });

  test("顶栏有登录入口", async ({ page }) => {
    await page.goto("/");
    const login = page.getByRole("link", { name: "登录" });
    await expect(login).toBeVisible();
    await login.click();
    await expect(page).toHaveURL(/\/login/);
  });
});

test.describe("全栈（需后端 + MySQL）", () => {
  test.beforeEach(async ({ request }, testInfo) => {
    const ok = await apiHealthy(request);
    testInfo.skip(!ok, "后端未启动或 health 非 UP，跳过全栈用例");
  });

  test("公开 API /api/v1/public/site 返回成功", async ({ request }) => {
    const res = await request.get(`${API}/api/v1/public/site`);
    expect(res.ok()).toBeTruthy();
    const json = await res.json();
    expect(json.success).toBe(true);
    expect(json.data).toBeTruthy();
  });

  test("管理员登录后可进入管理端各页", async ({ page, request }) => {
    const loginRes = await request.post(`${API}/api/v1/auth/login`, {
      data: { username: ADMIN_USER, password: ADMIN_PASS },
    });
    expect(loginRes.ok()).toBeTruthy();
    const loginJson = await loginRes.json();
    expect(loginJson.success).toBe(true);
    expect(loginJson.data?.accessToken).toBeTruthy();

    await page.goto("/login");
    await page.getByPlaceholder("用户名").fill(ADMIN_USER);
    await page.getByPlaceholder("密码").fill(ADMIN_PASS);
    await page.getByRole("button", { name: /登录|登入/i }).click();
    await expect(page).toHaveURL(/\/admin/, { timeout: 15_000 });

    const adminPaths = [
      "/admin",
      "/admin/posts",
      "/admin/projects",
      "/admin/about",
      "/admin/messages",
      "/admin/media",
    ];
    for (const path of adminPaths) {
      await page.goto(path);
      await expect(page.locator(".admin-app")).toBeVisible({ timeout: 10_000 });
    }
  });

  test("联系表单可提交", async ({ page, request }) => {
    await page.goto("/contact");
    await page.getByLabel("姓名").fill("E2E Tester");
    await page.getByLabel("邮箱").fill("e2e@example.com");
    await page.getByLabel("主题").fill("E2E 冒烟");
    await page.getByLabel("留言").fill(`自动化测试 ${Date.now()}`);
    const submit = page.getByRole("button", { name: /发送|提交/i });
    await submit.click();

    const res = await request.post(`${API}/api/v1/public/contact`, {
      data: {
        name: "E2E API",
        email: "e2e-api@example.com",
        message: `API smoke ${Date.now()}`,
      },
    });
    expect(res.ok()).toBeTruthy();
  });
});
