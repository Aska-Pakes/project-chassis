/**
 * Axios 错误处理策略
 * 统一映射 HTTP 状态码和业务错误码到用户可读的提示
 */
import { HTTP_CODE } from '@/config'
import type { AxiosError } from 'axios'

/**
 * HTTP 状态码 → 提示信息映射
 */
const HTTP_CODE_MESSAGE: Record<number, string> = {
  400: '请求参数错误',
  401: '登录已过期，请重新登录',
  403: '没有访问权限',
  404: '请求的资源不存在',
  405: '请求方法不允许',
  408: '请求超时',
  422: '提交的数据不符合要求',
  429: '请求过于频繁，请稍后重试',
  500: '服务器内部错误',
  502: '网关错误',
  503: '服务不可用',
  504: '网关超时',
}

/**
 * 判断是否为 Axios 取消请求产生的错误
 */
export function isCancelError(error: AxiosError): boolean {
  return error.code === 'ERR_CANCELED'
}

/**
 * 处理 HTTP 错误 — 将 Axios 错误转为用户友好的消息
 *
 * @param error - Axios 错误对象
 * @returns 用户可读的错误提示字符串（取消请求返回空字符串）
 */
export function handleHttpError(error: AxiosError): string {
  // 网络层面的错误（无 response 对象）
  if (!error.response) {
    if (isCancelError(error)) return ''

    const networkMessages: Record<string, string> = {
      'Network Error': '网络连接失败，请检查网络',
      'ECONNABORTED': '请求超时，请稍后重试',
    }
    return networkMessages[error.code as string] || '网络异常，请稍后重试'
  }

  const status = error.response.status
  return HTTP_CODE_MESSAGE[status] || `请求失败 (${status})`
}

/**
 * 判断是否为 Token 过期的业务响应
 * 用于触发无感刷新 token 流程
 *
 * @param code - 业务状态码
 */
export function isUnauthorized(code: number): boolean {
  return code === HTTP_CODE.UNAUTHORIZED
}
