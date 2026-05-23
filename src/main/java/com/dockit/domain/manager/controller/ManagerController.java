package com.dockit.domain.manager.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dockit.common.result.R;
import com.dockit.domain.attachment.entity.Attachment;
import com.dockit.domain.attachment.service.AttachmentService;
import com.dockit.domain.blog.service.BlogService;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.document.service.DocumentService;
import com.dockit.domain.itemset.entity.Itemset;
import com.dockit.domain.itemset.service.ItemsetService;
import com.dockit.domain.label.entity.Label;
import com.dockit.domain.label.service.LabelService;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.service.MemberService;
import com.dockit.domain.system.service.OptionService;
import com.dockit.domain.team.entity.Team;
import com.dockit.domain.team.entity.TeamBook;
import com.dockit.domain.team.entity.TeamMember;
import com.dockit.domain.team.service.TeamService;
import com.dockit.domain.comment.entity.Comment;
import com.dockit.domain.comment.service.CommentService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager")
public class ManagerController {

    private final MemberService memberService;
    private final BookService bookService;
    private final DocumentService documentService;
    private final BlogService blogService;
    private final OptionService optionService;
    private final TeamService teamService;
    private final ItemsetService itemsetService;
    private final LabelService labelService;
    private final AttachmentService attachmentService;
    private final CommentService commentService;

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("memberCount", memberService.count());
        model.addAttribute("bookCount", bookService.count());
        model.addAttribute("documentCount", documentService.count());
        model.addAttribute("attachCount", attachmentService.count());
        model.addAttribute("managerPage", "dashboard");
        return "manager/dashboard";
    }

    @GetMapping({"/member/list", "/users"})
    public String memberList(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "") String keyword,
                             Model model) {
        IPage<Member> members = memberService.listMembers(page, 20, keyword);
        model.addAttribute("members", members);
        model.addAttribute("keyword", keyword);
        model.addAttribute("managerPage", "users");
        return "manager/member_list";
    }

    @GetMapping("/member/create")
    public String memberCreatePage(Model model) {
        model.addAttribute("managerPage", "users");
        return "manager/member_create";
    }

    @PostMapping("/member/create")
    public String memberCreate(@RequestParam String account,
                               @RequestParam String password,
                               @RequestParam String nickname,
                               @RequestParam String email,
                               @RequestParam(defaultValue = "2") Integer role,
                               RedirectAttributes ra) {
        try {
            memberService.register(account, password, email, password);
            ra.addFlashAttribute("success", "创建成功");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/manager/member/list";
    }

    @PostMapping("/member/create_ajax")
    @ResponseBody
    public R<Void> memberCreateAjax(@RequestParam String account,
                                    @RequestParam(value = "password1") String password,
                                    @RequestParam(required = false) String email,
                                    @RequestParam(defaultValue = "1") Integer role,
                                    @RequestParam(required = false) String real_name,
                                    @RequestParam(required = false) String phone) {
        try {
            Member m = memberService.register(account, password, email, password);
            m.setRole(role);
            if (real_name != null && !real_name.trim().isEmpty()) m.setRealName(real_name.trim());
            if (phone != null && !phone.trim().isEmpty()) m.setPhone(phone.trim());
            memberService.updateById(m);
            return R.ok();
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    @GetMapping({"/member/edit/{id}", "/users/edit/{id}"})
    public String memberEditPage(@PathVariable Long id, Model model) {
        Member m = memberService.getById(id);
        if (m == null) return "redirect:/manager/member/list";
        model.addAttribute("editMember", m);
        model.addAttribute("managerPage", "users");
        return "manager/member_edit";
    }

    @PostMapping("/member/update/{id}")
    @ResponseBody
    public R<Void> memberUpdate(@PathVariable Long id,
                                @RequestParam(required = false) String realName,
                                @RequestParam(required = false) String password,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String description,
                                @RequestParam(required = false) Integer role,
                                @RequestParam(required = false) Integer status) {
        Member m = memberService.getById(id);
        if (m == null) return R.fail("用户不存在");
        if (realName != null) m.setRealName(realName);
        if (email != null) m.setEmail(email);
        if (phone != null) m.setPhone(phone);
        if (description != null) m.setDescription(description);
        if (role != null) m.setRole(role);
        if (status != null) m.setStatus(status);
        memberService.updateById(m);
        if (password != null && !password.trim().isEmpty()) {
            memberService.resetPassword(id, password);
        }
        return R.ok();
    }

    @PostMapping("/member/edit")
    @ResponseBody
    public R<Void> memberEdit(@RequestParam Long id,
                              @RequestParam Integer role,
                              @RequestParam Integer status) {
        memberService.updateRoleAndStatus(id, role, status);
        return R.ok();
    }

    @PostMapping("/member/reset_password")
    @ResponseBody
    public R<Void> resetPassword(@RequestParam Long id,
                                 @RequestParam String password) {
        memberService.resetPassword(id, password);
        return R.ok();
    }

    @PostMapping("/member/delete")
    @ResponseBody
    public R<Void> memberDelete(@RequestParam Long memberId,
                                @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (memberId.equals(userDetails.getMember().getId())) return R.fail("不能删除自己");
        Member m = memberService.getById(memberId);
        if (m == null) return R.fail("用户不存在");
        m.setIsDeleted(1);
        memberService.updateById(m);
        return R.ok();
    }

    @PostMapping("/member/forbidden")
    @ResponseBody
    public R<Void> memberForbidden(@RequestParam Long memberId,
                                   @RequestParam Integer status,
                                   @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (memberId.equals(userDetails.getMember().getId())) return R.fail("不能修改自己的状态");
        Member m = memberService.getById(memberId);
        if (m == null) return R.fail("用户不存在");
        m.setStatus(status);
        memberService.updateById(m);
        return R.ok();
    }

    @PostMapping("/member/change_role")
    @ResponseBody
    public R<Void> memberChangeRole(@RequestParam Long memberId,
                                    @RequestParam Integer role,
                                    @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (memberId.equals(userDetails.getMember().getId())) return R.fail("不能修改自己的角色");
        Member m = memberService.getById(memberId);
        if (m == null) return R.fail("用户不存在");
        if (m.getRole() == 0) return R.fail("不能修改超级管理员角色");
        m.setRole(role);
        memberService.updateById(m);
        return R.ok();
    }


    @GetMapping({"/book/list", "/books"})
    public String bookList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "") String keyword,
                           Model model) {
        IPage<Book> books = bookService.listAllBooks(page, 20, keyword);
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("managerPage", "books");
        return "manager/book_list";
    }

    @GetMapping("/books/edit/{key}")
    public String bookEdit(@PathVariable String key, Model model) {
        Book book = bookService.getByIdentify(key);
        if (book == null) return "redirect:/manager/books";
        model.addAttribute("book", book);
        if (book.getItemId() != null && book.getItemId() > 0) {
            Itemset itemset = itemsetService.getById(book.getItemId());
            model.addAttribute("currentItem", itemset);
        }
        model.addAttribute("managerPage", "books");
        return "manager/book_edit";
    }

    @PostMapping("/book/delete")
    @ResponseBody
    public R<Void> bookDelete(@RequestParam String identify,
                              @AuthenticationPrincipal DocKitUserDetails userDetails) {
        bookService.deleteBook(userDetails.getMember().getId(), identify);
        return R.ok();
    }

    @GetMapping("/team")
    public String teamList(Model model) {
        List<Team> teams = teamService.listAllEnriched();
        model.addAttribute("teams", teams);
        model.addAttribute("managerPage", "team");
        return "manager/team";
    }

    @PostMapping("/team/create")
    @ResponseBody
    public R<Team> teamCreate(@RequestParam String teamName,
                              @RequestParam(required = false) String description,
                              @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Team team = teamService.createTeam(userDetails.getMember().getId(), teamName, description);
        return R.ok(team);
    }

    @PostMapping("/team/delete")
    @ResponseBody
    public R<Void> teamDelete(@RequestParam Long teamId,
                              @AuthenticationPrincipal DocKitUserDetails userDetails) {
        teamService.deleteTeam(userDetails.getMember().getId(), teamId);
        return R.ok();
    }

    @PostMapping("/team/edit")
    @ResponseBody
    public R<Void> teamEdit(@RequestParam Long teamId,
                            @RequestParam String teamName,
                            @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Team t = teamService.getById(teamId);
        if (t == null) return R.fail(404, "团队不存在");
        t.setTeamName(teamName);
        teamService.updateById(t);
        return R.ok();
    }

    @GetMapping("/team/{id}/members")
    public String teamMemberList(@PathVariable Long id, Model model) {
        Team team = teamService.getById(id);
        List<TeamMember> tms = teamService.getTeamMembers(id);
        // 填充用户信息
        List<Map<String, Object>> memberVOs = tms.stream().map(tm -> {
            Map<String, Object> m = new HashMap<>();
            Member member = memberService.getById(tm.getMemberId());
            m.put("teamMemberId", tm.getId());
            m.put("memberId", tm.getMemberId());
            m.put("roleId", tm.getRoleId());
            m.put("account", member != null ? member.getAccount() : tm.getMemberId().toString());
            m.put("realName", member != null ? member.getRealName() : "");
            m.put("avatar", member != null ? member.getAvatar() : "/static/images/headimgurl.jpg");
            return m;
        }).toList();
        model.addAttribute("team", team);
        model.addAttribute("members", memberVOs);
        model.addAttribute("managerPage", "team");
        return "manager/team_member_list";
    }

    @PostMapping("/team/{id}/members/add")
    @ResponseBody
    public R<Void> teamMemberAdd(@PathVariable Long id,
                                  @RequestParam Long memberId,
                                  @RequestParam(defaultValue = "1") Integer roleId,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Member target = memberService.getById(memberId);
        if (target == null) return R.fail("用户不存在");
        teamService.addTeamMember(userDetails.getMember().getId(), id, memberId, roleId);
        return R.ok();
    }

    @PostMapping("/team/{id}/members/remove")
    @ResponseBody
    public R<Void> teamMemberRemove(@PathVariable Long id,
                                     @RequestParam Long memberId,
                                     @AuthenticationPrincipal DocKitUserDetails userDetails) {
        teamService.removeTeamMember(userDetails.getMember().getId(), id, memberId);
        return R.ok();
    }

    @GetMapping("/team/{id}/books")
    public String teamBookList(@PathVariable Long id, Model model) {
        Team team = teamService.getById(id);
        List<TeamBook> teamBooks = teamService.getTeamBooks(id);
        // 填充知识库信息
        List<Map<String, Object>> bookVOs = new ArrayList<>();
        for (TeamBook tb : teamBooks) {
            Book book = bookService.getById(tb.getBookId());
            if (book == null) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("teamRelationshipId", tb.getId());
            m.put("bookId", tb.getBookId());
            m.put("bookName", book.getBookName());
            m.put("identify", book.getIdentify());
            m.put("createTime", tb.getCreateTime());
            // 作者
            Member owner = memberService.getById(book.getMemberId());
            m.put("memberAccount", owner != null ? owner.getAccount() : "");
            bookVOs.add(m);
        }
        model.addAttribute("team", team);
        model.addAttribute("books", bookVOs);
        model.addAttribute("managerPage", "team");
        return "manager/team_book_list";
    }

    @PostMapping("/team/{id}/books/add")
    @ResponseBody
    public R<Void> teamBookAdd(@PathVariable Long id,
                                @RequestParam Long bookId,
                                @AuthenticationPrincipal DocKitUserDetails userDetails) {
        teamService.addTeamBook(userDetails.getMember().getId(), id, bookId, 1);
        return R.ok();
    }

    @PostMapping("/team/{id}/books/remove")
    @ResponseBody
    public R<Void> teamBookRemove(@PathVariable Long id,
                                   @RequestParam Long bookId,
                                   @AuthenticationPrincipal DocKitUserDetails userDetails) {
        teamService.removeTeamBook(userDetails.getMember().getId(), id, bookId);
        return R.ok();
    }

    /** 搜索未加入该团队的用户（供Select2） */
    @GetMapping("/team/{id}/members/search")
    @ResponseBody
    public R<Map<String, Object>> teamMemberSearch(@PathVariable Long id,
                                                    @RequestParam(defaultValue = "") String q) {
        // 已在团队中的 memberId
        List<TeamMember> existing = teamService.getTeamMembers(id);
        List<Long> existingIds = existing.stream().map(TeamMember::getMemberId).toList();

        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Member>()
                        .like(!q.isEmpty(), "account", q)
                        .last("LIMIT 20");
        if (!existingIds.isEmpty()) {
            qw.notIn("member_id", existingIds);
        }
        List<Member> members = memberService.list(qw);
        List<Map<String, Object>> results = members.stream().map(m -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", m.getId());
            item.put("text", m.getAccount() + (m.getRealName() != null && !m.getRealName().isEmpty() ? " (" + m.getRealName() + ")" : ""));
            return item;
        }).toList();
        Map<String, Object> data = new HashMap<>();
        data.put("results", results);
        return R.ok(data);
    }

    /** 搜索未加入该团队的知识库（供Select2） */
    @GetMapping("/team/{id}/books/search")
    @ResponseBody
    public R<Map<String, Object>> teamBookSearch(@PathVariable Long id,
                                                  @RequestParam(defaultValue = "") String q) {
        List<TeamBook> existing = teamService.getTeamBooks(id);
        List<Long> existingBookIds = existing.stream().map(TeamBook::getBookId).toList();

        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Book> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Book>()
                        .like(!q.isEmpty(), "book_name", q)
                        .last("LIMIT 20");
        if (!existingBookIds.isEmpty()) {
            qw.notIn("book_id", existingBookIds);
        }
        List<Book> books = bookService.list(qw);
        List<Map<String, Object>> results = books.stream().map(b -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", b.getId());
            item.put("text", b.getBookName());
            return item;
        }).toList();
        Map<String, Object> data = new HashMap<>();
        data.put("results", results);
        return R.ok(data);
    }

    @GetMapping("/itemsets")
    public String itemsets(@RequestParam(defaultValue = "1") int page, Model model) {
        IPage<Itemset> items = itemsetService.listAll(page, 20);
        model.addAttribute("items", items);
        model.addAttribute("managerPage", "itemsets");
        return "manager/itemsets";
    }

    @PostMapping("/itemsets/create")
    @ResponseBody
    public R<Itemset> itemsetCreate(@RequestParam String itemName,
                                    @RequestParam(required = false) String itemKey,
                                    @RequestParam(required = false) String description,
                                    @AuthenticationPrincipal DocKitUserDetails userDetails) {
        Itemset item = new Itemset();
        item.setItemName(itemName);
        item.setItemKey(itemKey != null && !itemKey.isEmpty() ? itemKey : itemName.toLowerCase().replaceAll("[^a-z0-9_-]", "-"));
        item.setDescription(description != null ? description : "");
        item.setOwnerId(userDetails.getMember().getId());
        itemsetService.save(item);
        return R.ok(item);
    }

    @PostMapping("/itemsets/{id}/edit")
    @ResponseBody
    public R<Void> itemsetEdit(@PathVariable Long id,
                               @RequestParam String itemName,
                               @RequestParam(required = false) String description,
                               @AuthenticationPrincipal DocKitUserDetails userDetails) {
        itemsetService.updateItemset(userDetails.getMember().getId(), id, itemName, description, null);
        return R.ok();
    }

    @PostMapping("/itemsets/{id}/delete")
    @ResponseBody
    public R<Void> itemsetDelete(@PathVariable Long id,
                                 @AuthenticationPrincipal DocKitUserDetails userDetails) {
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        itemsetService.deleteItemset(userDetails.getMember().getId(), id, isAdmin);
        return R.ok();
    }

    @GetMapping({"/attach", "/attach/list"})
    public String attachList(@RequestParam(defaultValue = "1") int page, Model model) {
        IPage<Attachment> attachments = attachmentService.listAllEnriched(page, 20);
        model.addAttribute("attachments", attachments);
        model.addAttribute("managerPage", "attach");
        return "manager/attach";
    }

    @PostMapping("/attach/delete")
    @ResponseBody
    public R<Void> attachDelete(@RequestParam Long attachId,
                                @AuthenticationPrincipal DocKitUserDetails userDetails) {
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        attachmentService.delete(userDetails.getMember().getId(), attachId, isAdmin);
        return R.ok();
    }

    @GetMapping({"/label", "/label/list"})
    public String labelList(Model model) {
        List<Label> labels = labelService.listAll();
        model.addAttribute("labels", labels);
        model.addAttribute("managerPage", "label");
        return "manager/label";
    }

    @PostMapping("/label/create")
    @ResponseBody
    public R<Label> labelCreate(@RequestParam String labelName) {
        Label lbl = labelService.createLabel(labelName, null);
        return R.ok(lbl);
    }

    @PostMapping("/label/delete")
    @ResponseBody
    public R<Void> labelDelete(@RequestParam Long labelId) {
        labelService.deleteLabel(labelId);
        return R.ok();
    }

    @GetMapping("/setting")
    public String setting(Model model) {
        model.addAttribute("options", optionService.getAllAsMap());
        model.addAttribute("managerPage", "setting");
        return "manager/setting";
    }

    @PostMapping("/setting")
    public String saveSetting(@RequestParam Map<String, String> params,
                              RedirectAttributes ra) {
        params.forEach((k, v) -> {
            if (!k.equals("_csrf")) {
                optionService.setValue(k, v);
            }
        });
        ra.addFlashAttribute("success", "设置已保存");
        return "redirect:/manager/setting";
    }

    @GetMapping("/comments")
    public String comments(@RequestParam(defaultValue = "1") int page,
                           Model model) {
        IPage<Comment> comments = commentService.listAll(page, 20);
        model.addAttribute("comments", comments);
        model.addAttribute("managerPage", "comments");
        return "manager/comments";
    }

    @PostMapping("/comments/delete")
    @ResponseBody
    public R<Void> deleteComment(@RequestParam Long id,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails) {
        commentService.deleteComment(userDetails.getMember().getId(), id, true);
        return R.ok();
    }
}