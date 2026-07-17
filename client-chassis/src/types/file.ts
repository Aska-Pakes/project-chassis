
export interface FileInfo {
    /** MinIO 中的对象 key（如 avatar/1/2/123/512.webp） */
    objectKey: string

    /** 原始文件名 */
    originalName: string
    /** 文件大小(字节) */
    fileSize: number

    /** MIME 类型 */
    mimeType: string

    /** 公开读则为直接访问 URL，私有则为签名 URL */
    url: string
}

