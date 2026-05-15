package com.dockit.infra.converter;

import com.dockit.config.DocKitProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 文档导出服务 - 对应 Go converter/converter.go
 * 使用 wkhtmltopdf 将 HTML 转换为 PDF，或将 Markdown 导出为 Word/Epub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final DocKitProperties props;

    /**
     * 将 HTML 文件转为 PDF（使用 wkhtmltopdf）
     *
     * @param htmlPath  HTML 文件路径
     * @param pdfPath   输出 PDF 路径
     * @return 是否成功
     */
    public boolean htmlToPdf(String htmlPath, String pdfPath) {
        String wkPath = props.getWkhtmltopdfPath();
        if (wkPath == null || wkPath.isBlank()) {
            wkPath = "wkhtmltopdf";
        }
        List<String> cmd = new ArrayList<>();
        cmd.add(wkPath);
        cmd.add("--encoding"); cmd.add("utf-8");
        cmd.add("--margin-top"); cmd.add("10");
        cmd.add("--margin-bottom"); cmd.add("10");
        cmd.add("--margin-left"); cmd.add("10");
        cmd.add("--margin-right"); cmd.add("10");
        cmd.add(htmlPath);
        cmd.add(pdfPath);

        try {
            Process process = new ProcessBuilder(cmd)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                log.warn("[PDF导出超时] html={}", htmlPath);
                return false;
            }
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                log.warn("[PDF导出失败] exitCode={}, html={}", exitCode, htmlPath);
                return false;
            }
            return true;
        } catch (IOException | InterruptedException e) {
            log.error("[PDF导出异常] html={}", htmlPath, e);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 异步导出知识库为 PDF
     *
     * @param bookId    知识库 ID
     * @param htmlPath  合并后的 HTML 文件路径
     * @param outputDir 输出目录
     * @return 输出 PDF 路径
     */
    @Async("exportExecutor")
    public java.util.concurrent.CompletableFuture<String> exportBookPdf(Long bookId, String htmlPath, String outputDir) {
        try {
            Path outDir = Paths.get(outputDir);
            Files.createDirectories(outDir);
            String pdfPath = outDir.resolve("book_" + bookId + ".pdf").toString();
            boolean ok = htmlToPdf(htmlPath, pdfPath);
            if (ok) {
                log.info("[知识库PDF导出完成] bookId={}, pdf={}", bookId, pdfPath);
                return java.util.concurrent.CompletableFuture.completedFuture(pdfPath);
            }
        } catch (Exception e) {
            log.error("[知识库PDF导出失败] bookId={}", bookId, e);
        }
        return java.util.concurrent.CompletableFuture.completedFuture(null);
    }
}
