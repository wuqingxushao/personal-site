import { onMounted, onUnmounted, watch, nextTick } from "vue";
import { useWeatherStore } from "@/stores/weather";
import { createCyberpunkRainStorm } from "@/lib/cyberpunkRainStorm";
import { createCyberpunkSnowStorm } from "@/lib/cyberpunkSnowStorm";

export function useWeatherCanvas(canvasRef, overlayRefs = {}) {
  const weather = useWeatherStore();
  const { flashEl } = overlayRefs;

  let particles = [];
  let raf = 0;
  let ctx = null;
  let effect = null;
  let mode = null;

  const reducedMotion =
    typeof window !== "undefined" &&
    window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function setCanvasStyle(type) {
    const canvas = canvasRef.value;
    if (!canvas) return;
    canvas.classList.remove("is-storm", "is-snow-storm", "is-fog-storm");
    if (type === "rain") canvas.classList.add("is-storm");
    if (type === "snow") canvas.classList.add("is-snow-storm");
  }

  function stopEffect() {
    if (effect) {
      effect.stop();
      effect = null;
    }
    const canvas = canvasRef.value;
    if (canvas) {
      canvas.style.opacity = "";
    }
  }

  function stopSimple() {
    cancelAnimationFrame(raf);
    raf = 0;
  }

  function clearCanvas() {
    const canvas = canvasRef.value;
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = window.innerWidth;
    const h = window.innerHeight;
    canvas.width = Math.floor(w * dpr);
    canvas.height = Math.floor(h * dpr);
    canvas.style.width = "100%";
    canvas.style.height = "100%";
    const c = canvas.getContext("2d");
    c.setTransform(dpr, 0, 0, dpr, 0, 0);
    c.clearRect(0, 0, w, h);
  }

  function resize() {
    const canvas = canvasRef.value;
    if (!canvas) return;

    if ((mode === "rain" || mode === "snow") && effect) {
      effect.resize();
      return;
    }

    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.floor(window.innerWidth * dpr);
    canvas.height = Math.floor(window.innerHeight * dpr);
    canvas.style.width = "100%";
    canvas.style.height = "100%";
    ctx = canvas.getContext("2d");
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    spawn();
  }

  function spawn() {
    const w = window.innerWidth;
    const h = window.innerHeight;
    const count = 28;
    particles = Array.from({ length: count }, () => ({
      x: Math.random() * w,
      y: Math.random() * h,
      o: 0.15 + Math.random() * 0.55,
      r: 0.8 + Math.random() * 1.6,
      vy: -0.08 - Math.random() * 0.12,
      vx: 0.1 + Math.random() * 0.2,
    }));
  }

  function drawSimple() {
    if (!ctx || !canvasRef.value || mode !== "simple") return;
    const w = window.innerWidth;
    const h = window.innerHeight;
    ctx.clearRect(0, 0, w, h);

    particles.forEach((p) => {
      ctx.globalAlpha = p.o * 0.5;
      ctx.fillStyle = "#fff7e8";
      ctx.beginPath();
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
      ctx.fill();
      p.y += p.vy;
      p.x += p.vx;
      if (p.y < -5) {
        p.y = h + 5;
        p.x = Math.random() * w;
      }
    });

    ctx.globalAlpha = 1;
    raf = requestAnimationFrame(drawSimple);
  }

  function startRain() {
    const canvas = canvasRef.value;
    if (!canvas) return;
    stopSimple();
    stopEffect();
    mode = "rain";
    setCanvasStyle("rain");
    effect = createCyberpunkRainStorm(canvas, {
      flashEl: flashEl?.value ?? null,
      reducedMotion,
    });
    effect.start();
  }

  function startSnow() {
    const canvas = canvasRef.value;
    if (!canvas) return;
    stopSimple();
    stopEffect();
    mode = "snow";
    setCanvasStyle("snow");
    effect = createCyberpunkSnowStorm(canvas, {
      reducedMotion,
    });
    effect.start();
  }

  function startStatic() {
    stopEffect();
    stopSimple();
    mode = "static";
    setCanvasStyle("");
    clearCanvas();
  }

  function startSimple() {
    stopEffect();
    stopSimple();
    mode = "simple";
    setCanvasStyle(weather.active);
    resize();
    drawSimple();
  }

  async function applyMode(type) {
    if (type === "rain") {
      await nextTick();
      startRain();
    } else if (type === "snow") {
      await nextTick();
      startSnow();
    } else if (type === "fog") {
      await nextTick();
      startStatic();
    } else {
      startSimple();
    }
  }

  async function bootCanvas() {
    await nextTick();
    requestAnimationFrame(() => {
      applyMode(weather.active);
    });
  }

  onMounted(() => {
    bootCanvas();
    window.addEventListener("resize", resize);
    watch(() => weather.active, (t) => applyMode(t));
  });

  onUnmounted(() => {
    stopEffect();
    stopSimple();
    window.removeEventListener("resize", resize);
  });
}
