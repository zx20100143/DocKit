package com.dockit.domain.document.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.common.result.R;
import com.dockit.domain.attachment.entity.Attachment;
import com.dockit.domain.attachment.service.AttachmentService;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.entity.DocumentHistory;
import com.dockit.domain.document.service.DocumentService;
import com.dockit.domain.document.vo.DocumentTreeVO;
import com.dockit.domain.member.service.MemberService;
import com.dockit.infra.markdown.MarkdownService;
import com.dockit.infra.storage.FileStorageService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.dockit.config.DocKitProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 文档控制器 - 对应 Go DocumentController
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class DocumentController {

    private final BookService bookService;
    private final DocumentService documentService;
    private final MemberService memberService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;
    private final AttachmentService attachmentService;
    private final DocKitProperties minDocProperties;
    private final MarkdownService markdownService;

    /** GET /books/{identify} - 知识库首页（显示第一篇文档） */
    @GetMapping("/books/{identify}")
    public String bookIndex(@PathVariable String identify,
                            @AuthenticationPrincipal DocKitUserDetails userDetails,
                            Model model, HttpServletRequest request) {
        return loadBookPage(identify, null, userDetails, model, request);
    }

    /** GET /books/{identify}/{docIdentify} - 查看文档 */
    @GetMapping("/books/{identify}/{docIdentify}")
    public String viewDoc(@PathVariable String identify,
                          @PathVariable String docIdentify,
                          @RequestParam(required = false) String format,
                          @AuthenticationPrincipal DocKitUserDetails userDetails,
                          Model model, HttpServletRequest request,
                          jakarta.servlet.http.HttpServletResponse response) throws Exception {
        if ("json".equals(format)) {
            Book book = bookService.getByIdentify(identify);
            Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
            Integer role = memberId != null ? bookService.getMemberRole(memberId, identify) : null;
            if (book.getPrivatelyOwned() == 1 && role == null) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"errcode\":403,\"message\":\"无权限\"}");
                return null;
            }
            Document doc = documentService.findByBookAndIdentify(book.getId(), docIdentify);
            if (doc != null) documentService.incrementViewCount(doc.getId());
            // 计算上下篇
            List<DocumentTreeVO> tree = documentService.getDocumentTree(book.getId());
            List<DocumentTreeVO> flat = new java.util.ArrayList<>();
            flattenTree(tree, flat);
            String prevPath = "", nextPath = "";
            if (doc != null) {
                for (int i = 0; i < flat.size(); i++) {
                    if (doc.getIdentify().equals(flat.get(i).getIdentify())) {
                        if (i > 0) prevPath = flat.get(i-1).getIdentify();
                        if (i < flat.size()-1) nextPath = flat.get(i+1).getIdentify();
                        break;
                    }
                }
            }
            String body = doc != null ? (doc.getRelease() != null ? doc.getRelease() : (doc.getContent() != null ? doc.getContent() : "")) : "";
            String prevLink2 = prevPath.isEmpty() ? "无" : "<a href='/books/" + identify + "/" + prevPath + "'>" + getPrevNextName(flat, prevPath) + "</a>";
            String nextLink2 = nextPath.isEmpty() ? "无" : "<a href='/books/" + identify + "/" + nextPath + "'>" + getPrevNextName(flat, nextPath) + "</a>";
            String wikiBottom2 = doc != null ? buildWikiBottom(doc) : "";
            body = wikiBottom2 + "<div class='wiki-bottom-left'>上一篇：" + prevLink2 + "<br/>下一篇：" + nextLink2 + "<br/></div>" + markdownService.removeUnsafeTags(body);
            String docName = doc != null ? doc.getDocName() : "";
            int viewCount = doc != null && doc.getViewCount() != null ? doc.getViewCount() : 0;
            long docId2 = doc != null && doc.getId() != null ? doc.getId() : 0;
            long bookId2 = book.getId() != null ? book.getId() : 0;
            String commentStatus = book.getCommentStatus() != null ? book.getCommentStatus() : "closed";
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"errcode\":0,\"data\":{\"body\":" + escapeJson(body) + ",\"docName\":" + escapeJson(docName) + ",\"doc_title\":" + escapeJson(docName) + ",\"view_count\":" + viewCount + ",\"doc_id\":" + docId2 + ",\"book_id\":" + bookId2 + ",\"comment_status\":" + escapeJson(commentStatus) + "}}");
            return null;
        }
        return loadBookPage(identify, docIdentify, userDetails, model, request);
    }

    private String getPrevNextName(List<DocumentTreeVO> flat, String identify) {
        for (DocumentTreeVO v : flat) { if (identify.equals(v.getIdentify())) return v.getDocName(); }
        return "";
    }

    private String escapeJson(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }

    private String loadBookPage(String identify, String docIdentify,
                                DocKitUserDetails userDetails, Model model,
                                HttpServletRequest request) {
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        Integer role = memberId != null ? bookService.getMemberRole(memberId, identify) : null;

        // 私密知识库需验证权限
        if (book.getPrivatelyOwned() == 1 && role == null) {
            // 检查书籍访问密码
            if (book.getBookPassword() != null && !book.getBookPassword().isEmpty()) {
                String sessionPwd = (String) request.getSession().getAttribute("book_pwd_" + identify);
                if (book.getBookPassword().equals(sessionPwd)) {
                    // session 中有正确密码，允许访问
                } else {
                    // 需要输入密码
                    model.addAttribute("identify", identify);
                    return "document/password";
                }
            } else {
                // 无密码，需登录或报403
                return userDetails == null ? "redirect:/login" : "redirect:/error/403";
            }
        }

        List<DocumentTreeVO> tree = documentService.getDocumentTree(book.getId());

        Document doc = null;
        if (docIdentify != null) {
            doc = documentService.findByBookAndIdentify(book.getId(), docIdentify);
            if (doc != null) documentService.incrementViewCount(doc.getId());
        }
        if (doc == null && !tree.isEmpty()) {
            // 展示第一篇文档
            doc = documentService.getById(tree.get(0).getId());
        }

        // 计算上一篇/下一篇
        List<DocumentTreeVO> flat = new java.util.ArrayList<>();
        flattenTree(tree, flat);
        String prevName = "", prevPath = "", nextName = "", nextPath = "";
        if (doc != null) {
            String currentIdentify = doc.getIdentify();
            for (int i = 0; i < flat.size(); i++) {
                if (currentIdentify.equals(flat.get(i).getIdentify())) {
                    if (i > 0) { prevName = flat.get(i-1).getDocName(); prevPath = flat.get(i-1).getIdentify(); }
                    if (i < flat.size()-1) { nextName = flat.get(i+1).getDocName(); nextPath = flat.get(i+1).getIdentify(); }
                    break;
                }
            }
        }

        String rawContent = doc != null ? (doc.getRelease() != null ? doc.getRelease() : (doc.getContent() != null ? doc.getContent() : "")) : null;
        String fullContent = null;
        if (rawContent != null) {
            String prevLink = prevPath.isEmpty() ? "无" : "<a href='/books/" + identify + "/" + prevPath + "'>" + prevName + "</a>";
            String nextLink = nextPath.isEmpty() ? "无" : "<a href='/books/" + identify + "/" + nextPath + "'>" + nextName + "</a>";
            String wikiBottom = buildWikiBottom(doc);
            fullContent = wikiBottom + "<div class='wiki-bottom-left'>上一篇：" + prevLink + "<br/>下一篇：" + nextLink + "<br/></div>" + markdownService.removeUnsafeTags(rawContent);
        }

        model.addAttribute("book", book);
        model.addAttribute("tree", tree);
        model.addAttribute("doc", doc);
        model.addAttribute("content", fullContent);
        model.addAttribute("role", role);
        model.addAttribute("canEdit", role != null && role <= 2);
        model.addAttribute("commentStatus", book.getCommentStatus() != null ? book.getCommentStatus() : "closed");
        return "document/index";
    }

    /** POST /books/{identify}/check-password - 验证书籍访问密码（对应 Go CheckPassword） */
    @PostMapping("/books/{identify}/check-password")
    @ResponseBody
    public R<?> checkPassword(@PathVariable String identify,
                              @RequestParam String bPassword,
                              HttpServletRequest request) {
        Book book = bookService.getByIdentify(identify);
        if (book == null) {
            return R.fail("书籍不存在");
        }
        if (book.getBookPassword() == null || book.getBookPassword().isEmpty()) {
            return R.ok();
        }
        if (book.getBookPassword().equals(bPassword)) {
            request.getSession().setAttribute("book_pwd_" + identify, bPassword);
            return R.ok();
        }
        return R.fail("访问密码错误");
    }

    private String buildWikiBottom(Document doc) {
        if (doc == null) return "";
        String authorName = "";
        if (doc.getMemberId() != null && doc.getMemberId() > 0) {
            var member = memberService.getById(doc.getMemberId());
            if (member != null) authorName = member.getAccount() != null ? member.getAccount() : "";
        }
        String createTime = doc.getCreateTime() != null ? doc.getCreateTime().toString().replace('T', ' ').substring(0, 16) : "";
        String modifyTime = doc.getModifyTime() != null ? doc.getModifyTime().toString().replace('T', ' ').substring(0, 16) : "";
        return "<div class='whole-article-wrap'><div class='wiki-bottom'>作者：" + authorName
                + " &nbsp;创建时间：" + createTime + "<br> &nbsp;更新时间：" + modifyTime + "<br></div></div>";
    }

    private void flattenTree(List<DocumentTreeVO> nodes, List<DocumentTreeVO> flat) {
        for (DocumentTreeVO n : nodes) {
            flat.add(n);
            if (n.getChildren() != null && !n.getChildren().isEmpty()) {
                flattenTree(n.getChildren(), flat);
            }
        }
    }

    /** GET /books/{identify}/edit 和 /api/{identify}/edit/ - 文档编辑器（兼容 Go 版路由） */
    @GetMapping({"/books/{identify}/edit", "/api/{identify}/edit/"})
    public String editPage(@PathVariable String identify,
                           @RequestParam(required = false) Long id,
                           @AuthenticationPrincipal DocKitUserDetails userDetails,
                           Model model) {
        if (userDetails == null) return "redirect:/login";
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 2) return "redirect:/error/403";

        Document doc = id != null ? documentService.getById(id) : null;
        // 文档树 JSON 传给前端（与 Go 版 window.documentCategory 一致）
        List<DocumentTreeVO> tree = documentService.getDocumentTree(book.getId());
        String documentJson = "[]";
        try { documentJson = objectMapper.writeValueAsString(flattenTree2(tree)); } catch (Exception ignored) {}
        model.addAttribute("book", book);
        model.addAttribute("doc", doc);
        model.addAttribute("role", role);
        model.addAttribute("documentJson", documentJson);
        model.addAttribute("editor", book.getEditor() != null ? book.getEditor() : "markdown");
        return "document/edit";
    }

    /** 将树形结构展平为 jstree 格式的节点列表 */
    private List<Map<String, Object>> flattenTree2(List<DocumentTreeVO> tree) {
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        flattenForJstree(tree, result);
        return result;
    }

    private void flattenForJstree(List<DocumentTreeVO> nodes, List<Map<String, Object>> result) {
        if (nodes == null) return;
        for (DocumentTreeVO node : nodes) {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", node.getId());
            item.put("parent", node.getParentId() == null || node.getParentId() == 0 ? "#" : String.valueOf(node.getParentId()));
            item.put("text", node.getDocName());
            item.put("identify", node.getIdentify());
            item.put("version", 0);
            Map<String, Object> state = new java.util.LinkedHashMap<>();
            state.put("opened", node.getIsOpen() != null && node.getIsOpen() == 1);
            item.put("state", state);
            Map<String, Object> aAttr = new java.util.LinkedHashMap<>();
            aAttr.put("is_open", node.getIsOpen() != null && node.getIsOpen() == 1);
            aAttr.put("disabled", node.getIsOpen() != null && node.getIsOpen() == 2);
            item.put("a_attr", aAttr);
            result.add(item);
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                flattenForJstree(node.getChildren(), result);
            }
        }
    }

    /** POST /books/{identify}/edit - 保存文档 */
    @PostMapping("/books/{identify}/edit")
    @ResponseBody
    public R<Document> saveDoc(@PathVariable String identify,
                               @AuthenticationPrincipal DocKitUserDetails userDetails,
                               @RequestParam(required = false) Long id,
                               @RequestParam(required = false) String docName,
                               @RequestParam(required = false) String markdown,
                               @RequestParam(required = false) String content,
                               @RequestParam(required = false) String markdownTheme) {
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails.getMember().getId();
        Integer role = bookService.getMemberRole(memberId, identify);
        if (role == null || role > 2) return R.fail("无权限");

        Document doc;
        if (id == null || id == 0) {
            doc = documentService.createDocument(memberId, book.getId(), 0L, docName);
            doc = documentService.saveDocument(memberId, doc.getId(), docName, markdown, content, markdownTheme);
        } else {
            doc = documentService.saveDocument(memberId, id, docName, markdown, content, markdownTheme);
        }
        // 自动发布
        documentService.releaseDocument(doc.getId());
        return R.ok(doc);
    }

    /** POST /books/{identify}/create - 创建文档节点 */
    @PostMapping("/books/{identify}/create")
    @ResponseBody
    public R<Document> createDoc(@PathVariable String identify,
                                 @AuthenticationPrincipal DocKitUserDetails userDetails,
                                 @RequestParam(value = "parent_id", required = false) Long parentId,
                                 @RequestParam(value = "doc_name", required = false) String docName) {
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails.getMember().getId();
        Integer role = bookService.getMemberRole(memberId, identify);
        if (role == null || role > 2) return R.fail("无权限");
        Document doc = documentService.createDocument(memberId, book.getId(), parentId, docName);
        return R.ok(doc);
    }

    /** POST /books/{identify}/delete - 删除文档 */
    @PostMapping("/books/{identify}/delete")
    @ResponseBody
    public R<Void> deleteDoc(@PathVariable String identify,
                             @AuthenticationPrincipal DocKitUserDetails userDetails,
                             @RequestParam(value = "doc_id", required = false) Long docId) {
        Long id = docId;
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails.getMember().getId();
        Integer role = bookService.getMemberRole(memberId, identify);
        if (role == null || role > 2) return R.fail("无权限");
        documentService.deleteDocument(memberId, id, book.getId());
        return R.ok();
    }

    /** GET /books/{identify}/tree - 文档树（JSON） */
    @GetMapping("/books/{identify}/tree")
    @ResponseBody
    public R<List<DocumentTreeVO>> tree(@PathVariable String identify,
                                        @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        Integer role = memberId != null ? bookService.getMemberRole(memberId, identify) : null;
        if (book.getPrivatelyOwned() == 1 && role == null) return R.fail("无权限");
        return R.ok(documentService.getDocumentTree(book.getId()));
    }

    /** GET /books/{identify}/content/{docId} - 获取文档内容（JSON，用于AJAX加载） */
    @GetMapping("/books/{identify}/content/{docId}")
    @ResponseBody
    public R<Document> getDocContent(@PathVariable String identify,
                                     @PathVariable Long docId,
                                     @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Book book = bookService.getByIdentify(identify);
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        Integer role = memberId != null ? bookService.getMemberRole(memberId, identify) : null;
        if (book.getPrivatelyOwned() == 1 && role == null) return R.fail("无权限");
        Document doc = documentService.getById(docId);
        if (doc != null) documentService.incrementViewCount(doc.getId());
        return R.ok(doc);
    }

    /** POST /books/{identify}/sort - 文档排序 */
    @PostMapping("/books/{identify}/sort")
    @ResponseBody
    public R<Void> sort(@PathVariable String identify,
                        @AuthenticationPrincipal DocKitUserDetails userDetails,
                        @RequestBody Map<String, Object> body) {
        Long memberId = userDetails.getMember().getId();
        Integer role = bookService.getMemberRole(memberId, identify);
        if (role == null || role > 2) return R.fail("无权限");
        @SuppressWarnings("unchecked")
        List<Long> docIds = (List<Long>) body.get("docIds");
        @SuppressWarnings("unchecked")
        List<Long> parentIds = (List<Long>) body.get("parentIds");
        @SuppressWarnings("unchecked")
        List<Integer> sorts = (List<Integer>) body.get("sorts");
        bookService.sortDocuments(identify, docIds, parentIds, sorts);
        return R.ok();
    }

    /** GET /books/{identify}/history - 历史版本 */
    @GetMapping("/books/{identify}/history")
    @ResponseBody
    public R<IPage<DocumentHistory>> history(@PathVariable String identify,
                                              @RequestParam Long id,
                                              @RequestParam(defaultValue = "1") int page,
                                              @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 2) return R.fail("无权限");
        return R.ok(documentService.getHistory(id, page, 20));
    }

    /** POST /books/{identify}/rollback - 回滚版本 */
    @PostMapping("/books/{identify}/rollback")
    @ResponseBody
    public R<Void> rollback(@PathVariable String identify,
                            @RequestParam Long docId,
                            @RequestParam Long historyId,
                            @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Long memberId = userDetails.getMember().getId();
        Integer role = bookService.getMemberRole(memberId, identify);
        if (role == null || role > 2) return R.fail("无权限");
        documentService.rollback(memberId, docId, historyId);
        return R.ok();
    }

    /** POST /books/{identify}/upload - 文件上传 */
    @PostMapping("/books/{identify}/upload")
    @ResponseBody
    public R<String> upload(@PathVariable String identify,
                            @RequestParam MultipartFile file,
                            @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 2) return R.fail("无权限");
        try {
            Book book = bookService.getByIdentify(identify);
            String path = fileStorageService.saveAttachment(file, book.getId());
            return R.ok(path);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** GET /attach_files/{key}/{attachId} - 下载文档附件 */
    @GetMapping("/attach_files/{key}/{attachId}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable String key,
                                                        @PathVariable Long attachId,
                                                        @AuthenticationPrincipal DocKitUserDetails userDetails) {
        try {
            Book book = bookService.getByIdentify(key);
            if (book == null) return ResponseEntity.notFound().build();
            // 私密知识库需权限
            if (book.getPrivatelyOwned() == 1) {
                if (userDetails == null) return ResponseEntity.status(403).build();
                Integer role = bookService.getMemberRole(userDetails.getMember().getId(), key);
                if (role == null) return ResponseEntity.status(403).build();
            }
            Attachment attachment = attachmentService.getById(attachId);
            if (attachment == null || !book.getId().equals(attachment.getBookId())) {
                return ResponseEntity.notFound().build();
            }
            // 文件路径
            String filePath = attachment.getFilePath();
            File file;
            if (filePath.startsWith("/uploads/") || filePath.startsWith("uploads/")) {
                String relative = filePath.startsWith("/") ? filePath.substring(1) : filePath;
                file = new File(minDocProperties.getUpload().getSavePath(), relative.substring("uploads/".length()));
                if (!file.exists()) {
                    // 直接用 httpPath 尝试
                    file = new File(filePath);
                }
            } else {
                file = new File(filePath);
            }
            if (!file.exists()) return ResponseEntity.notFound().build();
            Resource resource = new FileSystemResource(file);
            String encodedName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
        } catch (Exception e) {
            log.error("下载附件失败", e);
            return ResponseEntity.status(500).build();
        }
    }

    /** POST /api/attach/remove/ - 从文档编辑器删除附件 */
    @PostMapping("/api/attach/remove/")
    @ResponseBody
    public R<Void> removeAttachment(@RequestParam Long attachId,
                                     @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail("请先登录");
        try {
            boolean isAdmin = userDetails.getMember().getRole() != null && userDetails.getMember().getRole() <= 1;
            attachmentService.delete(userDetails.getMember().getId(), attachId, isAdmin);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** GET /books/{identify}/search - 知识库内搜索 */
    @GetMapping("/books/{identify}/search")
    @ResponseBody
    public R<List<Document>> searchInBook(@PathVariable String identify,
                                           @RequestParam String keyword,
                                           @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Book book = bookService.getByIdentify(identify);
        if (book == null) return R.fail("知识库不存在");
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        Integer role = memberId != null ? bookService.getMemberRole(memberId, identify) : null;
        if (book.getPrivatelyOwned() == 1 && role == null) return R.fail("无权限");
        List<Document> docs = documentService.searchInBook(book.getId(), keyword);
        return R.ok(docs);
    }
}
