/**
 * Cyberpunk winter snow engine (from Desktop snow.html).
 * DPR + resize aligned with cyberpunkRainStorm.
 */

function buildSnowColors() {
  const colors = [];
  for (let i = 0; i < 64; i++) {
    const cool = i / 64;
    const r = 218 + ((i * 5) % 26);
    const g = 228 + ((i * 7) % 22);
    const b = cool < 0.75 ? 238 + ((i * 3) % 17) : 220 + ((i * 11) % 22);
    colors.push({ r, g, b });
  }
  return colors;
}

function randRange(min, max) {
  return min + Math.random() * (max - min);
}

function makeSnowSprite(type, size) {
  const pad = Math.ceil(size * 0.4);
  const sprite = document.createElement("canvas");
  sprite.width = sprite.height = size + pad * 2;
  const sctx = sprite.getContext("2d");
  const cx = sprite.width / 2;
  const cy = sprite.height / 2;
  const r = size / 2;

  sctx.lineCap = "round";
  sctx.lineJoin = "round";

  if (type === "speck") {
    const g = sctx.createRadialGradient(
      cx - r * 0.22,
      cy - r * 0.25,
      0,
      cx,
      cy,
      r * 1.15
    );
    g.addColorStop(0, "rgba(255,255,255,0.92)");
    g.addColorStop(0.45, "rgba(235,245,255,0.58)");
    g.addColorStop(1, "rgba(235,245,255,0)");
    sctx.fillStyle = g;
    sctx.beginPath();
    sctx.arc(cx, cy, r, 0, Math.PI * 2);
    sctx.fill();
  }

  if (type === "crumb") {
    const dots = 4 + ((Math.random() * 5) | 0);
    for (let i = 0; i < dots; i++) {
      const a = Math.random() * Math.PI * 2;
      const d = Math.random() * r * 0.48;
      const rr = r * randRange(0.28, 0.58);
      const x = cx + Math.cos(a) * d;
      const y = cy + Math.sin(a) * d;
      const g = sctx.createRadialGradient(
        x - rr * 0.28,
        y - rr * 0.28,
        0,
        x,
        y,
        rr
      );
      g.addColorStop(0, "rgba(255,255,255,0.9)");
      g.addColorStop(0.7, "rgba(232,244,255,0.62)");
      g.addColorStop(1, "rgba(232,244,255,0)");
      sctx.fillStyle = g;
      sctx.beginPath();
      sctx.ellipse(
        x,
        y,
        rr * randRange(0.78, 1.3),
        rr * randRange(0.7, 1.18),
        a,
        0,
        Math.PI * 2
      );
      sctx.fill();
    }
  }

  if (type === "crystal") {
    sctx.shadowBlur = r * 0.45;
    sctx.shadowColor = "rgba(220,245,255,0.7)";
    sctx.strokeStyle = "rgba(246,252,255,0.82)";
    sctx.lineWidth = Math.max(0.7, size * 0.035);
    const arms = 6;
    for (let i = 0; i < arms; i++) {
      const a = (Math.PI * 2 / arms) * i + randRange(-0.035, 0.035);
      const len = r * randRange(0.72, 0.96);
      const ex = cx + Math.cos(a) * len;
      const ey = cy + Math.sin(a) * len;
      sctx.beginPath();
      sctx.moveTo(cx, cy);
      sctx.lineTo(ex, ey);
      sctx.stroke();

      const branches = 2 + ((Math.random() * 2) | 0);
      for (let b = 1; b <= branches; b++) {
        const t = b / (branches + 1);
        const bx = cx + Math.cos(a) * len * t;
        const by = cy + Math.sin(a) * len * t;
        const sideLen = len * randRange(0.16, 0.28) * (1 - t * 0.18);
        for (const side of [-1, 1]) {
          const ba = a + side * randRange(0.78, 1.05);
          sctx.beginPath();
          sctx.moveTo(bx, by);
          sctx.lineTo(
            bx + Math.cos(ba) * sideLen,
            by + Math.sin(ba) * sideLen
          );
          sctx.stroke();
        }
      }
    }
    sctx.shadowBlur = 0;
    sctx.fillStyle = "rgba(255,255,255,0.82)";
    sctx.beginPath();
    sctx.arc(cx, cy, Math.max(1, r * 0.12), 0, Math.PI * 2);
    sctx.fill();
  }

  return sprite;
}

