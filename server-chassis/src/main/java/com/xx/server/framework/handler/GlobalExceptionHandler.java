package com.xx.server.framework.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.xx.server.common.enums.ResultCode;
import com.xx.server.common.exception.BusinessException;
import com.xx.server.common.exception.ForbiddenException;
import com.xx.server.common.exception.SystemException;
import com.xx.server.common.exception.UnauthorizedException;
import com.xx.server.common.model.R;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 使用 @RestControllerAdvice 统一捕获 Controller 层抛出的异常，
 * 转换为 R<T> 统一格式返回给前端，确保异常信息的一致性和不泄漏敏感信息。
 * <p>
 * 设计原则:
 * - 业务异常 (ServiceException 子类) → 返回对应业务码，记录 WARN 日志
 * - 参数校验异常 → 提取具体字段错误信息，返回 400
 * - Sa-Token 鉴权异常 → 转换为自定义异常统一处理
 * - 未知异常 (Exception) → 返回 500 通用错误，记录完整 ERROR 堆栈，不向前端泄漏细节
 * <p>
 * 处置策略:
 * - 预期的业务错误 → WARN 级别日志 (不需要人工处理)
 * - 非预期的系统错误 → ERROR 级别日志 (需要人工排查)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* ==================================================================
     * 自定义业务异常
     * ================================================================== */

    /**
     * 业务逻辑异常 — HTTP 400
     * <p>前端正常展示错误信息即可，无需特殊处理。
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 未认证异常 — HTTP 401
     * <p>前端应跳转到登录页。
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<Void> handleUnauthorized(UnauthorizedException e) {
        log.warn("未认证: {}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 无权限异常 — HTTP 403
     * <p>前端应提示"无访问权限"。
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<Void> handleForbidden(ForbiddenException e) {
        log.warn("无权限: {}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 系统内部异常 — HTTP 500
     * <p>记录完整 ERROR 日志，前端只返回脱敏后的错误信息。
     */
    @ExceptionHandler(SystemException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleSystemException(SystemException e) {
        log.error("系统异常: code={}, message={}", e.getCode(), e.getMessage(), e);
        // 不向前端泄漏详细的内部错误信息
        return R.fail(ResultCode.INTERNAL_ERROR);
    }

    /* ==================================================================
     * Sa-Token 鉴权框架异常 → 转换为自定义异常
     * ================================================================== */

    /**
     * Sa-Token: 未登录
     */
    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<Void> handleNotLogin(NotLoginException e) {
        log.warn("Sa-Token未登录: {}", e.getMessage());
        return R.fail(ResultCode.UNAUTHORIZED);
    }

    /**
     * Sa-Token: 无权限
     */
    @ExceptionHandler(NotPermissionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<Void> handleNotPermission(NotPermissionException e) {
        log.warn("Sa-Token无权限: {}", e.getMessage());
        return R.fail(ResultCode.FORBIDDEN);
    }

    /**
     * Sa-Token: 无角色
     */
    @ExceptionHandler(NotRoleException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<Void> handleNotRole(NotRoleException e) {
        log.warn("Sa-Token无角色: {}", e.getMessage());
        return R.fail(ResultCode.FORBIDDEN);
    }

    /* ==================================================================
     * 参数校验异常 (JSR-303 / @Validated)
     * ================================================================== */

    /**
     * @RequestBody 参数校验失败
     * <p>提取每个字段的错误信息拼接返回。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }

    /**
     * Query 参数 / Form 参数校验失败
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败: {}", message);
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }

    /**
     * 单个参数校验失败 (@RequestParam @Validated)
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("约束校验失败: {}", message);
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }

    /**
     * 缺少必需参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少参数: {}", e.getMessage());
        return R.fail(ResultCode.BAD_REQUEST.getCode(), "缺少必需参数: " + e.getParameterName());
    }

    /**
     * 参数类型转换错误 (如需要数字却传入字符串)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配: {} = {}", e.getName(), e.getValue());
        return R.fail(ResultCode.BAD_REQUEST.getCode(),
                "参数类型错误: " + e.getName() + " 应为 " +
                (e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "未知类型"));
    }

    /* ==================================================================
     * Web / 文件上传 / 其他
     * ================================================================== */

    /**
     * 404 资源不存在
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public R<Void> handleNotFound(NoResourceFoundException e) {
        log.warn("资源不存在: {}", e.getMessage());
        return R.fail(ResultCode.NOT_FOUND);
    }

    /**
     * 数据库唯一约束冲突 — 如并发注册相同用户名
     * <p>DB 唯一索引作为并发安全的最终兜底。不泄漏具体字段名。
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public R<Void> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("数据冲突: {}", e.getMessage());
        return R.fail(ResultCode.CONFLICT, "数据已存在，请检查后重试");
    }

    /**
     * 文件上传大小超过限制
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("文件大小超过限制: {}", e.getMessage());
        return R.fail(ResultCode.FILE_SIZE_EXCEEDED, "上传文件大小超过限制");
    }

    /* ==================================================================
     * 兜底处理: 所有未捕获的异常 → 500
     * ================================================================== */

    /**
     * 未预期的异常 — 最终兜底
     * <p>
     * ERROR 日志记录完整堆栈，向前端仅返回 500 通用错误信息。
     * 避免将数据库结构、堆栈信息等敏感数据泄漏给前端。
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleException(Exception e) {
        log.error("未预期的系统异常", e);
        // 绝不向客户端泄漏异常细节
        return R.fail(ResultCode.INTERNAL_ERROR);
    }
}
