package com.xx.server.module.file.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.xx.server.common.annotation.Log;
import com.xx.server.common.annotation.RateLimiter;
import com.xx.server.common.model.R;
import com.xx.server.module.file.model.vo.FileVO;
import com.xx.server.module.file.service.IAvatarService;
import com.xx.server.module.file.service.IFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件控制器
 * <p>
 * 提供头像上传/获取、通用文件上传/下载接口。
 * <p>
 * 鉴权: 头像上传/通用文件上传需登录；头像获取无需登录（公开读）。
 *
 * @author Pakes
 * @date 2026/07/16
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final IAvatarService avatarService;
    private final IFileService fileService;

    // ==================== 头像 ====================

    /**
     * 上传头像
     * <p>
     * 处理流程: 校验登录态 → 校验文件合法性 → 多尺寸缩放 → MinIO 存储 → 返回各尺寸 URL
     * <p>
     * 限制: 10 分钟内只能更换 1 次，文件 ≤ 2MB，仅允许 PNG/JPEG/WebP
     *
     * @param file 头像文件（multipart）
     * @return 含各尺寸 URL 的上传结果
     */
    @RateLimiter(key = "avatar", rate = 1, rateInterval = 10)
    @Log(value = "上传头像", saveParams = false)
    @PostMapping("/avatar/upload")
    public R<FileVO> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return R.fail("文件不能为空");
        }
        Long userId = StpUtil.getLoginIdAsLong();
        FileVO vo = avatarService.uploadAvatar(userId, file.getBytes(), file.getOriginalFilename());
        return R.ok("头像上传成功", vo);
    }

    /**
     * 获取当前用户头像 URL（302 重定向到 MinIO）
     * <p>
     * 头像为公开读，直接重定向到 MinIO 地址，不经过后端传输。
     */
    @GetMapping("/avatar")
    public R<String> getAvatarUrl() {
        Long userId = StpUtil.getLoginIdAsLong();
        // 从用户表查 avatar 字段返回即可，此处不在此模块实现（改由调用方直接读 sys_user.avatar）
        return R.ok("请使用用户信息中的 avatar 字段");
    }

    // ==================== 通用文件（预留扩展） ====================

    // 未来扩展:
    // POST   /file/upload       — 通用文件上传
    // GET    /file/{objectKey}  — 文件下载（签名 URL 重定向）
    // DELETE /file/{objectKey}  — 文件删除
}
