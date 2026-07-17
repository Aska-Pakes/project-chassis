import type { LoginParams, LoginResult, RegisterParams } from "@/types";
import { post } from "@/utils/request";

/**
 * 登录请求
 */
export function loginApi(params: LoginParams) {
    return post<LoginResult>('/auth/login', params)
}

/**
 * 注册请求 — 注册成功后自动登录，返回 token + userInfo
 */
export function registerApi(params: RegisterParams) {
    return post<LoginResult>('/auth/register', params)
}

/** 登出 */
export function logoutApi(refreshToken: string) {
    return post<void>("/auth/logout", {"refreshToken": refreshToken})
}