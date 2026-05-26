/**
 * Cyberpunk rain storm engine (from desktop index.html demo).
 * Returns start/stop/resize controls for a canvas + optional overlay elements.
 */

function buildRainColors() {
  const colors = [];
  for (let i = 0; i < 64; i++) {
    const tint = i / 64;
    let r;
    let g;
    let b;
    if (tint < 0.6) {
      r = 150 + ((i * 7) % 30);
      g = 170 + ((i * 11) % 40);
      b = 230 + ((i * 3) % 25);
    } else if (tint < 0.85) {
      r = 200 + ((i * 13) % 55);
      g = 200 + ((i * 17) % 55);
      b = 220 + ((i * 5) % 35);
    } else {
      r = 160 + ((i * 19) % 40);
      g = 140 + ((i * 23) % 30);
      b = 210 + ((i * 29) % 45);
    }
    colors.push({ r, g, b });
  }
  return colors;
}

function createLightningPath(x1, y1, x2, y2, displace) {
  const midX = (x1 + x2) / 2;
  const midY = (y1 + y2) / 2;
  const dx = x2 - x1;
  const dy = y2 - y1;
  const dist = Math.sqrt(dx * dx + dy * dy);
  if (dist < 6) return [{ x1, y1, x2, y2 }];
  const rd = (Math.random() - 0.5) * displace * dist;
  const nx = -dy / dist;
  const ny = dx / dist;
  const mx = midX + nx * rd;
  const my = midY + ny * rd;
  return [
    ...createLightningPath(x1, y1, mx, my, displace),
    ...createLightningPath(mx, my, x2, y2, displace),
  ];
}

class RainDrop {
  constructor(W, H, colors, initial) {
    this.W = W;
    this.H = H;
    this.colors = colors;
    this.reset(initial);
  }

  reset(initial) {
    this.x = Math.random() * (this.W + 200) - 100;
    this.y = initial
      ? Math.random() * this.H * 1.2 - this.H * 0.2
      : -10 - Math.random() * 150;
    this.baseSpeed = 10 + Math.random() * 16;
    this.speed = this.baseSpeed;
    this.len = 6 + Math.random() * 20;
    this.opacity = 0.08 + Math.random() * 0.35;
    this.thick = 0.8 + Math.random() * 1.2;
    this.color = this.colors[(Math.random() * 64) | 0];
    this.parallax = 0.5 + Math.random() * 1.5;
  }

  update(dt, speedMul, wind) {
    this.speed = this.baseSpeed * speedMul;
    this.y += this.speed * dt * 60;
    this.x += wind * this.parallax * dt * 60;
    if (this.y > this.H + this.len) this.reset(false);
  }

  setSize(W, H) {
    this.W = W;
    this.H = H;
  }
}

class NaturalLightning {
  constructor(W, H) {
    this.W = W;
    this.H = H;
    this.startX = W * 0.2 + Math.random() * W * 0.6;
    this.startY = 0;
    this.endX = this.startX + (Math.random() - 0.5) * W * 0.3;
    this.endY = H * (0.65 + Math.random() * 0.3);
    this.maxLife = 12 + ((Math.random() * 8) | 0);
    this.life = this.maxLife;
    this.opacity = 1;
    this.mainBranches = [];
    this.sideBranches = [];
    this.generate();
  }

  generate() {
    const main = createLightningPath(
      this.startX,
      this.startY,
      this.endX,
      this.endY,
      0.18
    );
    this.mainBranches.push({ paths: main, weight: 3.5 });
    main.forEach((p, i) => {
      if (i % 12 === 0 && Math.random() < 0.4) {
        const sl = (this.H - p.y1) * 0.4;
        const sx = p.x1 + (Math.random() - 0.5) * sl * 1.5;
        const sy = p.y1 + sl;
        const sp = createLightningPath(p.x1, p.y1, sx, sy, 0.22);
        this.sideBranches.push({ paths: sp, weight: 1.0 });
      }
    });
  }

  update() {
    this.life--;
    if (this.life <= 0) return false;
    const f = Math.sin(this.life * 1.8);
    this.opacity = f > -0.2 ? this.life / this.maxLife : 0.05;
    return true;
  }

