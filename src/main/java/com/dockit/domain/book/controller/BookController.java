package com.dockit.domain.book.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.common.result.R;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.entity.BookMember;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.service.DocumentService;
import com.dockit.domain.itemset.entity.Itemset;
import com.dockit.domain.itemset.service.ItemsetService;
import com.dockit.domain.team.entity.Team;
import com.dockit.domain.team.entity.TeamBook;
import com.dockit.domain.team.service.TeamService;
import com.dockit.infra.storage.FileStorageService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识库管理控制器 - 对应 Go BookController
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final DocumentService documentService;
    private final FileStorageService fileStorageService;
    private final ItemsetService itemsetService;
    private final TeamService teamService;

    /** GET /book/list - 知识库列表（公开） */
    @GetMapping("/book/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "") String keyword,
                       Model model) {
        IPage<Book> books = bookService.listPublicBooks(page, 12, keyword, null);
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        return "book/list";
    }

    /** GET /book - 兼容 Go 版路径，重定向到 /book/mine */
    @GetMapping("/book")
    public String bookRedirect() {
        return "redirect:/book/mine";
    }

    /** GET /book/mine - 我的知识库 */
    @GetMapping("/book/mine")
    public String mine(@AuthenticationPrincipal DocKitUserDetails userDetails,
                       @RequestParam(defaultValue = "1") int page, Model model) {
        if (userDetails == null) return "redirect:/login";
        IPage<Book> books = bookService.listMyBooks(userDetails.getMember().getId(), page, 12);
        model.addAttribute("books", books);
        // 传入项目空间列表供模态框使用
        model.addAttribute("itemsets", itemsetService.list());
        return "book/mine";
    }

    /** GET /book/create - 新建知识库页面（后备独立页面，主入口为 /book/mine 内的模态框） */
    @GetMapping("/book/create")
    public String createPage() {
        return "book/create";
    }

    /** POST /book/create - 创建知识库（支持 AJAX JSON 响应和普通 form 提交） */
    @PostMapping("/book/create")
    @ResponseBody
    public R<Map<String, Object>> create(@AuthenticationPrincipal DocKitUserDetails userDetails,
                         @RequestParam String bookName,
                         @RequestParam(required = false) String identify,
                         @RequestParam(required = false) String description,
                         @RequestParam(defaultValue = "markdown") String editor,
                         @RequestParam(defaultValue = "0") Integer privatelyOwned,
                         @RequestParam(required = false) Integer itemId) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            Book book = bookService.createBook(userDetails.getMember().getId(),
                    bookName, identify, description, editor, privatelyOwned, itemId);
            Map<String, Object> data = new HashMap<>();
            data.put("book_id", book.getId());
            data.put("identify", book.getIdentify());
            return R.ok(data);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** GET /books/{identify}/dashboard - 知识库概要页 */
    @GetMapping("/books/{identify}/dashboard")
    public String dashboard(@PathVariable String identify,
                            @AuthenticationPrincipal DocKitUserDetails userDetails,
                            Model model) {
        if (userDetails == null) return "redirect:/login";
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 1) return "redirect:/error/403";
        bookService.enrichBook(book);
        // 实时统计文档数量，避免缓存导致 docCount 为 0
        long realDocCount = documentService.count(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Document>()
                        .eq(Document::getBookId, book.getId()));
        book.setDocCount((int) realDocCount);
        model.addAttribute("book", book);
        model.addAttribute("role", role);
        return "book/dashboard";
    }

    /** GET /books/{identify}/setting - 知识库设置 */
    @GetMapping("/books/{identify}/setting")
    public String setting(@PathVariable String identify,
                          @AuthenticationPrincipal DocKitUserDetails userDetails,
                          Model model) {
        if (userDetails == null) return "redirect:/login";
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 1) return "redirect:/error/403";
        model.addAttribute("book", book);
        model.addAttribute("role", role);
        // 传入当前项目空间
        if (book.getItemId() != null && book.getItemId() > 0) {
            Itemset itemset = itemsetService.getById(book.getItemId());
            model.addAttribute("currentItem", itemset);
        }
        return "book/setting";
    }

    /** POST /books/{identify}/setting - 更新知识库设置 */
    @PostMapping("/books/{identify}/setting")
    @ResponseBody
    public R<Void> settingUpdate(@PathVariable String identify,
                                 @AuthenticationPrincipal DocKitUserDetails userDetails,
                                 @RequestParam(required = false) String bookName,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String editor,
                                 @RequestParam(required = false) Integer privatelyOwned,
                                 @RequestParam(required = false) Integer autoRelease,
                                 @RequestParam(required = false) Integer isDownload,
                                 @RequestParam(required = false) String commentStatus,
                                 @RequestParam(required = false) Integer historyCount,
                                 @RequestParam(required = false) String publisher,
                                 @RequestParam(required = false) Integer isEnableShare,
                                 @RequestParam(required = false) Integer isUseFirstDocument,
                                 @RequestParam(required = false) Integer autoSave,
                                 @RequestParam(required = false) Integer printState,
                                 @RequestParam(required = false) Integer itemId,
                                 @RequestParam(required = false) String bookPassword) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            Book updateData = new Book();
            updateData.setBookName(bookName);
            updateData.setDescription(description);
            updateData.setEditor(editor);
            if (privatelyOwned != null) updateData.setPrivatelyOwned(privatelyOwned);
            if (autoRelease != null) updateData.setAutoRelease(autoRelease);
            if (isDownload != null) updateData.setIsDownload(isDownload);
            if (commentStatus != null) updateData.setCommentStatus(commentStatus);
            if (historyCount != null) updateData.setHistoryCount(historyCount);
            if (publisher != null) updateData.setPublisher(publisher);
            if (isEnableShare != null) updateData.setIsEnableShare(isEnableShare);
            if (isUseFirstDocument != null) updateData.setIsUseFirstDocument(isUseFirstDocument);
            if (autoSave != null) updateData.setAutoSave(autoSave);
            if (printState != null) updateData.setPrintState(printState);
            if (itemId != null) updateData.setItemId(itemId);
            if (bookPassword != null) updateData.setBookPassword(bookPassword);
            bookService.updateBook(userDetails.getMember().getId(), identify, updateData);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** POST /books/{identify}/release - 发布知识库 */
    @PostMapping("/books/{identify}/release")
    @ResponseBody
    public R<Void> release(@PathVariable String identify,
                           @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        bookService.releaseBook(userDetails.getMember().getId(), identify);
        return R.ok();
    }

    /** POST /books/{identify}/book_delete - 删除知识库 */
    @PostMapping("/books/{identify}/book_delete")
    @ResponseBody
    public R<Void> delete(@PathVariable String identify,
                          @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            bookService.deleteBook(userDetails.getMember().getId(), identify);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** POST /book/copy - 复制知识库（仅创始人可操作） */
    @PostMapping("/book/copy")
    @ResponseBody
    public R<Void> copy(@RequestParam String identify,
                        @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            bookService.copyBook(userDetails.getMember().getId(), identify);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** POST /book/import - 从 zip 文件导入知识库 */
    @PostMapping("/book/import")
    @ResponseBody
    public R<Map<String, Object>> importBook(
            @AuthenticationPrincipal DocKitUserDetails userDetails,
            @RequestParam("book_name") String bookName,
            @RequestParam(name = "identify", required = false) String identify,
            @RequestParam(name = "description", defaultValue = "") String description,
            @RequestParam(name = "privately_owned", defaultValue = "0") Integer privatelyOwned,
            @RequestParam("import-file") MultipartFile file) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        if (bookName == null || bookName.isBlank()) return R.fail("项目标题不能为空");
        if (file == null || file.isEmpty()) return R.fail("请选择要导入的文件");
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".zip")) return R.fail("只支持 zip 格式文件");
        try {
            Book book = bookService.importBook(userDetails.getMember().getId(), bookName, identify,
                    description, privatelyOwned, file);
            Map<String, Object> data = new HashMap<>();
            data.put("identify", book.getIdentify());
            return R.ok(data);
        } catch (Exception e) {
            log.error("导入项目失败", e);
            return R.fail(e.getMessage());
        }
    }

    /** GET /books/{identify}/teams - 知识库团队 */
    @GetMapping("/books/{identify}/teams")
    public String teams(@PathVariable String identify,
                        @AuthenticationPrincipal DocKitUserDetails userDetails,
                        Model model) {
        if (userDetails == null) return "redirect:/login";
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 1) return "redirect:/error/403";
        List<TeamBook> teamBooks = teamService.getBookTeams(book.getBookId().longValue());
        // 填充团队信息
        List<Map<String, Object>> teamList = teamBooks.stream().map(tb -> {
            Map<String, Object> m = new HashMap<>();
            Team t = teamService.getById(tb.getTeamId());
            m.put("teamRelationshipId", tb.getId());
            m.put("teamId", tb.getTeamId());
            m.put("teamName", t != null ? t.getTeamName() : "");
            m.put("memberCount", t != null ? teamService.getTeamMembers(t.getId()).size() : 0);
            m.put("createTime", tb.getCreateTime());
            return m;
        }).toList();
        model.addAttribute("book", book);
        model.addAttribute("role", role);
        model.addAttribute("teamList", teamList);
        return "book/teams";
    }

    /** GET /books/{identify}/teams/search - 搜索可添加的团队（AJAX select2） */
    @GetMapping("/books/{identify}/teams/search")
    @ResponseBody
    public R<Map<String, Object>> teamSearch(@PathVariable String identify,
                                              @RequestParam(defaultValue = "") String q) {
        Book book = bookService.getByIdentify(identify);
        List<Team> teams = teamService.findTeamsNotInBook(book.getBookId().longValue(), q, 10);
        List<Map<String, Object>> results = teams.stream().map(t -> {
            Map<String, Object> r = new HashMap<>();
            r.put("id", t.getId());
            r.put("text", t.getTeamName());
            return r;
        }).toList();
        Map<String, Object> data = new HashMap<>();
        data.put("results", results);
        return R.ok(data);
    }

    /** POST /books/{identify}/teams/add - 添加团队到知识库 */
    @PostMapping("/books/{identify}/teams/add")
    @ResponseBody
    public R<Map<String, Object>> teamAdd(@PathVariable String identify,
                                          @RequestParam Long teamId,
                                          @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role != 0) return R.fail("无权限");
        teamService.addTeamBook(userDetails.getMember().getId(), teamId, book.getBookId().longValue(), 1);
        // 返回新关联信息
        List<TeamBook> bts = teamService.getBookTeams(book.getBookId().longValue());
        TeamBook newTb = bts.stream().filter(tb -> tb.getTeamId().equals(teamId)).findFirst().orElse(null);
        Team t = teamService.getById(teamId);
        Map<String, Object> data = new HashMap<>();
        data.put("teamRelationshipId", newTb != null ? newTb.getId() : null);
        data.put("teamId", teamId);
        data.put("teamName", t != null ? t.getTeamName() : "");
        data.put("memberCount", t != null ? teamService.getTeamMembers(t.getId()).size() : 0);
        data.put("createTime", newTb != null ? newTb.getCreateTime() : null);
        return R.ok(data);
    }

    /** POST /books/{identify}/teams/delete - 移除知识库的团队 */
    @PostMapping("/books/{identify}/teams/delete")
    @ResponseBody
    public R<Void> teamDelete(@PathVariable String identify,
                               @RequestParam Long teamId,
                               @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        Book book = bookService.getByIdentify(identify);
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role != 0) return R.fail("无权限");
        teamService.removeTeamBook(userDetails.getMember().getId(), teamId, book.getBookId().longValue());
        return R.ok();
    }

    /** POST /books/{identify}/cover - 上传封面 */
    @PostMapping("/books/{identify}/cover")
    @ResponseBody
    public R<String> uploadCover(@PathVariable String identify,
                                 @RequestParam MultipartFile cover,
                                 @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            String path = fileStorageService.saveAttachment(cover, 0L);
            bookService.updateCover(userDetails.getMember().getId(), identify, path);
            return R.ok(path);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** POST /books/{identify}/privately_owned - 切换公开/私有 */
    @PostMapping("/books/{identify}/privately_owned")
    @ResponseBody
    public R<Void> privatelyOwned(@PathVariable String identify,
                                  @RequestParam String status,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            // status="close" 转为私有(1)，status="open" 转为公开(0)
            Book updateData = new Book();
            updateData.setPrivatelyOwned("close".equals(status) ? 1 : 0);
            bookService.updateBook(userDetails.getMember().getId(), identify, updateData);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /** POST /books/{identify}/transfer - 转让项目 */
    @PostMapping("/books/{identify}/transfer")
    @ResponseBody
    public R<Void> transfer(@PathVariable String identify,
                            @RequestParam String account,
                            @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        try {
            bookService.transferBook(userDetails.getMember().getId(), identify, account);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }
}
