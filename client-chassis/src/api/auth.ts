import type { LoginParams, LoginResult } from "@/types";
import { post } from "@/utils/request";

/**
 * 登录请求
 */
export function loginApi(params: LoginParams) {
    return post<LoginResult>('/auth/login', params)
}

/** 登出 */
export function logoutApi(refreshToken: string) {
    return post<void>("/auth/logout", {"refreshToken": refreshToken})
}