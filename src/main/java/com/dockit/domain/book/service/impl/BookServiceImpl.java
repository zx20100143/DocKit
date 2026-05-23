package com.dockit.domain.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.constant.DocKitConst;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.entity.BookMember;
import com.dockit.domain.book.mapper.BookMapper;
import com.dockit.domain.book.mapper.BookMemberMapper;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.attachment.entity.Attachment;
import com.dockit.domain.attachment.mapper.AttachmentMapper;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.mapper.DocumentMapper;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.domain.team.entity.TeamBook;
import com.dockit.domain.team.mapper.TeamBookMapper;
import com.dockit.domain.comment.entity.Comment;
import com.dockit.domain.comment.mapper.CommentMapper;
import com.dockit.domain.template.entity.MdTemplate;
import com.dockit.domain.template.mapper.TemplateMapper;
import com.dockit.infra.markdown.MarkdownService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private final BookMemberMapper bookMemberMapper;
    private final DocumentMapper documentMapper;
    private final MemberMapper memberMapper;
    private final MarkdownService markdownService;
    private final AttachmentMapper attachmentMapper;
    private final TeamBookMapper teamBookMapper;
    private final TemplateMapper templateMapper;
    private final CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book createBook(Long memberId, String bookName, String identify,
                           String description, String editor, Integer privatelyOwned, Integer itemId) {
        if (!StringUtils.hasText(identify)) {
            identify = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        }
        if (this.count(new LambdaQueryWrapper<Book>().eq(Book::getIdentify, identify)) > 0) {
            throw new BusinessException(ResultCode.BOOK_IDENTIFY_EXISTS);
        }
        Book book = new Book();
        book.setBookName(bookName);
        book.setIdentify(identify);
        book.setOwnerId(memberId);
        book.setDescription(description != null ? description : "");
        book.setEditor(editor != null ? editor : "markdown");
        book.setPrivatelyOwned(privatelyOwned != null ? privatelyOwned : 0);
        book.setTheme("default");
        book.setCommentStatus("open");
        book.setDocCount(0);
        if (itemId != null && itemId > 0) book.setItemId(itemId);
        book.setVersion(System.currentTimeMillis());
        this.save(book);

        // 创建者自动加入知识库（角色=创建者）
        BookMember bm = new BookMember();
        bm.setBookId(book.getId());
        bm.setMemberId(memberId);
        bm.setRoleId(DocKitConst.BOOK_ROLE_FOUNDER);
        bookMemberMapper.insert(bm);

        // 自动创建默认空白文档
        Document blankDoc = new Document();
        blankDoc.setBookId(book.getId());
        blankDoc.setParentId(0L);
        blankDoc.setDocName("空白文档");
        blankDoc.setIdentify(identify + "-" + Long.toString(System.currentTimeMillis(), 36));
        blankDoc.setOrderSort(0);
        blankDoc.setMarkdown("");
        blankDoc.setContent("");
        blankDoc.setRelease("");
        blankDoc.setIsOpen(0);
        blankDoc.setAuthorId(memberId);
        blankDoc.setCreateTime(LocalDateTime.now());
        blankDoc.setModifyTime(LocalDateTime.now());
        blankDoc.setVersion(System.currentTimeMillis());
        documentMapper.insert(blankDoc);
        this.baseMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Book>()
                .eq(Book::getBookId, book.getId().intValue()).setSql("doc_count = doc_count + 1"));

        return book;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "book:detail", key = "#identify")
    public void updateBook(Long memberId, String identify, Book updateData) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        if (StringUtils.hasText(updateData.getBookName())) book.setBookName(updateData.getBookName());
        if (StringUtils.hasText(updateData.getDescription())) book.setDescription(updateData.getDescription());
        if (updateData.getPrivatelyOwned() != null) book.setPrivatelyOwned(updateData.getPrivatelyOwned());
        if (StringUtils.hasText(updateData.getCommentStatus())) book.setCommentStatus(updateData.getCommentStatus());
        if (StringUtils.hasText(updateData.getTheme())) book.setTheme(updateData.getTheme());
        if (StringUtils.hasText(updateData.getEditor())) book.setEditor(updateData.getEditor());
        if (updateData.getAutoRelease() != null) book.setAutoRelease(updateData.getAutoRelease());
        if (updateData.getAutoSave() != null) book.setAutoSave(updateData.getAutoSave());
        if (updateData.getHistoryCount() != null) book.setHistoryCount(updateData.getHistoryCount());
        if (StringUtils.hasText(updateData.getLabel())) book.setLabel(updateData.getLabel());
        if (updateData.getIsDownload() != null) book.setIsDownload(updateData.getIsDownload());
        if (updateData.getIsEnableShare() != null) book.setIsEnableShare(updateData.getIsEnableShare());
        if (updateData.getIsUseFirstDocument() != null) book.setIsUseFirstDocument(updateData.getIsUseFirstDocument());
        if (StringUtils.hasText(updateData.getPublisher())) book.setPublisher(updateData.getPublisher());
        if (updateData.getPrintState() != null) book.setPrintState(updateData.getPrintState());
        if (updateData.getItemId() != null) book.setItemId(updateData.getItemId());
        if (updateData.getBookPassword() != null) book.setBookPassword(updateData.getBookPassword());
        book.setVersion(System.currentTimeMillis());
        this.updateById(book);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "book:detail", key = "#identify")
    public void deleteBook(Long memberId, String identify) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_FOUNDER);
        Long bookId = book.getId();
        // 级联物理删除（与 Go 版 ThoroughDeleteBook 对齐）
        // 1. 删除附件
        attachmentMapper.delete(new LambdaQueryWrapper<Attachment>().eq(Attachment::getBookId, bookId));
        // 2. 删除文档
        documentMapper.delete(new LambdaQueryWrapper<Document>().eq(Document::getBookId, bookId));
        // 3. 删除成员关系
        bookMemberMapper.delete(new LambdaQueryWrapper<BookMember>().eq(BookMember::getBookId, bookId));
        // 4. 删除团队关系
        teamBookMapper.delete(new LambdaQueryWrapper<TeamBook>().eq(TeamBook::getBookId, bookId));
        // 5. 删除模板
        templateMapper.delete(new LambdaQueryWrapper<MdTemplate>().eq(MdTemplate::getBookId, bookId));
        // 6. 删除评论
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getBookId, bookId));
        // 7. 物理删除知识库本身
        this.removeById(bookId);
    }

    @Override
    @Cacheable(value = "book:detail", key = "#identify")
    public Book getByIdentify(String identify) {
        Book book = this.getOne(new LambdaQueryWrapper<Book>().eq(Book::getIdentify, identify));
        if (book == null) throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        return book;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book copyBook(Long memberId, String identify) {
        Book origin = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_FOUNDER);
        Long originBookId = origin.getId();

        // 创建副本书籍
        Book newBook = new Book();
        newBook.setBookName(origin.getBookName() + "[副本]");
        String newIdentify = identify + "-" + Long.toString(System.currentTimeMillis(), 36);
        newBook.setIdentify(newIdentify);
        newBook.setOwnerId(memberId);
        newBook.setDescription(origin.getDescription());
        newBook.setEditor(origin.getEditor());
        newBook.setPrivatelyOwned(origin.getPrivatelyOwned());
        newBook.setTheme(origin.getTheme());
        newBook.setCommentStatus(origin.getCommentStatus());
        newBook.setHistoryCount(origin.getHistoryCount());
        newBook.setDocCount(0);
        newBook.setVersion(System.currentTimeMillis());
        this.save(newBook);

        // 为创建者建立创始人关系
        BookMember bm = new BookMember();
        bm.setBookId(newBook.getId());
        bm.setMemberId(memberId);
        bm.setRoleId(DocKitConst.BOOK_ROLE_FOUNDER);
        bookMemberMapper.insert(bm);

        // 递归复制文档树（仅顶层文档，递归展开子节点）
        List<Document> rootDocs = documentMapper.selectList(
                new LambdaQueryWrapper<Document>()
                        .eq(Document::getBookId, originBookId)
                        .eq(Document::getParentId, 0)
                        .orderByAsc(Document::getOrderSort));
        recursiveCopyDocuments(originBookId, newBook.getId(), rootDocs, 0L);

        return newBook;
    }

    private void recursiveCopyDocuments(Long originBookId, Long newBookId, List<Document> docs, Long newParentId) {
        if (docs == null || docs.isEmpty()) return;
        for (Document doc : docs) {
            Long oldDocId = doc.getId();
            doc.setDocumentId(null);
            doc.setBookId(newBookId);
            doc.setParentId(newParentId);
            doc.setVersion(System.currentTimeMillis());
            documentMapper.insert(doc);

            // 递归复制子文档
            List<Document> children = documentMapper.selectList(
                    new LambdaQueryWrapper<Document>()
                            .eq(Document::getBookId, originBookId)
                            .eq(Document::getParentId, oldDocId)
                            .orderByAsc(Document::getOrderSort));
            recursiveCopyDocuments(originBookId, newBookId, children, doc.getId());
        }
    }

    @Override
    public IPage<Book> listPublicBooks(int page, int size, String keyword, Long itemId) {
        LambdaQueryWrapper<Book> q = new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, 0)
                .eq(Book::getPrivatelyOwned, 0);
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(Book::getBookName, keyword).or().like(Book::getDescription, keyword));
        }
        if (itemId != null && itemId > 0) {
            q.eq(Book::getItemId, itemId);
        }
        q.orderByDesc(Book::getCreateTime);
        IPage<Book> result = this.page(new Page<>(page, size), q);
        enrichBookOwnerNames(result.getRecords());
        return result;
    }

    @Override
    public IPage<Book> listAllBooks(int page, int size, String keyword) {
        LambdaQueryWrapper<Book> q = new LambdaQueryWrapper<Book>().eq(Book::getStatus, 0);
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(Book::getBookName, keyword).or().like(Book::getDescription, keyword));
        }
        q.orderByDesc(Book::getCreateTime);
        IPage<Book> result = this.page(new Page<>(page, size), q);
        enrichBookOwnerNames(result.getRecords());
        return result;
    }

    @Override
    public IPage<Book> listBooksForHome(Long memberId, int page, int size, String keyword) {
        if (memberId == null) {
            return listPublicBooks(page, size, keyword, null);
        }
        // 查出登录用户参与的所有知识库 ID（包括自己创建的私有书）
        List<BookMember> bms = bookMemberMapper.selectList(
                new LambdaQueryWrapper<BookMember>().eq(BookMember::getMemberId, memberId));
        LambdaQueryWrapper<Book> q = new LambdaQueryWrapper<>();
        q.eq(Book::getStatus, 0);
        if (bms.isEmpty()) {
            q.eq(Book::getPrivatelyOwned, 0);
        } else {
            Set<Integer> myBookIds = bms.stream()
                    .map(bm -> bm.getBookId().intValue())
                    .collect(Collectors.toSet());
            // 公开书 OR 用户参与的书（含私有）
            q.and(w -> w.eq(Book::getPrivatelyOwned, 0).or().in(Book::getBookId, myBookIds));
        }
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(Book::getBookName, keyword).or().like(Book::getDescription, keyword));
        }
        q.orderByDesc(Book::getCreateTime);
        IPage<Book> result = this.page(new Page<>(page, size), q);
        enrichBookOwnerNames(result.getRecords());
        return result;
    }

    @Override
    public IPage<Book> listMyBooks(Long memberId, int page, int size) {
        // 查出我参与的所有知识库ID
        List<BookMember> bms = bookMemberMapper.selectList(
                new LambdaQueryWrapper<BookMember>().eq(BookMember::getMemberId, memberId));
        if (bms.isEmpty()) return new Page<>();
        Map<Long, Integer> bookRoleMap = bms.stream()
                .collect(Collectors.toMap(BookMember::getBookId, BookMember::getRoleId, (a, b) -> a));
        List<Long> bookIds = bms.stream().map(BookMember::getBookId).toList();
        IPage<Book> result = this.page(new Page<>(page, size),
                new LambdaQueryWrapper<Book>().eq(Book::getStatus, 0).in(Book::getBookId, bookIds).orderByDesc(Book::getCreateTime));
        enrichBookOwnerNames(result.getRecords());
        result.getRecords().forEach(b -> b.setRoleId(bookRoleMap.getOrDefault(b.getId(), 3)));
        return result;
    }

    /** 为书籍填充创建者账号等信息 */
    @Override
    public void enrichBook(Book book) {
        if (book == null) return;
        enrichBookOwnerNames(java.util.List.of(book));
    }

    /** 批量填充书籍的创建者账号 */
    private void enrichBookOwnerNames(List<Book> books) {
        if (books == null || books.isEmpty()) return;
        List<Long> ownerIds = books.stream().map(Book::getOwnerId).filter(id -> id != null).distinct().toList();
        if (ownerIds.isEmpty()) return;
        List<Member> owners = memberMapper.selectBatchIds(ownerIds);
        Map<Long, String> idToAccount = owners.stream()
                .collect(Collectors.toMap(Member::getId, Member::getAccount));
        books.forEach(b -> b.setCreateName(idToAccount.getOrDefault(b.getOwnerId(), "")));
    }

    @Override
    @Async("documentReleaseExecutor")
    public void releaseBook(Long memberId, String identify) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        List<Document> docs = documentMapper.findByBookId(book.getId());
        for (Document doc : docs) {
            if (StringUtils.hasText(doc.getMarkdown())) {
                doc.setRelease(markdownService.render(doc.getMarkdown()));
                doc.setVersion(System.currentTimeMillis());
                documentMapper.updateById(doc);
            }
        }
        log.info("[知识库发布完成] identify={}, docs={}", identify, docs.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMember(Long memberId, String identify, Long targetMemberId, Integer roleId) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        if (bookMemberMapper.findRole(book.getId(), targetMemberId) != null) {
            throw new BusinessException(ResultCode.BOOK_MEMBER_EXISTS);
        }
        BookMember bm = new BookMember();
        bm.setBookId(book.getId());
        bm.setMemberId(targetMemberId);
        bm.setRoleId(roleId != null ? roleId : DocKitConst.BOOK_ROLE_OBSERVER);
        bookMemberMapper.insert(bm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long memberId, String identify, Long targetMemberId) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        bookMemberMapper.delete(new LambdaQueryWrapper<BookMember>()
                .eq(BookMember::getBookId, book.getId())
                .eq(BookMember::getMemberId, targetMemberId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeMemberRole(Long memberId, String identify, Long targetMemberId, Integer roleId) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        BookMember bm = bookMemberMapper.selectOne(new LambdaQueryWrapper<BookMember>()
                .eq(BookMember::getBookId, book.getId())
                .eq(BookMember::getMemberId, targetMemberId));
        if (bm == null) throw new BusinessException(ResultCode.NOT_FOUND);
        bm.setRoleId(roleId);
        bookMemberMapper.updateById(bm);
    }

    @Override
    public List<BookMember> getMembers(String identify) {
        Book book = getByIdentify(identify);
        return bookMemberMapper.selectList(
                new LambdaQueryWrapper<BookMember>().eq(BookMember::getBookId, book.getId()));
    }

    @Override
    public Integer getMemberRole(Long memberId, String identify) {
        Book book = this.getOne(new LambdaQueryWrapper<Book>().eq(Book::getIdentify, identify));
        if (book == null) return null;
        return bookMemberMapper.findRole(book.getId(), memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sortDocuments(String identify, List<Long> docIds, List<Long> parentIds, List<Integer> sorts) {
        Book book = getByIdentify(identify);
        for (int i = 0; i < docIds.size(); i++) {
            Document doc = documentMapper.selectById(docIds.get(i));
            if (doc != null && doc.getBookId().equals(book.getId())) {
                doc.setParentId(parentIds.get(i));
                doc.setOrderSort(sorts.get(i));
                documentMapper.updateById(doc);
            }
        }
    }

    @Override
    @CacheEvict(value = "book:detail", key = "#identify")
    public void updateCover(Long memberId, String identify, String coverPath) {
        Book book = getAndCheckPermission(memberId, identify, DocKitConst.BOOK_ROLE_ADMIN);
        book.setCover(coverPath);
        this.updateById(book);
    }

    // ==================== 内部工具 ====================

    private Book getAndCheckPermission(Long memberId, String identify, int minRole) {
        Book book = getByIdentify(identify);
        Integer role = bookMemberMapper.findRole(book.getId(), memberId);
        if (role == null || role > minRole) {
            throw new BusinessException(ResultCode.BOOK_ACCESS_DENIED);
        }
        return book;
    }

    @Override
    public java.util.List<Book> listByItemset(Long itemsetId, Long memberId) {
        java.util.List<Book> allBooks = this.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Book>()
                .eq(Book::getItemId, itemsetId)
                .eq(Book::getStatus, 0)
                .orderByDesc(Book::getCreateTime));
        java.util.List<Book> books;
        if (memberId != null && memberId > 0) {
            // 已登录：公开知识库 + 用户有权限的私有知识库
            final Long uid = memberId;
            books = allBooks.stream().filter(b -> b.getPrivatelyOwned() == 0
                    || bookMemberMapper.findRole(b.getId(), uid) != null).collect(java.util.stream.Collectors.toList());
        } else {
            // 未登录：只显示公开知识库
            books = allBooks.stream().filter(b -> b.getPrivatelyOwned() == 0).collect(java.util.stream.Collectors.toList());
        }
        enrichBookOwnerNames(books);
        return books;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void transferBook(Long memberId, String identify, String targetAccount) {
        Book book = this.getOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Book>()
                .eq(Book::getIdentify, identify));
        if (book == null) throw new com.dockit.common.exception.BusinessException(com.dockit.common.result.ResultCode.NOT_FOUND);
        // 验证当前用户是创建者
        com.dockit.domain.member.entity.Member currentMember = memberMapper.selectById(memberId);
        if (currentMember == null) throw new com.dockit.common.exception.BusinessException(com.dockit.common.result.ResultCode.FORBIDDEN);
        // 查找目标用户
        com.dockit.domain.member.entity.Member target = memberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.dockit.domain.member.entity.Member>()
                        .eq(com.dockit.domain.member.entity.Member::getAccount, targetAccount));
        if (target == null) throw new com.dockit.common.exception.BusinessException("用户不存在");
        // 修改书的memberId
        book.setMemberId(target.getId().intValue());
        this.updateById(book);
        // 更新关系：原创建者变为管理员，新创建者升为创建者
        bookMemberMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<com.dockit.domain.book.entity.BookMember>()
                .eq(com.dockit.domain.book.entity.BookMember::getBookId, book.getId())
                .eq(com.dockit.domain.book.entity.BookMember::getMemberId, memberId)
                .set(com.dockit.domain.book.entity.BookMember::getRoleId, 1));
        // 目标用户已经是成员则升级，否则新增
        com.dockit.domain.book.entity.BookMember existing = bookMemberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.dockit.domain.book.entity.BookMember>()
                        .eq(com.dockit.domain.book.entity.BookMember::getBookId, book.getId())
                        .eq(com.dockit.domain.book.entity.BookMember::getMemberId, target.getId()));
        if (existing != null) {
            existing.setRoleId(0);
            bookMemberMapper.updateById(existing);
        } else {
            com.dockit.domain.book.entity.BookMember bm = new com.dockit.domain.book.entity.BookMember();
            bm.setBookId(book.getId());
            bm.setMemberId(target.getId());
            bm.setRoleId(0);
            bookMemberMapper.insert(bm);
        }
    }

    @Override
    public IPage<Book> listByLabel(String labelName, int page, int size, Long memberId) {
        LambdaQueryWrapper<Book> q = new LambdaQueryWrapper<Book>()
                .like(Book::getLabel, labelName)
                .eq(Book::getPrivatelyOwned, 0)
                .eq(Book::getStatus, 0)
                .orderByDesc(Book::getOrderIndex)
                .orderByDesc(Book::getBookId);
        IPage<Book> result = this.page(new Page<>(page, size), q);
        enrichBookOwnerNames(result.getRecords());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Book importBook(Long memberId, String bookName, String identify, String description,
                           Integer privatelyOwned, MultipartFile file) throws Exception {
        // 校验并生成标识
        if (!StringUtils.hasText(identify)) {
            identify = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        }
        if (this.count(new LambdaQueryWrapper<Book>().eq(Book::getIdentify, identify)) > 0) {
            throw new BusinessException(ResultCode.BOOK_IDENTIFY_EXISTS);
        }
        // 创建书籍
        Book book = new Book();
        book.setBookName(bookName);
        book.setIdentify(identify);
        book.setOwnerId(memberId);
        book.setDescription(description != null ? description : "");
        book.setEditor("markdown");
        book.setPrivatelyOwned(privatelyOwned != null ? privatelyOwned : 0);
        book.setTheme("default");
        book.setCommentStatus("open");
        book.setDocCount(0);
        book.setVersion(System.currentTimeMillis());
        this.save(book);

        // 创建者加入书籍（创始人角色）
        BookMember bm = new BookMember();
        bm.setBookId(book.getId());
        bm.setMemberId(memberId);
        bm.setRoleId(DocKitConst.BOOK_ROLE_FOUNDER);
        bookMemberMapper.insert(bm);

        // 后台异步导入 zip 文件中的 Markdown 文档
        importBookAsync(book.getId(), memberId, file.getBytes());

        return book;
    }

    @Async
    public void importBookAsync(Long bookId, Long memberId, byte[] zipBytes) {
        try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(
                new java.io.ByteArrayInputStream(zipBytes))) {
            java.util.zip.ZipEntry entry;
            int order = 0;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) { zis.closeEntry(); continue; }
                String name = entry.getName();
                // 只处理 .md 和 .markdown 文件
                if (!name.toLowerCase().endsWith(".md") && !name.toLowerCase().endsWith(".markdown")) {
                    zis.closeEntry(); continue;
                }
                // 读取文件内容
                byte[] buf = zis.readAllBytes();
                String markdown = new String(buf, java.nio.charset.StandardCharsets.UTF_8)
                        .replace("\uFEFF", ""); // 去 BOM
                // 文档名取文件名（无扩展名）
                String fname = new java.io.File(name).getName();
                String docName = fname.replaceAll("\\.(md|markdown)$", "");
                if (docName.isBlank()) docName = "未命名文档";
                // 生成 identify
                String docIdentify = name.replaceAll("[/\\\\]", "-")
                        .replaceAll("\\.(md|markdown)$", "")
                        .replaceAll("[^a-zA-Z0-9_\\-.]", "-")
                        .toLowerCase();
                if (docIdentify.isBlank() || !docIdentify.matches("[a-zA-Z].*")) {
                    docIdentify = "doc-" + docIdentify;
                }
                if (docIdentify.length() > 50) docIdentify = docIdentify.substring(0, 50);
                // 避免重复
                if (documentMapper.selectCount(new LambdaQueryWrapper<Document>()
                        .eq(Document::getBookId, bookId).eq(Document::getIdentify, docIdentify)) > 0) {
                    docIdentify = docIdentify + "-" + Long.toString(System.currentTimeMillis(), 36);
                }
                // 渲染 HTML
                String html = markdownService.render(markdown);

                Document doc = new Document();
                doc.setBookId(bookId);
                doc.setParentId(0L);
                doc.setDocName(docName);
                doc.setIdentify(docIdentify);
                doc.setOrderSort(order++);
                doc.setMarkdown(markdown);
                doc.setContent(html);
                doc.setRelease(html);
                doc.setIsOpen(0);
                doc.setAuthorId(memberId);
                doc.setCreateTime(LocalDateTime.now());
                doc.setModifyTime(LocalDateTime.now());
                doc.setVersion(System.currentTimeMillis());
                documentMapper.insert(doc);

                // 更新书籍文档数
                this.baseMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Book>()
                        .eq(Book::getBookId, bookId.intValue()).setSql("doc_count = doc_count + 1"));
                zis.closeEntry();
            }
            log.info("导入书籍 {} 完成", bookId);
        } catch (Exception e) {
            log.error("导入书籍 {} 失败", bookId, e);
        }
    }
}
