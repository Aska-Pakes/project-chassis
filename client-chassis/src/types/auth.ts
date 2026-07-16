import type { UserInfo } from "./user"

/** 登录请求参数 */
export interface LoginParams {
  username: string
  password: string
}

/** 注册表单 */
export interface RegisterParams {
  username: string
  nickname: string  
  password: string
  confirmPassword: string
}

export interface LoginResult {
   token: string
  /** 刷新 token — 用于无感刷新 access_token */
  refreshToken: string
  userInfo: UserInfo
}

/** 表单字段校验错误集合 */
export type FieldErrors<T> = Partial<Record<keyof T, string>>