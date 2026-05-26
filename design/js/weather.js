(function () {
  const WEATHERS = ["rain", "snow", "clear", "fog"];
  const DEFAULT_LAT = 31.2304;
  const DEFAULT_LON = 121.4737;

  const layers = document.querySelectorAll(".weather-layer");
  const tabs = document.querySelectorAll(".weather-tab");
  const labelEl = document.getElementById("weather-label");
  const canvas = document.getElementById("weather-canvas");
  const ctx = canvas && canvas.getContext("2d");

  let active = "rain";
  let particles = [];
  let raf = 0;
  let manualOverride = false;

  const WEATHER_LABELS = {
    rain: "雨",
    snow: "雪",
    clear: "晴",
    fog: "雾",
  };

  /** Open-Meteo WMO weather_code → 四档背景 */
  function mapWeatherCode(code) {
    if (code === 0) return "clear";
    if (code >= 1 && code <= 3) return "clear";
    if (code >= 45 && code <= 48) return "fog";
    if (code >= 51 && code <= 67) return "fog";
    if (code >= 71 && code <= 77) return "snow";
    if (code >= 80 && code <= 82) return "rain";
    if (code >= 85 && code <= 86) return "snow";
    if (code >= 95 && code <= 99) return "rain";
    return "fog";
  }

  function updateLabel(type, source) {
    if (!labelEl) return;
    const name = WEATHER_LABELS[type] || type;
    labelEl.textContent = source === "live" ? `${name} · 实时` : `${name} · 预览`;
  }

  function resizeCanvas() {
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.floor(window.innerWidth * dpr);
    canvas.height = Math.floor(window.innerHeight * dpr);
    canvas.style.width = "100%";
    canvas.style.height = "100%";
    if (ctx) ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function spawnParticles(type) {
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

  function drawParticles() {
    if (!ctx || !canvas) return;
    const w = window.innerWidth;
    const h = window.innerHeight;
    ctx.clearRect(0, 0, w, h);

    if (active === "rain") {
      ctx.strokeStyle = "rgba(229, 225, 218, 0.35)";
      ctx.lineWidth = 1;
      particles.forEach((p) => {
        ctx.globalAlpha = p.o;
        ctx.beginPath();
        ctx.moveTo(p.x, p.y);
        ctx.lineTo(p.x + p.vx * 3, p.y + p.len);
        ctx.stroke();
        p.x += p.vx;
        p.y += p.vy;
        if (p.y > h + 20) {
          p.y = -20;
          p.x = Math.random() * w;
        }
      });
    } else if (active === "snow") {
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
    } else if (active === "fog") {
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
    raf = requestAnimationFrame(drawParticles);
  }

  function setWeather(type, options) {
    const opts = options || {};
    if (!WEATHERS.includes(type)) return;

    active = type;
    document.body.dataset.weather = type;

    layers.forEach((layer) => {
      layer.classList.toggle("is-active", layer.dataset.weather === type);
    });

    tabs.forEach((tab) => {
      const on = tab.dataset.weather === type;
      tab.classList.toggle("is-active", on);
      tab.setAttribute("aria-pressed", on ? "true" : "false");
    });

    updateLabel(type, opts.source || "preview");
    spawnParticles(type);

    if (opts.manual) {
      manualOverride = true;
    }
  }

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      setWeather(tab.dataset.weather, { manual: true, source: "preview" });
    });
  });

  async function fetchLiveWeather(lat, lon) {
    const url = new URL("https://api.open-meteo.com/v1/forecast");
    url.searchParams.set("latitude", String(lat));
    url.searchParams.set("longitude", String(lon));
    url.searchParams.set("current", "weather_code");
    url.searchParams.set("timezone", "auto");

    const res = await fetch(url.toString());
    if (!res.ok) throw new Error("weather fetch failed");
    const data = await res.json();
    const code = data?.current?.weather_code;
    if (typeof code !== "number") throw new Error("no weather code");
    return mapWeatherCode(code);
  }

  function loadLiveWeather() {
    const apply = (lat, lon) => {
      fetchLiveWeather(lat, lon)
        .then((type) => {
          if (!manualOverride) {
            setWeather(type, { source: "live" });
          }
        })
        .catch(() => {
          if (!manualOverride) {
            setWeather("fog", { source: "live" });
          }
        });
    };

    if (!navigator.geolocation) {
      apply(DEFAULT_LAT, DEFAULT_LON);
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (pos) => apply(pos.coords.latitude, pos.coords.longitude),
      () => apply(DEFAULT_LAT, DEFAULT_LON),
      { timeout: 8000, maximumAge: 600000 }
    );
  }

  window.addEventListener("resize", () => {
    resizeCanvas();
    spawnParticles(active);
  });

  resizeCanvas();
  setWeather("fog", { source: "preview" });
  drawParticles();
  loadLiveWeather();

  window.setInterval(() => {
    if (!manualOverride) {
      loadLiveWeather();
    }
  }, 30 * 60 * 1000);
})();
