/** 用户上传的雨天背景：IndexedDB 持久化 + Object URL 显示 */

export const CUSTOM_RAIN_ID = "custom";

const DB_NAME = "personal-site-assets";
const STORE = "blobs";
const RECORD_KEY = "rain-custom";

let activeObjectUrl = null;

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

export function revokeCustomRainUrl() {
  if (activeObjectUrl) {
    URL.revokeObjectURL(activeObjectUrl);
    activeObjectUrl = null;
  }
}

function blobToObjectUrl(blob) {
  revokeCustomRainUrl();
  activeObjectUrl = URL.createObjectURL(blob);
  return activeObjectUrl;
}

export function validateRainImageFile(file) {
  if (!file) return "未选择文件";
  if (!file.type.startsWith("image/")) return "请选择图片文件（JPG / PNG / WebP 等）";
  return null;
}

export function formatFileMeta(file) {
  const mb = (file.size / 1024 / 1024).toFixed(1);
  return `${file.name} · ${mb}MB`;
}

export function readImageSize(url) {
  return new Promise((resolve) => {
    const img = new Image();
    img.onload = () => resolve({ width: img.naturalWidth, height: img.naturalHeight });
    img.onerror = () => resolve(null);
    img.src = url;
  });
}

export async function saveCustomRainFile(file) {
  const err = validateRainImageFile(file);
  if (err) throw new Error(err);

  const db = await openDb();
  await new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readwrite");
    tx.objectStore(STORE).put(
      {
        blob: file,
        name: file.name,
        type: file.type,
        size: file.size,
        savedAt: Date.now(),
      },
      RECORD_KEY
    );
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
  db.close();

  const url = blobToObjectUrl(file);
  const size = await readImageSize(url);
  const hint = size
    ? `${size.width}×${size.height} · 上传`
    : `${formatFileMeta(file)} · 上传`;

  return { url, hint, fileName: file.name };
}

export async function loadCustomRainFromDb() {
  const db = await openDb();
  const record = await new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readonly");
    const req = tx.objectStore(STORE).get(RECORD_KEY);
    req.onsuccess = () => resolve(req.result ?? null);
    req.onerror = () => reject(req.error);
  });
  db.close();

  if (!record?.blob) return null;

  const url = blobToObjectUrl(record.blob);
  const size = await readImageSize(url);
  const hint = size
    ? `${size.width}×${size.height} · 上传`
    : `${record.name || "自定义"} · 上传`;

  return { url, hint, fileName: record.name || "自定义图片" };
}

export async function clearCustomRainFromDb() {
  revokeCustomRainUrl();
  const db = await openDb();
  await new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, "readwrite");
    tx.objectStore(STORE).delete(RECORD_KEY);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
  db.close();
}
