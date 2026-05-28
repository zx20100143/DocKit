package com.dockit.domain.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.comment.entity.Comment;
import com.dockit.domain.comment.mapper.CommentMapper;
import com.dockit.domain.comment.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Override
    public IPage<Comment> listByDoc(Long docId, int page, int size) {
        return this.page(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getDocumentId, docId)
                        .orderByAsc(Comment::getFloor));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment addComment(Long memberId, Long bookId, Long docId, String content, Long replyId, String authorName) {
        int floor = (int) this.count(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getDocumentId, docId)) + 1;
        Comment c = new Comment();
        c.setMemberId(memberId);
        c.setBookId(bookId);
        c.setDocumentId(docId);
        c.setContent(content);
        c.setParentId(replyId != null ? replyId : 0L);
        c.setFloor(floor);
        c.setAgreeCount(0);
        c.setAgainstCount(0);
        c.setAuthor(authorName);
        c.setCommentDate(java.time.LocalDateTime.now());
        this.save(c);
        return c;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long memberId, Long commentId, boolean isAdmin) {
        Comment c = this.getById(commentId);
        if (c == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (!isAdmin && !c.getMemberId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void vote(Long memberId, Long commentId, boolean agree) {
        Comment c = this.getById(commentId);
        if (c == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (agree) {
            c.setAgreeCount(c.getAgreeCount() + 1);
        } else {
            c.setAgainstCount(c.getAgainstCount() + 1);
        }
        this.updateById(c);
    }

    @Override
    public IPage<Comment> listAll(int page, int size) {
        return this.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Comment>()
                        .orderByDesc(Comment::getCommentDate));
    }
}
