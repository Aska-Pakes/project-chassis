/**
 * AES 加解密工具
 *
 * 用途：对 localStorage 中的 Token、用户信息等敏感数据进行 AES-ECB 加密。
 *       防止直接以明文形式暴露在浏览器 DevTools Application 面板中。
 *
 * 约束：
 *   - AES 密钥必须是 16 / 24 / 32 字节，否则 CryptoJS 行为未定义
 *   - 密钥在客户端 JS 中可见（任意打开 Sources 面板即可获取），这是
 *     浏览器端加密的天然限制，无法消除，但能防御「只看 Application 面板」
 *     的快速窥探
 *   - 真正敏感数据的防护应依赖 HTTPS + HttpOnly Cookie + 后端校验
 */
import CryptoJS from 'crypto-js'

/**
 * 从密码短语派生 16 字节 AES 密钥
 *
 * 解决任意长度字符串 → 严格 16 字节密钥的问题：
 * 先 MD5 哈希 → 输出固定 16 字节十六进制字符串 → 用作 AES 密钥
 */
function deriveKey(passphrase: string): CryptoJS.lib.WordArray {
  return CryptoJS.enc.Utf8.parse(CryptoJS.MD5(passphrase).toString())
}

/** 生产环境应从 VITE_ENCRYPT_KEY 环境变量注入，否则使用默认值 */
const RAW_KEY = import.meta.env.VITE_ENCRYPT_KEY || 'chassis-default-key'
const SECRET_KEY = deriveKey(RAW_KEY)

/** AES-ECB + PKCS7，与 CryptoJS 默认配置一致 */
const AES_OPTIONS = {
  mode: CryptoJS.mode.ECB,
  padding: CryptoJS.pad.Pkcs7,
} as const

/**
 * AES 加密
 *
 * @param plaintext - 明文字符串
 * @returns Base64 密文
 */
export function encrypt(plaintext: string): string {
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const encrypted = (CryptoJS.AES as any).encrypt(plaintext, SECRET_KEY, AES_OPTIONS)
  return encrypted.toString()
}

/**
 * AES 解密
 *
 * @param ciphertext - Base64 密文
 * @returns 明文；解密失败时返回空字符串（不会抛出异常）
 */
export function decrypt(ciphertext: string): string {
  try {
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const decrypted = (CryptoJS.AES as any).decrypt(ciphertext, SECRET_KEY, AES_OPTIONS)
    const result = decrypted.toString(CryptoJS.enc.Utf8)
    return result || ''
  } catch {
    return ''
  }
}
