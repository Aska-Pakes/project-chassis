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

/** 更新用户信息 */
export function updateUserInfoApi(data: Partial<UpdateUserInfoParams>) {
    return post<void>('/user/update', data)
}

/** 修改密码 */
export function changePasswordApi(data: ChangePasswordParams) {
    return post<void>('/user/change-password', data)
}

/** 用户可更新字段 */
export interface UpdateUserInfoParams {
    nickname: string
    email: string
    phone: string
}

export interface ChangePasswordParams {
    oldPassword: string
    newPassword: string
}