  draw(ctx) {
    if (this.opacity < 0.1) return;
    const { W, H } = this;
    ctx.save();
    const sg = ctx.createRadialGradient(this.startX, 0, 10, this.startX, 0, H * 0.8);
    sg.addColorStop(0, `rgba(135,175,255,${this.opacity * 0.22})`);
    sg.addColorStop(0.4, `rgba(65,85,140,${this.opacity * 0.06})`);
    sg.addColorStop(1, "rgba(0,0,0,0)");
    ctx.fillStyle = sg;
    ctx.fillRect(0, 0, W, H);
    const all = [...this.sideBranches, ...this.mainBranches];
    all.forEach((g) => {
      ctx.save();
      ctx.lineWidth = g.weight * 4.5;
      ctx.strokeStyle = "rgba(100,160,255,0.15)";
      ctx.shadowBlur = 35;
      ctx.shadowColor = "rgba(120,180,255,1)";
      ctx.lineCap = "round";
      ctx.beginPath();
      g.paths.forEach((p) => {
        ctx.moveTo(p.x1, p.y1);
        ctx.lineTo(p.x2, p.y2);
      });
      ctx.stroke();
      ctx.restore();
      ctx.lineWidth = g.weight * this.opacity;
      ctx.strokeStyle =
        g === all[all.length - 1]
          ? `rgba(240,245,255,${this.opacity})`
          : `rgba(160,200,255,${this.opacity * 0.6})`;
      ctx.lineCap = "round";
      ctx.lineJoin = "round";
      ctx.beginPath();
      g.paths.forEach((p) => {
        ctx.moveTo(p.x1, p.y1);
        ctx.lineTo(p.x2, p.y2);
      });
      ctx.stroke();
    });
    ctx.restore();
  }
}

