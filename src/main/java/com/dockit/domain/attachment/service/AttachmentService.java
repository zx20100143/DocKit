package com.dockit.domain.attachment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.attachment.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;

public interface AttachmentService extends IService<Attachment> {
    Attachment upload(Long memberId, Long bookId, Long docId, MultipartFile file);
    void delete(Long memberId, Long attachId, boolean isAdmin);
    IPage<Attachment> listByDoc(Long docId, int page, int size);
    IPage<Attachment> listByBook(Long bookId, int page, int size);
    IPage<Attachment> listAllEnriched(int page, int size);
}
