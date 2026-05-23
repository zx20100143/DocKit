package com.dockit.domain.template.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dockit.common.result.R;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.service.MemberService;
import com.dockit.domain.template.entity.MdTemplate;
import com.dockit.domain.template.service.TemplateService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模板 API - 对应 Go TemplateController
 */
@Controller
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;
    private final BookService bookService;
    private final MemberService memberService;

    /**
     * 解析 identify 得到 bookId，同时校验当前用户是否有访问权限
     */
    private int resolveBookId(String identify, DocKitUserDetails userDetails) {
        if (identify == null || identify.isBlank()) {
            throw new IllegalArgumentException("项目标识不能为空");
        }
        Book book = bookService.getByIdentify(identify);
        if (book == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        if (!isAdmin) {
            Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
            if (role == null) {
                throw new SecurityException("没有权限");
            }
        }
        return book.getId().intValue();
    }

    /**
     * POST /api/template/list - 返回模板列表 HTML 片段
     * 返回当前项目的模板 + 全局模板，按 templateId 倒序
     */
    @PostMapping(value = "/api/template/list", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    public String list(@RequestParam(required = false) String identify,
                       @AuthenticationPrincipal DocKitUserDetails userDetails,
                       Model model) {
        try {
            int bookId = resolveBookId(identify, userDetails);
            List<MdTemplate> templates = templateService.list(
                    new LambdaQueryWrapper<MdTemplate>()
                            .eq(MdTemplate::getBookId, bookId)
                            .or().eq(MdTemplate::getIsGlobal, 1)
                            .orderByDesc(MdTemplate::getTemplateId)
            );

            // 批量查创建者名称
            List<Integer> memberIds = templates.stream()
                    .map(MdTemplate::getMemberId)
                    .filter(id -> id != null && id > 0)
                    .distinct().toList();
            Map<Integer, String> memberNameMap = memberIds.isEmpty() ? Map.of() :
                    memberService.listByIds(memberIds.stream().map(Long::valueOf).toList())
                            .stream().collect(Collectors.toMap(
                                    m -> m.getId().intValue(),
                                    m -> m.getRealName() != null && !m.getRealName().isBlank()
                                            ? m.getRealName() : m.getAccount()));

            model.addAttribute("list", templates);
            model.addAttribute("memberNameMap", memberNameMap);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "template/list";
    }

    /**
     * GET /api/template/get - 获取单个模板内容（JSON）
     */
    @GetMapping("/api/template/get")
    @ResponseBody
    public R<MdTemplate> get(@RequestParam(required = false) String identify,
                             @RequestParam(name = "template_id", defaultValue = "0") Integer templateId,
                             @AuthenticationPrincipal DocKitUserDetails userDetails) {
        try {
            int bookId = resolveBookId(identify, userDetails);
            if (templateId <= 0) {
                return R.fail(500, "参数错误");
            }
            MdTemplate tpl = templateService.getById(templateId);
            if (tpl == null) {
                return R.fail(404, "模板不存在");
            }
            // 非全局模板必须属于当前项目
            if (tpl.getIsGlobal() == null || tpl.getIsGlobal() == 0) {
                if (!Integer.valueOf(bookId).equals(tpl.getBookId())) {
                    return R.fail(404, "模板不存在或已删除");
                }
            }
            return R.ok("OK", tpl);
        } catch (SecurityException e) {
            return R.fail(403, e.getMessage());
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * POST /api/template/add - 新建或更新模板
     * template_id > 0 时为更新，否则为新建
     */
    @PostMapping("/api/template/add")
    @ResponseBody
    public R<MdTemplate> add(@RequestParam(required = false) String identify,
                             @RequestParam(name = "template_id", defaultValue = "0") Integer templateId,
                             @RequestParam(name = "template_name", required = false) String templateName,
                             @RequestParam(defaultValue = "") String content,
                             @RequestParam(name = "is_global", defaultValue = "0") Integer isGlobal,
                             @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (templateName == null || templateName.isBlank() || templateName.length() > 300) {
            return R.fail(500, "模板名称不能为空且必须小于300字");
        }
        try {
            int bookId = resolveBookId(identify, userDetails);
            boolean isAdmin = userDetails.getMember().getRole() <= 1;
            int currentMemberId = userDetails.getMember().getId().intValue();

            MdTemplate tpl;
            if (templateId > 0) {
                // 更新
                tpl = templateService.getById(templateId);
                if (tpl == null) return R.fail(500, "模板不存在");
                if (!isAdmin) {
                    Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
                    // 观察者无权操作
                    if (role == null || role >= 3) return R.fail(403, "没有权限");
                    // 非创建者只有项目 founder 可以修改他人模板
                    if (tpl.getMemberId() != null && tpl.getMemberId() != currentMemberId && role != 0) {
                        return R.fail(403, "没有权限");
                    }
                }
                tpl.setTemplateName(templateName);
                tpl.setTemplateContent(content);
                tpl.setModifyAt(currentMemberId);
                tpl.setVersion(System.currentTimeMillis());
                templateService.updateById(tpl);
            } else {
                // 新建
                tpl = new MdTemplate();
                tpl.setBookId(bookId);
                tpl.setTemplateName(templateName);
                tpl.setTemplateContent(content);
                tpl.setMemberId(currentMemberId);
                // 只有管理员可设置全局模板
                tpl.setIsGlobal(isAdmin ? isGlobal : 0);
                tpl.setVersion(System.currentTimeMillis());
                templateService.save(tpl);
            }
            return R.ok("OK", tpl);
        } catch (SecurityException e) {
            return R.fail(403, e.getMessage());
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * POST /api/template/delete - 删除模板
     */
    @PostMapping("/api/template/delete")
    @ResponseBody
    public R<Void> delete(@RequestParam(required = false) String identify,
                          @RequestParam(name = "template_id", defaultValue = "0") Integer templateId,
                          @AuthenticationPrincipal DocKitUserDetails userDetails) {
        try {
            resolveBookId(identify, userDetails);
            if (templateId <= 0) return R.fail(500, "参数错误");

            MdTemplate tpl = templateService.getById(templateId);
            if (tpl == null) return R.fail(404, "模板不存在");

            boolean isAdmin = userDetails.getMember().getRole() <= 1;
            if (isAdmin) {
                templateService.removeById(templateId);
                return R.ok();
            }

            Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
            if (role == null || role >= 3) return R.fail(403, "没有权限");

            // 创始人或管理者可直接删
            if (role <= 1) {
                templateService.removeById(templateId);
                return R.ok();
            }
            // 编辑者只能删自己创建的
            int currentMemberId = userDetails.getMember().getId().intValue();
            if (tpl.getMemberId() == null || tpl.getMemberId() != currentMemberId) {
                return R.fail(403, "没有权限");
            }
            templateService.removeById(templateId);
            return R.ok();
        } catch (SecurityException e) {
            return R.fail(403, e.getMessage());
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }
}
