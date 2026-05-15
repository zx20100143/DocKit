package com.dockit.infra.storage;

import com.dockit.config.DocKitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 文件存储服务 - 对应 Go 中文件上传和图片处理逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final DocKitProperties props;

    private static final Set<String> IMG_EXTS = new HashSet<>(
            Arrays.asList(".jpg", ".jpeg", ".png", ".gif"));

    /**
     * 保存头像（裁剪后调整为 120x120）
     */
    public String saveAvatar(MultipartFile file, int x, int y, int width, int height) throws IOException {
        String ext = getExt(file.getOriginalFilename()).toLowerCase();
        if (!IMG_EXTS.contains(ext)) {
            throw new IllegalArgumentException("不支持的图片格式: " + ext);
        }
        String monthDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path saveDir = Paths.get(props.getUpload().getSavePath(), "avatars", monthDir);
        Files.createDirectories(saveDir);

        String fileName = "avatar_" + UUID.randomUUID().toString().replace("-", "") + ext;
        Path tmpPath = saveDir.resolve("tmp_" + fileName);
        file.transferTo(tmpPath.toFile());

        // 裁剪
        BufferedImage src = ImageIO.read(tmpPath.toFile());
        // 裁剪区域边界检查
        int safeX = Math.max(0, Math.min(x, src.getWidth() - 1));
        int safeY = Math.max(0, Math.min(y, src.getHeight() - 1));
        int safeW = Math.max(1, Math.min(width, src.getWidth() - safeX));
        int safeH = Math.max(1, Math.min(height, src.getHeight() - safeY));
        BufferedImage cropped = src.getSubimage(safeX, safeY, safeW, safeH);

        Path finalPath = saveDir.resolve(fileName);
        Thumbnails.of(cropped).size(120, 120).toFile(finalPath.toFile());
        Files.deleteIfExists(tmpPath);

        return "/uploads/avatars/" + monthDir + "/" + fileName;
    }

    /**
     * 保存文档附件
     */
    public String saveAttachment(MultipartFile file, Long bookId) throws IOException {
        String ext = getExt(file.getOriginalFilename()).toLowerCase();
        String allowExts = props.getUpload().getAllowExts();
        if (!allowExts.contains(ext)) {
            throw new IllegalArgumentException("不支持的文件类型: " + ext);
        }
        if (file.getSize() > props.getUpload().getMaxSize()) {
            throw new IllegalArgumentException("文件大小超出限制");
        }
        String monthDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path saveDir = Paths.get(props.getUpload().getSavePath(), "docs", String.valueOf(bookId), monthDir);
        Files.createDirectories(saveDir);
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path savePath = saveDir.resolve(fileName);
        file.transferTo(savePath.toFile());
        return "/uploads/docs/" + bookId + "/" + monthDir + "/" + fileName;
    }

    public void deleteFile(String httpPath) {
        if (httpPath == null || !httpPath.startsWith("/uploads/")) return;
        Path p = Paths.get(props.getUpload().getSavePath(),
                           httpPath.substring("/uploads/".length()));
        try { Files.deleteIfExists(p); } catch (IOException e) {
            log.warn("[删除文件失败] path={}", p, e);
        }
    }

    private String getExt(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : "";
    }
}
