package com.dockit.domain.document.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.mapper.BookMapper;
import com.dockit.domain.book.mapper.BookMemberMapper;
import com.dockit.domain.comment.entity.Comment;
import com.dockit.domain.comment.mapper.CommentMapper;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.entity.DocumentHistory;
import com.dockit.domain.document.mapper.DocumentHistoryMapper;
import com.dockit.domain.document.mapper.DocumentMapper;
import com.dockit.domain.document.service.DocumentService;
import com.dockit.domain.document.vo.DocumentTreeVO;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.infra.markdown.MarkdownService;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    private final BookMapper bookMapper;
    private final BookMemberMapper bookMemberMapper;
    private final DocumentHistoryMapper historyMapper;
    private final MarkdownService markdownService;
    private final CommentMapper commentMapper;
    private final MemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Document createDocument(Long memberId, Long bookId, Long parentId, String docName) {
        checkBookPermission(memberId, bookId, 2); // EDITOR 或以上
        Book book = bookMapper.selectById(bookId);
        if (book == null) throw new BusinessException(ResultCode.BOOK_NOT_FOUND);

        Document doc = new Document();
        doc.setBookId(bookId);
        doc.setParentId(parentId != null ? parentId : 0L);
        doc.setDocName(StringUtils.hasText(docName) ? docName : "未命名文档");
        doc.setIdentify(UUID.randomUUID().toString().replace("-", "").substring(0, 10));
        doc.setOrderSort(0);
        doc.setMarkdown("");
        doc.setContent("");
        doc.setRelease("");
        doc.setIsOpen(0); // 默认折叠，与 Go 版保持一致
        doc.setAuthorId(memberId);
        doc.setCreateTime(java.time.LocalDateTime.now());
        doc.setModifyTime(java.time.LocalDateTime.now());
        doc.setVersion(System.currentTimeMillis());
        this.save(doc);
        // 更新知识库文档数
        bookMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Book>()
                .eq(Book::getBookId, bookId).setSql("doc_count = doc_count + 1"));
        return doc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Document saveDocument(Long memberId, Long docId, String docName, String markdown,
                                 String content, String markdownTheme) {
        Document doc = this.getById(docId);
        if (doc == null) throw new BusinessException(ResultCode.NOT_FOUND);
        checkBookPermission(memberId, doc.getBookId(), 2);

        // 保存历史版本
        if (StringUtils.hasText(doc.getMarkdown())) {
            DocumentHistory h = new DocumentHistory();
            h.setDocumentId(docId);
            h.setMarkdown(doc.getMarkdown());
            h.setContent(doc.getContent());
            h.setOperatorId(memberId);
            h.setVersion(doc.getVersion());
            h.setModifyTime(java.time.LocalDateTime.now());
            // 设置操作人名称
            if (memberId != null) {
                Member operator = memberMapper.selectById(memberId);
                if (operator != null) {
                    h.setActionName(operator.getAccount());
                    h.setAction(operator.getAccount());
                }
            }
            historyMapper.insert(h);
        }

        if (StringUtils.hasText(docName)) doc.setDocName(docName);
        doc.setMarkdown(markdown != null ? markdown : "");
        // 对 HTML 内容进行净化，防止 XSS 攻击
        String safeContent = sanitizeHtml(content);
        doc.setContent(safeContent);
        if (StringUtils.hasText(markdownTheme)) doc.setMarkdownTheme(markdownTheme);
        doc.setAuthorId(memberId);
        doc.setModifyAt(memberId != null ? memberId.intValue() : 0);
        doc.setModifyTime(java.time.LocalDateTime.now());
        doc.setVersion(System.currentTimeMillis());
        this.updateById(doc);
        return doc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long memberId, Long docId, Long bookId) {
        Document doc = this.getById(docId);
        if (doc == null || !doc.getBookId().equals(bookId)) throw new BusinessException(ResultCode.NOT_FOUND);
        checkBookPermission(memberId, bookId, 2);
        // 递归删除子文档
        deleteRecursive(memberId, docId, bookId);
    }

    private void deleteRecursive(Long memberId, Long docId, Long bookId) {
        List<Document> children = this.list(new LambdaQueryWrapper<Document>()
                .eq(Document::getBookId, bookId).eq(Document::getParentId, docId));
        for (Document child : children) {
            deleteRecursive(memberId, child.getId(), bookId);
        }
        this.removeById(docId);
        historyMapper.delete(new LambdaQueryWrapper<DocumentHistory>()
                .eq(DocumentHistory::getDocumentId, docId));
        commentMapper.delete(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getDocumentId, docId));
        bookMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Book>()
                .eq(Book::getBookId, bookId).setSql("doc_count = doc_count - 1"));
    }

    @Override
    public Document getContent(Long docId) {
        Document doc = this.getById(docId);
        if (doc == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return doc;
    }

    @Override
    public List<DocumentTreeVO> getDocumentTree(Long bookId) {
        List<Document> docs = baseMapper.findByBookId(bookId);
        return buildTree(docs, 0L);
    }

    private List<DocumentTreeVO> buildTree(List<Document> all, Long parentId) {
        List<DocumentTreeVO> list = new ArrayList<>();
        for (Document d : all) {
            if (Objects.equals(d.getParentId(), parentId)) {
                DocumentTreeVO vo = new DocumentTreeVO();
                vo.setId(d.getId());
                vo.setDocName(d.getDocName());
                vo.setIdentify(d.getIdentify());
                vo.setParentId(d.getParentId());
                vo.setOrderSort(d.getOrderSort());
                vo.setIsOpen(d.getIsOpen());
                vo.setChildren(buildTree(all, d.getId()));
                list.add(vo);
            }
        }
        list.sort(Comparator.comparing(DocumentTreeVO::getOrderSort));
        return list;
    }

    @Override
    public IPage<Document> search(Long bookId, String keyword, int page, int size) {
        return this.page(new Page<>(page, size), new LambdaQueryWrapper<Document>()
                .eq(Document::getBookId, bookId)
                .and(w -> w.like(Document::getDocName, keyword)
                        .or().like(Document::getMarkdown, keyword)));
    }

    @Override
    public IPage<DocumentHistory> getHistory(Long docId, int page, int size) {
        return historyMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<DocumentHistory>()
                        .eq(DocumentHistory::getDocumentId, docId)
                        .orderByDesc(DocumentHistory::getHistoryId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollback(Long memberId, Long docId, Long historyId) {
        DocumentHistory h = historyMapper.selectById(historyId);
        if (h == null || !h.getDocumentId().equals(docId)) throw new BusinessException(ResultCode.NOT_FOUND);
        Document doc = this.getById(docId);
        if (doc == null) throw new BusinessException(ResultCode.NOT_FOUND);
        checkBookPermission(memberId, doc.getBookId(), 2);
        saveDocument(memberId, docId, null, h.getMarkdown(), h.getContent(), null);
    }

    @Override
    @Async("documentReleaseExecutor")
    public void releaseDocument(Long docId) {
        Document doc = this.getById(docId);
        if (doc != null && StringUtils.hasText(doc.getMarkdown())) {
            doc.setRelease(markdownService.render(doc.getMarkdown()));
            doc.setModifyTime(java.time.LocalDateTime.now());
            doc.setVersion(System.currentTimeMillis());
            this.updateById(doc);
        }
    }

    @Override
    public Document findByBookAndIdentify(Long bookId, String identify) {
        return baseMapper.findByBookIdAndIdentify(bookId, identify);
    }

    @Override
    public void incrementViewCount(Long docId) {
        baseMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Document>()
                .eq(Document::getDocumentId, docId).setSql("view_count = view_count + 1"));
    }

    @Override
    public List<Document> searchInBook(Long bookId, String keyword) {
        return this.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Document>()
                .eq(Document::getBookId, bookId)
                .and(w -> w.like(Document::getDocumentName, keyword)
                        .or().like(Document::getMarkdown, keyword))
                .select(Document::getDocumentId, Document::getDocumentName, Document::getIdentify)
                .last("LIMIT 20"));
    }

    private void checkBookPermission(Long memberId, Long bookId, int maxRole) {
        Integer role = bookMemberMapper.findRole(bookId, memberId);
        if (role == null || role > maxRole) {
            throw new BusinessException(ResultCode.BOOK_ACCESS_DENIED);
        }
    }

    /**
     * 对富文本 HTML 内容进行净化，去除 script、on* 事件等危险元素，防止 XSS
     */
    private String sanitizeHtml(String html) {
        if (html == null || html.isEmpty()) return "";
        Safelist safelist = Safelist.relaxed()
                .addTags("figure", "figcaption", "video", "audio", "source",
                         "mark", "del", "ins", "abbr", "details", "summary",
                         "caption", "col", "colgroup", "tfoot")
                .addAttributes(":all", "class", "style", "id", "align", "data-lang")
                .addAttributes("a", "target", "rel")
                .addAttributes("img", "width", "height", "loading")
                .addAttributes("video", "controls", "width", "height")
                .addAttributes("audio", "controls")
                .addAttributes("source", "src", "type")
                .addAttributes("col", "span", "width")
                .addAttributes("colgroup", "span")
                .preserveRelativeLinks(true);
        return Jsoup.clean(html, "", safelist,
                new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false));
    }
}
