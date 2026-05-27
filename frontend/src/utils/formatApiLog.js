/**
 * 修复 UTF-8 被误按 Latin-1 解码后的乱码（与后端 TextEncodingRepair 一致）
 */
function repairUtf8Mojibake(text) {
  if (!text) return text;
  if (/[\u4e00-\u9fff]/.test(text)) return text;
  try {
    const bytes = Uint8Array.from(text, (ch) => ch.charCodeAt(0) & 0xff);
    const recovered = new TextDecoder("utf-8").decode(bytes);
    if (/[\u4e00-\u9fff]/.test(recovered)) return recovered;
    const t = text.trim();
    const r = recovered.trim();
    if (
      (r.startsWith("{") || r.startsWith("[")) &&
      !(t.startsWith("{") || t.startsWith("["))
    ) {
      return recovered;
    }
  } catch {
    /* keep original */
  }
  return text;
}

/** 将 API 日志中的 JSON 文本格式化为可读字符串 */
export function formatApiLogText(value) {
  if (value == null || value === "") {
    return "（空）";
  }
  const text = repairUtf8Mojibake(String(value).trim());
  if (!text) return "（空）";
  try {
    return JSON.stringify(JSON.parse(text), null, 2);
  } catch {
    return text;
  }
}
