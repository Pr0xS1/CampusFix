package com.pr0xs1.campusfix.controller;

import com.pr0xs1.campusfix.exception.BusinessException;
import com.pr0xs1.campusfix.pojo.Result;
import com.pr0xs1.campusfix.pojo.UploadResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/files")
public class FileController {

    /** 允许的图片扩展名 */
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "webp");

    /** 允许的业务类型，白名单同时挡住 bizType 里的路径穿越 */
    private static final Set<String> ALLOWED_BIZ = Set.of("avatar", "order", "finish");

    /** 业务上限：单文件 5MB */
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /** 上传根目录，默认 ./upload，可用 campusfix.upload.path 覆盖 */
    @Value("${campusfix.upload.path:./upload}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @RequestParam(required = false) String bizType) {
        // ---------- 1. 校验 ----------
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("图片不能超过 5MB");
        }
        String ext = extOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("只支持 jpg / jpeg / png / webp 格式的图片");
        }
        if (bizType == null || bizType.isBlank()) {
            bizType = "common";
        } else if (!ALLOWED_BIZ.contains(bizType)) {
            throw new BusinessException("不支持的业务类型：" + bizType);
        }

        // ---------- 2. 生成目录与文件名（原始文件名一律不用，防路径穿越） ----------
        String datePath = LocalDate.now().format(DATE_DIR);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = Paths.get(uploadPath).toAbsolutePath().normalize()
                .resolve(bizType).resolve(datePath);
        Path target = dir.resolve(fileName);

        // ---------- 3. 落盘 ----------
        try {
            Files.createDirectories(dir);
            // 必须用绝对路径：相对路径的 transferTo 会被解析到容器临时目录
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BusinessException("文件保存失败，请稍后重试");
        }

        // ---------- 4. 返回访问路径 ----------
        String url = "/upload/" + bizType + "/" + datePath + "/" + fileName;
        return Result.success(new UploadResult(url, file.getOriginalFilename(), file.getSize()));
    }

    /** 取小写扩展名，没有扩展名返回空串 */
    private String extOf(String originalName) {
        if (originalName == null) {
            return "";
        }
        int i = originalName.lastIndexOf('.');
        if (i < 0 || i == originalName.length() - 1) {
            return "";
        }
        return originalName.substring(i + 1).toLowerCase();
    }

}
