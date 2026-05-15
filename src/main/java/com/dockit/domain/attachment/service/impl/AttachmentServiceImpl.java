package com.dockit.domain.attachment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.attachment.entity.Attachment;
import com.dockit.domain.attachment.mapper.AttachmentMapper;
import com.dockit.domain.attachment.service.AttachmentService;
import com.dockit.domain.book.mapper.BookMapper;
import com.dockit.domain.blog.mapper.BlogMapper;
import com.dockit.infra.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {

    private final FileStorageService fileStorageService;
    private final BookMapper bookMapper;
    private final BlogMapper blogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Attachment upload(Long memberId, Long bookId, Long docId, MultipartFile file) {
        try {
            String path = fileStorageService.saveAttachment(file, bookId);
            Attachment att = new Attachment();
            att.setBookId(bookId);
            att.setDocumentId(docId != null ? docId : 0L);
            att.setUploaderId(memberId);
            att.setFileName(file.getOriginalFilename());
            att.setHttpPath(path);
            att.setFilePath(path);
            att.setFileSize(file.getSize());
            att.setFileExt(getExt(file.getOriginalFilename()));
            this.save(att);
            return att;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long memberId, Long attachId, boolean isAdmin) {
        Attachment att = this.getById(attachId);
        if (att == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (!isAdmin && !att.getUploaderId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        fileStorageService.deleteFile(att.getHttpPath());
        this.removeById(attachId);
    }

    @Override
    public IPage<Attachment> listByDoc(Long docId, int page, int size) {
        return this.page(new Page<>(page, size),
                new LambdaQueryWrapper<Attachment>().eq(Attachment::getDocumentId, docId));
    }

    @Override
    public IPage<Attachment> listByBook(Long bookId, int page, int size) {
        return this.page(new Page<>(page, size),
                new LambdaQueryWrapper<Attachment>().eq(Attachment::getBookId, bookId));
    }

    private String getExt(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "";
    }

    @Override
    public IPage<Attachment> listAllEnriched(int page, int size) {
        IPage<Attachment> result = this.page(new Page<>(page, size));
        enrichAttachments(result.getRecords());
        return result;
    }

    private void enrichAttachments(List<Attachment> list) {
        for (Attachment a : list) {
            // fileShortSize
            long bytes = a.getFileSize() != null ? a.getFileSize() : 0;
            a.setFileShortSize(formatBytes(bytes));
            // isExist
            String path = a.getFilePath();
            a.setIsExist(path != null && new File(path).exists());
            // bookName
            if (a.getBookId() != null && a.getBookId() > 0) {
                var book = bookMapper.selectById(a.getBookId());
                a.setBookName(book != null ? book.getBookName() : "[不存在]");
            } else if (a.getDocumentId() != null && a.getDocumentId() > 0) {
                var blog = blogMapper.selectById(a.getDocumentId());
                a.setBookName(blog != null ? blog.getBlogTitle() : "[文章不存在]");
            } else {
                a.setBookName("-");
            }
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
