import { ref } from "vue";
import { adminUploadMedia } from "@/api/admin";
import { resolveAuthToken } from "@/utils/authToken";

export { resolveAuthToken };

export function useAdminMediaUpload(getToken, getPurpose) {
  const uploading = ref(false);
  const uploadError = ref("");
  const uploadSuccess = ref("");

  async function upload(file) {
    if (!file) return null;
    const token = resolveAuthToken(getToken);
    if (!token) {
      uploadError.value = "未登录或会话已过期，请重新登录后再上传";
      throw new Error(uploadError.value);
    }
    uploading.value = true;
    uploadError.value = "";
    uploadSuccess.value = "";
    try {
      const purpose =
        typeof getPurpose === "function" ? getPurpose() : getPurpose;
      const res = await adminUploadMedia(file, token, purpose || undefined);
      const media = res.data;
      if (!media?.url) {
        throw new Error("上传成功但未返回文件地址");
      }
      uploadSuccess.value = "图片已上传";
      return media;
    } catch (e) {
      uploadError.value = e?.message ?? "上传失败";
      throw e;
    } finally {
      uploading.value = false;
    }
  }

  return { uploading, uploadError, uploadSuccess, upload };
}
