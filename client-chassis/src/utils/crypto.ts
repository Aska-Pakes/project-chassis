/**
 * 前端加解密工具
 * 使用 CryptoJS AES 对敏感存储数据进行加密，防止明文泄露
 * 密钥存储于环境变量或代码中，提供基础防护而非军规级安全
 */
import CryptoJS from 'crypto-js'

/** 加密密钥 — 生产环境应从环境变量注入 */
const SECRET_KEY = CryptoJS.enc.Utf8.parse(
  import.meta.env.VITE_ENCRYPT_KEY || 'vue3-chassis-key16'
)

/** AES 配置选项 */
const AES_OPTIONS = {
  mode: CryptoJS.mode.ECB,
  padding: CryptoJS.pad.Pkcs7,
} as const

/**
 * AES 加密
 * @param plaintext - 明文
 * @returns Base64 编码的密文
 */
export function encrypt(plaintext: string): string {
  const src = CryptoJS.enc.Utf8.parse(plaintext)
  // CryptoJS 类型声明中 AESOptions 未导出，使用 any 绕过
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const encrypted = (CryptoJS.AES as any).encrypt(src, SECRET_KEY, AES_OPTIONS)
  return encrypted.toString()
}

/**
 * AES 解密
 * @param ciphertext - Base64 编码的密文
 * @returns 明文
 */
export function decrypt(ciphertext: string): string {
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const decrypted = (CryptoJS.AES as any).decrypt(ciphertext, SECRET_KEY, AES_OPTIONS)
  return decrypted.toString(CryptoJS.enc.Utf8)
}
