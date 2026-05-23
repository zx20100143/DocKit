package com.dockit.domain.comment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.comment.entity.Comment;

public interface CommentService extends IService<Comment> {
    IPage<Comment> listByDoc(Long docId, int page, int size);
    Comment addComment(Long memberId, Long bookId, Long docId, String content, Long replyId, String authorName);
    void deleteComment(Long memberId, Long commentId, boolean isAdmin);
    void vote(Long memberId, Long commentId, boolean agree);
    IPage<Comment> listAll(int page, int size);
}