function buildSnowSprites() {
  return {
    speck: Array.from({ length: 20 }, () =>
      makeSnowSprite("speck", randRange(7, 14))
    ),
    crumb: Array.from({ length: 18 }, () =>
      makeSnowSprite("crumb", randRange(14, 28))
    ),
    crystal: Array.from({ length: 10 }, () =>
      makeSnowSprite("crystal", randRange(26, 44))
    ),
  };
}

function resampleGroundSnow(oldHeights, oldW, newW, baseHeight) {
  if (!oldHeights?.length || oldW <= 0) {
    return {
      target: new Array(Math.max(newW, 1)).fill(baseHeight),
      display: new Array(Math.max(newW, 1)).fill(baseHeight),
    };
  }
  const target = new Array(newW);
  const display = new Array(newW);
  for (let x = 0; x < newW; x++) {
    const srcX = (x / Math.max(newW - 1, 1)) * (oldW - 1);
    const i0 = Math.floor(srcX);
    const i1 = Math.min(oldW - 1, i0 + 1);
    const t = srcX - i0;
    const h = oldHeights[i0] * (1 - t) + oldHeights[i1] * t;
    target[x] = h;
    display[x] = h;
  }
  return { target, display };
}

function flakeCountForViewport(W, H, reducedMotion) {
  if (reducedMotion) return 120;
  const area = W * H;
  return Math.min(520, Math.max(220, Math.floor(area / 6200)));
}

class SnowFlake {
  constructor(W, H, colors, sprites, initial) {
    this.W = W;
    this.H = H;
    this.colors = colors;
    this.sprites = sprites;
    this.reset(initial);
  }

  setSize(W, H) {
    this.W = W;
    this.H = H;
  }

  reset(initial) {
    this.x = Math.random() * (this.W + 220) - 110;
    this.y = initial
      ? Math.random() * this.H * 1.25 - this.H * 0.25
      : -20 - Math.random() * 160;
    this.depth = Math.random();
    const roll = Math.random();
    this.type =
      this.depth > 0.88 && roll < 0.18
        ? "crystal"
        : roll < 0.82
          ? "crumb"
          : "speck";
    this.sprite =
      this.sprites[this.type][
        (Math.random() * this.sprites[this.type].length) | 0
      ];
    this.r =
      this.type === "crystal"
        ? randRange(7.5, 14)
        : this.type === "crumb"
          ? randRange(3.8, 9)
          : randRange(1.2, 3.2);
    this.baseSpeed = randRange(0.22, 0.95) + this.depth * randRange(0.32, 1.1);
    this.opacity =
      this.type === "crystal"
        ? randRange(0.22, 0.38)
        : this.depth < 0.72
          ? randRange(0.12, 0.34)
          : randRange(0.2, 0.46);
    this.sway = randRange(0.12, 1.05) + this.depth * randRange(0.3, 1.45);
    this.phase = Math.random() * Math.PI * 2;
    this.spin = (Math.random() - 0.5) * 0.025;
    this.parallax = 0.22 + this.depth * 1.65;
    this.color = this.colors[(Math.random() * 64) | 0];
    this.angle = Math.random() * Math.PI;
    this.scaleX =
      this.type === "speck" ? randRange(0.9, 1.35) : randRange(0.95, 1.32);
    this.scaleY =
      this.type === "speck" ? randRange(0.88, 1.28) : randRange(0.92, 1.28);
  }

  update(dt, speedMul, wind) {
    this.phase += (0.012 + this.spin) * dt * 60;
    this.angle += this.spin * dt * 60;
    this.y += this.baseSpeed * speedMul * dt * 60;
    this.x +=
      (Math.sin(this.phase) * this.sway +
        Math.sin(this.phase * 0.43) * 0.28 +
        wind * this.parallax) *
      dt *
      60;
    if (this.x < -220 || this.x > this.W + 220) {
      this.reset(false);
    }
  }

  landedOn(surfaceY) {
    return this.y >= surfaceY - this.r * 0.35;
  }

  depositAmount() {
    if (this.type === "crystal") return 0.09;
    if (this.type === "crumb") return 0.045;
    return 0.022;
  }

  depositRadius() {
    return Math.max(2, Math.floor(this.r * 1.1));
  }

