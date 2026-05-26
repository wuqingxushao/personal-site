import { onMounted, onUnmounted, watch, nextTick } from "vue";

import { useWeatherStore } from "@/stores/weather";

import { createCyberpunkRainStorm } from "@/lib/cyberpunkRainStorm";



export function useWeatherCanvas(canvasRef, overlayRefs = {}) {

  const weather = useWeatherStore();

  const { flashEl, mouseLightEl } = overlayRefs;



  let particles = [];

  let raf = 0;

  let ctx = null;

  let storm = null;

  let mode = null;



  const reducedMotion =

    typeof window !== "undefined" &&

    window.matchMedia("(prefers-reduced-motion: reduce)").matches;



  function setCanvasStyle(type) {

    const canvas = canvasRef.value;

    if (!canvas) return;

    if (type === "rain") {

      canvas.classList.add("is-storm");

      canvas.style.opacity = "";

      canvas.style.mixBlendMode = "";

    } else {

      canvas.classList.remove("is-storm");

      canvas.style.opacity = "";

      canvas.style.mixBlendMode = "";

    }

  }



  function stopStorm() {

    if (storm) {

      storm.stop();

      storm = null;

    }

  }



  function stopSimple() {

    cancelAnimationFrame(raf);

    raf = 0;

  }



  function resize() {

    const canvas = canvasRef.value;

    if (!canvas) return;



    if (mode === "rain" && storm) {

      storm.resize();

      return;

    }



    const dpr = Math.min(window.devicePixelRatio || 1, 2);

    canvas.width = Math.floor(window.innerWidth * dpr);

    canvas.height = Math.floor(window.innerHeight * dpr);

    canvas.style.width = "100%";

    canvas.style.height = "100%";

    ctx = canvas.getContext("2d");

    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

    spawn(weather.active);

  }



  function spawn(type) {

    const w = window.innerWidth;

    const h = window.innerHeight;

    const count =

      type === "snow" ? 90 : type === "rain" ? 120 : type === "fog" ? 40 : 28;

    particles = Array.from({ length: count }, () => {

      const base = {

        x: Math.random() * w,

        y: Math.random() * h,

        o: 0.15 + Math.random() * 0.55,

      };

      if (type === "rain") {

        return {

          ...base,

          len: 10 + Math.random() * 22,

          vy: 6 + Math.random() * 8,

          vx: -1.2 + Math.random() * 0.4,

        };

      }

      if (type === "snow") {

        return {

          ...base,

          r: 0.6 + Math.random() * 2.2,

          vy: 0.3 + Math.random() * 0.9,

          vx: -0.4 + Math.random() * 0.8,

          sway: Math.random() * Math.PI * 2,

        };

      }

      if (type === "fog") {

        return {

          ...base,

          r: 40 + Math.random() * 120,

          vx: 0.08 + Math.random() * 0.18,

          vy: 0,

        };

      }

      return {

        ...base,

        r: 0.8 + Math.random() * 1.6,

        vy: -0.08 - Math.random() * 0.12,

        vx: 0.1 + Math.random() * 0.2,

      };

    });

  }



  function drawSimple() {

    if (!ctx || !canvasRef.value || mode !== "simple") return;

    const w = window.innerWidth;

    const h = window.innerHeight;

    const type = weather.active;

    ctx.clearRect(0, 0, w, h);



    if (type === "snow") {

      particles.forEach((p) => {

        ctx.globalAlpha = p.o;

        ctx.fillStyle = "#e5e1da";

        ctx.beginPath();

        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);

        ctx.fill();

        p.sway += 0.01;

        p.x += p.vx + Math.sin(p.sway) * 0.3;

        p.y += p.vy;

        if (p.y > h + 10) {

          p.y = -10;

          p.x = Math.random() * w;

        }

      });

    } else if (type === "fog") {

      particles.forEach((p) => {

        const g = ctx.createRadialGradient(p.x, p.y, 0, p.x, p.y, p.r);

        g.addColorStop(0, `rgba(229, 225, 218, ${p.o * 0.12})`);

        g.addColorStop(1, "rgba(229, 225, 218, 0)");

        ctx.fillStyle = g;

        ctx.fillRect(p.x - p.r, p.y - p.r / 2, p.r * 2, p.r);

        p.x += p.vx;

        if (p.x > w + p.r) {

          p.x = -p.r;

          p.y = Math.random() * h;

        }

      });

    } else {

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

    }



    ctx.globalAlpha = 1;

    raf = requestAnimationFrame(drawSimple);

  }



  function startStorm() {

    const canvas = canvasRef.value;

    if (!canvas) return;

    stopSimple();

    stopStorm();

    mode = "rain";

    setCanvasStyle("rain");

    storm = createCyberpunkRainStorm(canvas, {

      flashEl: flashEl?.value ?? null,

      mouseLightEl: mouseLightEl?.value ?? null,

      reducedMotion,

    });

    storm.start();

  }



  function startSimple(type) {

    stopStorm();

    stopSimple();

    mode = "simple";

    setCanvasStyle(type);

    resize();

    drawSimple();

  }



  async function applyMode(type) {

    if (type === "rain") {

      await nextTick();

      startStorm();

    } else {

      startSimple(type);

    }

  }



  onMounted(() => {

    applyMode(weather.active);

    window.addEventListener("resize", resize);

    watch(

      () => weather.active,

      (t) => applyMode(t)

    );

  });



  onUnmounted(() => {

    stopStorm();

    stopSimple();

    window.removeEventListener("resize", resize);

  });

}


