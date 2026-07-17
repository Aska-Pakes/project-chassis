package com.xx.server.module.file.service.impl;

import cn.hutool.core.util.StrUtil;
import com.xx.server.module.file.enums.FileCategory;
import com.xx.server.module.file.model.vo.FileVO;
import com.xx.server.module.file.service.IAvatarService;
import com.xx.server.module.file.service.IFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * 头像服务实现
 * <p>
 * 核心流程: Tika 检测类型 → Thumbnailator 多尺寸缩放+转 WebP → MinIO 上传
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AvatarServiceImpl implements IAvatarService {

    /** WebP MIME 类型 */
    private static final String WEBP_MIME = "image/webp";

    private final IFileService fileService;
    private final Tika tika = new Tika();

    @Override
    public FileVO uploadAvatar(Long userId, byte[] originalBytes, String originalName) {
        // 1. 校验
        validateAvatar(originalBytes, originalName);

        // 2. 生成对象 key 路径
        String basePath = buildBasePath(userId);

        // 3. 多尺寸处理 + 上传
        try {
            // 删除旧头像（幂等 — 文件不存在也不报错）
            deleteOldAvatar(basePath);

            // 512×512
            byte[] img512 = resizeToBytes(originalBytes, SIZE_512);
            FileVO vo512 = fileService.upload(FileCategory.AVATAR,
                    basePath + SIZE_512 + ".webp",
                    new ByteArrayInputStream(img512), WEBP_MIME,
                    originalName, img512.length);

            // 256×256
            byte[] img256 = resizeToBytes(originalBytes, SIZE_256);
            fileService.upload(FileCategory.AVATAR,
                    basePath + SIZE_256 + ".webp",
                    new ByteArrayInputStream(img256), WEBP_MIME,
                    originalName, img256.length);

            // 48×48
            byte[] img48 = resizeToBytes(originalBytes, SIZE_48);
            fileService.upload(FileCategory.AVATAR,
                    basePath + SIZE_48 + ".webp",
                    new ByteArrayInputStream(img48), WEBP_MIME,
                    originalName, img48.length);

            // 组装返回（各尺寸 URL 直接拼接，avatar 是公开读）
            String baseUrl = vo512.getUrl();
            // baseUrl 格式: http://localhost:9000/project-chassis/avatar/1/2/123/512.webp
            String prefix = StrUtil.removeSuffix(baseUrl, SIZE_512 + ".webp");

            FileVO result = FileVO.builder()
                    .objectKey(basePath + SIZE_512 + ".webp")
                    .originalName(originalName)
                    .fileSize(img512.length)
                    .mimeType(WEBP_MIME)
                    .url(basePath)
//                    .avatarUrls(FileVO.AvatarUrls.builder()
//                            .size512(prefix + SIZE_512 + ".webp")
//                            .size128(prefix + SIZE_128 + ".webp")
//                            .size48(prefix + SIZE_48 + ".webp")
//                            .build())
                    .build();

            log.info("[AVATAR] 用户 {} 头像上传成功", userId);

            // 4. 更新用户表的 avatar 字段（存 basePath，前端自行拼尺寸后缀）
//            sysUserService.lambdaUpdate()
//                    .set(SysUser::getAvatar, basePath)
//                    .eq(SysUser::getId, userId)
//                    .update();

            return result;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("[AVATAR] 头像处理失败: userId={}, error={}", userId, e.getMessage(), e);
            throw new RuntimeException("头像处理失败", e);
        }
    }

    /* ==================== 私有辅助方法 ==================== */

    /**
     * 校验头像文件
     */
    private void validateAvatar(byte[] bytes, String originalName) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("头像文件不能为空");
        }
        if (bytes.length > MAX_SIZE) {
            throw new IllegalArgumentException("头像大小不能超过 2MB");
        }
        // Tika 检测真实 MIME 类型（读文件头魔数）
        String detectedType = tika.detect(bytes, originalName);
        boolean allowed = false;
        for (String allowedType : ALLOWED_TYPES) {
            if (allowedType.equals(detectedType)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw new IllegalArgumentException("不支持的文件类型: " + detectedType + "，仅支持 PNG/JPEG/WebP");
        }
    }

    /**
     * 生成头像存储路径
     * <p>
     * 格式: avatar/{userId % 100}/{userId}/{size}.webp
     */
    private String buildBasePath(Long userId) {
        long shard = userId % 100;
        return "/" + FileCategory.AVATAR.getPrefix() + "/"
                + shard + "/"
                + userId + "/";
    }

    /**
     * Thumbnailator 缩放到指定尺寸并输出 WebP 字节数组
     */
    private byte[] resizeToBytes(byte[] originalBytes, int size) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Thumbnails.of(new ByteArrayInputStream(originalBytes))
                .size(size, size)
                .outputFormat("webp")
                .outputQuality(0.85)  // WebP 质量 (0.0~1.0), 0.85 平衡清晰度与文件大小
                .toOutputStream(out);
        return out.toByteArray();
    }

    /**
     * 删除旧头像文件（幂等 — 文件不存在也不报错）
     */
    private void deleteOldAvatar(String basePath) {
        fileService.delete(basePath + SIZE_512 + ".webp");
        fileService.delete(basePath + SIZE_256 + ".webp");
        fileService.delete(basePath + SIZE_48 + ".webp");
    }
}
