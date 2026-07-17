/**
 * 文件相关 API
 */
import type { FileInfo } from '@/types/file'
import { upload } from '@/utils/request'

/**
 * 上传头像
 * @param blob  裁剪/压缩后的图片 Blob
 * @param onProgress  进度回调 (0~100)
 * @returns 服务端返回的头像 URL
 */
export function uploadAvatar(
  blob: Blob,
  onProgress?: (p: number) => void,
): Promise<FileInfo> {
  const fd = new FormData()
  fd.append('file', blob, 'avatar.webp')
  return upload('/file/avatar/upload', fd, onProgress)
}