  draw(ctx, coldIntensity) {
    const c = this.color;
    const a = this.opacity * (0.62 + coldIntensity * 0.28);

    if (this.type === "speck") {
      ctx.globalAlpha = a;
      ctx.fillStyle = `rgb(${c.r},${c.g},${c.b})`;
      const s = Math.max(1.2, this.r * 1.35);
      ctx.beginPath();
      ctx.arc(this.x, this.y, s * 0.5, 0, Math.PI * 2);
      ctx.fill();
      ctx.globalAlpha = 1;
      return;
    }

    ctx.save();
    ctx.translate(this.x, this.y);
    ctx.rotate(this.angle);
    ctx.scale(this.scaleX, this.scaleY);
    ctx.globalAlpha = a;
    ctx.drawImage(this.sprite, -this.r, -this.r, this.r * 2, this.r * 2);
    ctx.restore();
    ctx.globalAlpha = 1;
  }
}

export function createCyberpunkSnowStorm(canvas, options = {}) {
  const { reducedMotion = false } = options;

  const ctx = canvas.getContext("2d");
  const SNOW_COLORS = buildSnowColors();
  const snowSprites = buildSnowSprites();
  const cloudCanvas = document.createElement("canvas");
  const cloudCtx = cloudCanvas.getContext("2d");

  let W = 0;
  let H = 0;
  let dpr = 1;
  let raf = 0;
  let running = false;
  let last = 0;
  let wind = 0;
  let windTarget = 0;
  let windTimer = 0;
  let coldIntensity = 0.35;
  let coldTarget = 0.35;
  let coldTimer = 0;
  let flakes = [];
  let flakeCount = 0;
  const baseSnowHeight = 6;
  const maxSnowHeight = 110;
  let groundTarget = [];
  let groundDisplay = [];

  function initGround(preserveTarget = null, preserveDisplay = null, oldW = 0) {
    if (preserveTarget?.length && oldW > 0 && oldW !== W) {
      const resampled = resampleGroundSnow(
        preserveDisplay ?? preserveTarget,
        oldW,
        W,
        baseSnowHeight
      );
      groundTarget = resampled.target;
      groundDisplay = resampled.display;
      return;
    }
    if (groundTarget.length === W && groundDisplay.length === W) return;
    groundTarget = new Array(Math.max(W, 1)).fill(baseSnowHeight);
    groundDisplay = new Array(Math.max(W, 1)).fill(baseSnowHeight);
  }

  function surfaceAt(x) {
    const ix = Math.floor(x);
    if (ix < 0 || ix >= W || !groundDisplay.length) return H;
    return H - groundDisplay[ix];
  }

  function depositSnow(x, amount, radius) {
    const cx = Math.floor(x);
    const r = Math.max(1, radius);
    for (let dx = -r; dx <= r; dx++) {
      const tx = cx + dx;
      if (tx < 0 || tx >= W) continue;
      const factor = Math.cos((dx / r) * (Math.PI / 2));
      groundTarget[tx] = Math.min(
        maxSnowHeight,
        groundTarget[tx] + amount * factor
      );
    }
  }

  function tickGround(dt, coldIntensity) {
    const motion = reducedMotion ? 0.35 : 1;
    const ambient =
      0.0045 * dt * 60 * (0.45 + coldIntensity * 0.55) * motion;
    const lerp = 0.012 * dt * 60 * motion;

    for (let x = 0; x < W; x++) {
      if (groundTarget[x] < maxSnowHeight * 0.72) {
        groundTarget[x] += ambient;
      }
      const delta = groundTarget[x] - groundDisplay[x];
      groundDisplay[x] += delta * Math.min(1, lerp);
    }
  }

  function drawGroundSnow(coldIntensity) {
    if (W <= 0 || H <= 0 || !groundDisplay.length) return;

    ctx.beginPath();
    ctx.moveTo(0, H);
    for (let x = 0; x < W; x++) {
      ctx.lineTo(x, H - groundDisplay[x]);
    }
    ctx.lineTo(W, H);
    ctx.closePath();

    let peak = baseSnowHeight;
    for (let i = 0; i < groundDisplay.length; i++) {
      if (groundDisplay[i] > peak) peak = groundDisplay[i];
    }
    peak = Math.min(maxSnowHeight, peak);
    const snowGradient = ctx.createLinearGradient(0, H - peak, 0, H);
    const topA = 0.14 + coldIntensity * 0.1;
    snowGradient.addColorStop(0, `rgba(240, 248, 255, ${topA})`);
    snowGradient.addColorStop(0.5, "rgba(255, 255, 255, 0.28)");
    snowGradient.addColorStop(1, "rgba(210, 228, 245, 0.55)");
    ctx.fillStyle = snowGradient;
    ctx.fill();

  }

  function drawCloudsToCache() {
    cloudCtx.clearRect(0, 0, W, H);
    const wash = cloudCtx.createLinearGradient(0, 0, 0, H);
    wash.addColorStop(0, "rgba(14, 22, 38, 0.22)");
    wash.addColorStop(0.35, "rgba(12, 20, 34, 0.08)");
    wash.addColorStop(1, "rgba(0, 0, 0, 0)");
    cloudCtx.fillStyle = wash;
    cloudCtx.fillRect(0, 0, W, H);
  }

  function initFlakes(spread = true) {
    flakeCount = flakeCountForViewport(W, H, reducedMotion);
    flakes = Array.from(
      { length: flakeCount },
      () => new SnowFlake(W, H, SNOW_COLORS, snowSprites, spread)
    );
  }

  function resize() {
    const prevW = W;
    const prevTarget = groundTarget.length ? [...groundTarget] : null;
    const prevDisplay = groundDisplay.length ? [...groundDisplay] : null;

    dpr = Math.min(window.devicePixelRatio || 1, 2);
    W = window.innerWidth;
    H = window.innerHeight;

    canvas.width = Math.floor(W * dpr);
    canvas.height = Math.floor(H * dpr);
    canvas.style.width = "100%";
    canvas.style.height = "100%";
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

    cloudCanvas.width = Math.floor(W * dpr);
    cloudCanvas.height = Math.floor(H * dpr);
    cloudCtx.setTransform(dpr, 0, 0, dpr, 0, 0);
    drawCloudsToCache();

    initGround(prevTarget, prevDisplay, prevW);

    if (flakes.length) {
      const nextCount = flakeCountForViewport(W, H, reducedMotion);
      flakes.forEach((f) => {
        f.setSize(W, H);
        f.x = Math.min(Math.max(f.x, -80), W + 80);
        if (f.y > H + 40) f.y = Math.random() * H * 0.5;
      });
      if (nextCount !== flakes.length) {
        initFlakes(false);
      }
    }
  }

  function updateWind(dt) {
    windTimer -= dt;
    if (windTimer <= 0) {
      windTarget = (Math.random() - 0.5) * 2.8;
      windTimer = 3 + Math.random() * 7;
    }
    wind += (windTarget - wind) * 0.006 * dt * 60;
  }

  function updateCold(dt) {
    coldTimer -= dt;
    if (coldTimer <= 0) {
      coldTarget = 0.2 + Math.random() * 0.8;
      coldTimer = 7 + Math.random() * 14;
    }
    coldIntensity += (coldTarget - coldIntensity) * 0.004 * dt * 60;
  }

  function frame(now) {
    if (!running) return;
    const dt = Math.min((now - last) / 1000, 0.05);
    last = now;

    updateWind(dt);
    updateCold(dt);
    tickGround(dt, coldIntensity);

    const speedMul = 0.88 + coldIntensity * 0.55;

    ctx.clearRect(0, 0, W, H);
    ctx.globalAlpha = 0.55;
    ctx.drawImage(cloudCanvas, 0, 0, W, H);
    ctx.globalAlpha = 1;

    const horizon = ctx.createLinearGradient(0, H * 0.72, 0, H);
    horizon.addColorStop(0, "rgba(190,225,255,0)");
    horizon.addColorStop(1, `rgba(220,240,255,${0.05 + coldIntensity * 0.04})`);
    ctx.fillStyle = horizon;
    ctx.fillRect(0, H * 0.72, W, H * 0.28);

    drawGroundSnow(coldIntensity);

    for (let i = 0; i < flakeCount; i++) {
      const flake = flakes[i];
      flake.update(dt, speedMul, wind);

      if (flake.landedOn(surfaceAt(flake.x))) {
        depositSnow(flake.x, flake.depositAmount(), flake.depositRadius());
        flake.reset(false);
        continue;
      }

      if (flake.y > H + flake.r * 8) {
        flake.reset(false);
        continue;
      }

      flake.draw(ctx, coldIntensity);
    }

    raf = requestAnimationFrame(frame);
  }

  function start() {
    if (running) return;
    running = true;
    resize();
    initGround();
    initFlakes(true);
    last = performance.now();

    raf = requestAnimationFrame(frame);
  }

  function stop() {
    running = false;
    cancelAnimationFrame(raf);
    ctx.clearRect(0, 0, W, H);
    flakes = [];
    groundTarget = [];
    groundDisplay = [];
  }

  return { start, stop, resize };
}
