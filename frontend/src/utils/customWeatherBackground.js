/** 各天气自定义背景：IndexedDB + 按档位 Object URL */

import { WEATHERS } from "@/data/weatherBackgrounds";

const DB_NAME = "personal-site-assets";
const STORE = "blobs";
const LEGACY_RAIN_KEY = "rain-custom";

const objectUrls = new Map();

function recordKey(weather) {
  return `custom-${weather}`;
}

function openDb() {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, 1);
    req.onupgradeneeded = () => {
      if (!req.result.objectStoreNames.contains(STORE)) {
        req.result.createObjectStore(STORE);
      }
    };
    req.onerror = () => reject(req.error);
    req.onsuccess = () => resolve(req.result);
  });
}

function getFromStore(db, key) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readonly");
    const req = tx.objectStore(STORE).get(key);
    req.onsuccess = () => resolve(req.result ?? null);
    req.onerror = () => reject(req.error);
  });
}

function putToStore(db, key, value) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readwrite");
    tx.objectStore(STORE).put(value, key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

function deleteFromStore(db, key) {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readwrite");
    tx.objectStore(STORE).delete(key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export function revokeCustomWeatherUrl(weather) {
  const url = objectUrls.get(weather);
  if (url) {
    URL.revokeObjectURL(url);
    objectUrls.delete(weather);
  }
}

function blobToObjectUrl(weather, blob) {
  revokeCustomWeatherUrl(weather);
  const url = URL.createObjectURL(blob);
  objectUrls.set(weather, url);
  return url;
}

export function validateWeatherImageFile(file) {
  if (!file) return "未选择文件";
  if (!file.type.startsWith("image/")) {
    return "请选择图片文件（JPG / PNG / WebP 等）";
  }
  return null;
}

function formatFileMeta(file) {
  const mb = (file.size / 1024 / 1024).toFixed(1);
  return `${file.name} · ${mb}MB`;
}

function readImageSize(url) {
  return new Promise((resolve) => {
    const img = new Image();
    img.onload = () =>
      resolve({ width: img.naturalWidth, height: img.naturalHeight });
    img.onerror = () => resolve(null);
    img.src = url;
  });
}

async function recordToAsset(record) {
  const url = blobToObjectUrl(record.weather, record.blob);
  const size = await readImageSize(url);
  const hint = size
    ? `${size.width}×${size.height}`
    : record.name || "自定义图片";
  return { url, hint, fileName: record.name || "自定义图片" };
}

export async function saveCustomWeatherFile(weather, file) {
  if (!WEATHERS.includes(weather)) throw new Error("无效天气类型");
  const err = validateWeatherImageFile(file);
  if (err) throw new Error(err);

  const db = await openDb();
  await putToStore(db, recordKey(weather), {
    blob: file,
    name: file.name,
    type: file.type,
    size: file.size,
    savedAt: Date.now(),
  });
  db.close();

  const url = blobToObjectUrl(weather, file);
  const size = await readImageSize(url);
  const hint = size ? `${size.width}×${size.height}` : formatFileMeta(file);

  return { url, hint, fileName: file.name };
}

export async function loadCustomWeatherFromDb(weather) {
  if (!WEATHERS.includes(weather)) return null;

  const db = await openDb();
  let record = await getFromStore(db, recordKey(weather));

  if (!record?.blob && weather === "rain") {
    const legacy = await getFromStore(db, LEGACY_RAIN_KEY);
    if (legacy?.blob) {
      await putToStore(db, recordKey("rain"), legacy);
      await deleteFromStore(db, LEGACY_RAIN_KEY);
      record = legacy;
    }
  }

  db.close();
  if (!record?.blob) return null;

  return recordToAsset({ ...record, weather, blob: record.blob });
}

export async function clearCustomWeatherFromDb(weather) {
  if (!WEATHERS.includes(weather)) return;
  revokeCustomWeatherUrl(weather);
  const db = await openDb();
  await deleteFromStore(db, recordKey(weather));
  db.close();
}

export async function loadAllCustomWeatherBackgrounds() {
  const out = {};
  for (const weather of WEATHERS) {
    try {
      out[weather] = await loadCustomWeatherFromDb(weather);
    } catch {
      out[weather] = null;
    }
  }
  return out;
}