export function createCyberpunkRainStorm(canvas, options = {}) {
  const {
    flashEl = null,
    mouseLightEl = null,
    reducedMotion = false,
  } = options;

  const ctx = canvas.getContext("2d");
  const RAIN_COLORS = buildRainColors();
  const cloudCanvas = document.createElement("canvas");
  const cloudCtx = cloudCanvas.getContext("2d");

  let W = 0;
  let H = 0;
  let dpr = 1;
  let raf = 0;
  let running = false;
  let last = 0;

  let mx = 0;
  let my = 0;
  let wind = 0;
  let windTarget = 0;
  let windTimer = 0;
  let stormIntensity = 0;
  let stormTarget = 0;
  let stormTimer = 0;
  let flashTimer = 0;
  let lightningStrikes = [];

  const MAX_SPLASHES = 100;
  const splashPool = [];
  let splashCount = 0;
  const MAX_SPRAYS = 120;
  const sprayPool = [];
  let sprayCount = 0;

  let DROP_COUNT = reducedMotion ? 180 : 500;
  let drops = [];

  const REFL_COUNT = reducedMotion ? 15 : 40;
  const refls = [];

  let onMouseMove = null;

  function getSplash(x) {
    if (splashCount < MAX_SPLASHES) {
      let s = splashPool[splashCount];
      if (!s) {
        s = {};
        splashPool[splashCount] = s;
      }
      s.x = x + (Math.random() - 0.5) * 6;
      s.y = H - 1 - Math.random() * 4;
      s.r = 0;
      s.maxR = 6 + Math.random() * 10;
      s.opacity = 0.45 + Math.random() * 0.3;
      s.speed = 2 + Math.random() * 2;
      splashCount++;
    }
    if (sprayCount < MAX_SPRAYS) {
      const count = Math.random() < 0.7 ? 2 : 1;
      for (let n = 0; n < count && sprayCount < MAX_SPRAYS; n++) {
        let p = sprayPool[sprayCount];
        if (!p) {
          p = {};
          sprayPool[sprayCount] = p;
        }
        p.x = x + (Math.random() - 0.5) * 8;
        p.y = H - 2;
        const angle = -Math.PI / 2 + (Math.random() - 0.5) * 1.4;
        const force = 2 + Math.random() * 4;
        p.vx = Math.cos(angle) * force + wind * 0.15;
        p.vy = Math.sin(angle) * force;
        p.r = 0.5 + Math.random() * 1.0;
        p.opacity = 0.5 + Math.random() * 0.3;
        sprayCount++;
      }
    }
  }

  function resetRefl(r) {
    r.x = Math.random() * W;
    r.life = 0;
    r.opacity = 0.05 + Math.random() * 0.12;
    r.maxLife = 0.5 + Math.random() * 1.5;
    r.y = H * 0.72 + Math.random() * H * 0.28;
    r.radius = 1 + Math.random() * 3;
  }

  function drawCloudsToCache() {
    cloudCtx.clearRect(0, 0, W, H);
    const spots = [
      { x: W * 0.2, y: H * 0.1, rx: W * 0.35, ry: H * 0.12 },
      { x: W * 0.6, y: H * 0.05, rx: W * 0.3, ry: H * 0.1 },
      { x: W * 0.8, y: H * 0.15, rx: W * 0.25, ry: H * 0.08 },
      { x: W * 0.1, y: H * 0.2, rx: W * 0.4, ry: H * 0.14 },
      { x: W * 0.45, y: H * 0.08, rx: W * 0.35, ry: H * 0.11 },
    ];
    for (const s of spots) {
      const grad = cloudCtx.createRadialGradient(
        s.x,
        s.y,
        0,
        s.x,
        s.y,
        Math.max(s.rx, s.ry)
      );
      grad.addColorStop(0, "rgba(18,18,35,0.3)");
      grad.addColorStop(0.6, "rgba(14,14,28,0.12)");
      grad.addColorStop(1, "rgba(10,10,20,0)");
      cloudCtx.fillStyle = grad;
      cloudCtx.fillRect(s.x - s.rx, s.y - s.ry, s.rx * 2, s.ry * 2);
    }
  }

  function initDrops() {
    drops = Array.from(
      { length: DROP_COUNT },
      (_, i) => new RainDrop(W, H, RAIN_COLORS, true)
    );
  }

  function initRefls() {
    refls.length = 0;
    for (let i = 0; i < REFL_COUNT; i++) {
      const r = {
        x: Math.random() * W,
        y: H * 0.72 + Math.random() * H * 0.28,
        radius: 1 + Math.random() * 3,
        opacity: 0,
        life: 0,
        maxLife: 0.5 + Math.random() * 1.5,
      };
      refls.push(r);
      resetRefl(r);
    }
  }

  function resize() {
    dpr = Math.min(window.devicePixelRatio || 1, 2);
    W = window.innerWidth;
    H = window.innerHeight;
    canvas.width = Math.floor(W * dpr);
    canvas.height = Math.floor(H * dpr);
    canvas.style.width = "100%";
    canvas.style.height = "100%";
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    cloudCanvas.width = W;
    cloudCanvas.height = H;
    mx = W / 2;
    my = H / 2;
    drops.forEach((d) => d.setSize(W, H));
    drawCloudsToCache();
  }

  function updateWind(dt) {
    windTimer -= dt;
    if (windTimer <= 0) {
      windTarget = (Math.random() - 0.5) * 5;
      windTimer = 2 + Math.random() * 6;
    }
    wind += (windTarget - wind) * 0.008 * dt * 60;
  }

  function updateStorm(dt) {
    stormTimer -= dt;
    if (stormTimer <= 0) {
      stormTarget = Math.random();
      stormTimer = 8 + Math.random() * 15;
    }
    stormIntensity += (stormTarget - stormIntensity) * 0.003 * dt * 60;
  }

  function updateFlash(dt) {
    if (!flashEl || reducedMotion) return;
    if (flashTimer > 0) {
      flashEl.classList.add(flashTimer > 0.08 ? "storm-flash-bright" : "storm-flash");
      flashTimer -= dt;
      if (flashTimer <= 0) {
        flashEl.classList.remove("storm-flash", "storm-flash-bright");
      }
    }
  }

  function frame(now) {
    if (!running) return;
    const dt = Math.min((now - last) / 1000, 0.05);
    last = now;

    updateWind(dt);
    updateStorm(dt);
    updateFlash(dt);

    if (!reducedMotion) {
      const lightningChance = 0.0006 + stormIntensity * 0.005;
      if (lightningStrikes.length === 0 && Math.random() < lightningChance) {
        lightningStrikes.push(new NaturalLightning(W, H));
        flashTimer = 0.12;
      }
    }

    const speedMul = 0.8 + stormIntensity * 0.6;
    const windOffset = wind * 1.5;
    const stormA = 0.6 + stormIntensity * 0.4;

    ctx.clearRect(0, 0, W, H);
    ctx.globalAlpha = 0.35;
    ctx.drawImage(cloudCanvas, 0, 0);
    ctx.globalAlpha = 1;

    for (let i = lightningStrikes.length - 1; i >= 0; i--) {
      if (!lightningStrikes[i].update()) {
        lightningStrikes.splice(i, 1);
      } else {
        lightningStrikes[i].draw(ctx);
      }
    }

    for (let i = 0; i < REFL_COUNT; i++) {
      const r = refls[i];
      r.life += dt;
      if (r.life < 0.1) {
        r.opacity *= r.life / 0.1;
      } else {
        r.opacity *= Math.max(0, 1 - (r.life - 0.1) / (r.maxLife - 0.1));
      }
      if (r.life >= r.maxLife || r.opacity < 0.002) {
        resetRefl(r);
        continue;
      }
      ctx.beginPath();
      ctx.arc(r.x, r.y, r.radius, 0, Math.PI * 2);
      ctx.fillStyle = `rgba(100,120,200,${r.opacity})`;
      ctx.fill();
    }

    for (let i = 0; i < DROP_COUNT; i++) {
      const d = drops[i];
      d.update(dt, speedMul, wind);
      const a = d.opacity * stormA;
      const c = d.color;
      ctx.beginPath();
      ctx.moveTo(d.x, d.y);
      ctx.lineTo(d.x - windOffset, d.y - d.len);
      ctx.strokeStyle = `rgba(${c.r},${c.g},${c.b},${a})`;
      ctx.lineWidth = d.thick;
      ctx.lineCap = "round";
      ctx.stroke();
      if (d.y >= H - 5 && Math.random() < 0.04 * (0.3 + stormIntensity)) {
        getSplash(d.x);
      }
    }

    let write = 0;
    for (let i = 0; i < splashCount; i++) {
      const s = splashPool[i];
      s.r += s.speed * dt * 60;
      s.opacity -= 0.02 * dt * 60;
      if (s.opacity > 0 && s.r < s.maxR) {
        ctx.beginPath();
        ctx.ellipse(s.x, s.y, s.r, s.r * 0.3, 0, 0, Math.PI * 2);
        ctx.strokeStyle = `rgba(160,180,240,${s.opacity * 0.8})`;
        ctx.lineWidth = 1.2;
        ctx.stroke();
        if (s.r > 1) {
          ctx.beginPath();
          ctx.ellipse(s.x, s.y, s.r * 0.5, s.r * 0.15, 0, 0, Math.PI * 2);
          ctx.strokeStyle = `rgba(200,215,255,${s.opacity})`;
          ctx.lineWidth = 0.8;
          ctx.stroke();
        }
        if (write !== i) splashPool[write] = s;
        write++;
      }
    }
    splashCount = write;

    const GRAV = 0.15;
    write = 0;
    for (let i = 0; i < sprayCount; i++) {
      const p = sprayPool[i];
      p.vy += GRAV * dt * 60;
      p.x += p.vx * dt * 60;
      p.y += p.vy * dt * 60;
      p.opacity -= 0.015 * dt * 60;
      if (p.opacity > 0 && p.y < H) {
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fillStyle = `rgba(180,200,255,${p.opacity})`;
        ctx.fill();
        if (write !== i) sprayPool[write] = p;
        write++;
      }
    }
    sprayCount = write;

    raf = requestAnimationFrame(frame);
  }

  function start() {
    if (running) return;
    running = true;
    resize();
    initDrops();
    initRefls();
    splashCount = 0;
    sprayCount = 0;
    lightningStrikes = [];
    last = performance.now();

    if (mouseLightEl) {
      mouseLightEl.style.left = `${mx}px`;
      mouseLightEl.style.top = `${my}px`;
      onMouseMove = (e) => {
        mx = e.clientX;
        my = e.clientY;
        mouseLightEl.style.left = `${mx}px`;
        mouseLightEl.style.top = `${my}px`;
      };
      window.addEventListener("mousemove", onMouseMove, { passive: true });
    }

    raf = requestAnimationFrame(frame);
  }

  function stop() {
    running = false;
    cancelAnimationFrame(raf);
    if (onMouseMove) {
      window.removeEventListener("mousemove", onMouseMove);
      onMouseMove = null;
    }
    if (flashEl) {
      flashEl.classList.remove("storm-flash", "storm-flash-bright");
    }
    ctx.clearRect(0, 0, W, H);
  }

  return { start, stop, resize };
}
