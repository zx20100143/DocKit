package com.dockit.domain.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.common.result.R;
import com.dockit.config.DocKitProperties;
import com.dockit.domain.attachment.entity.Attachment;
import com.dockit.domain.attachment.service.AttachmentService;
import com.dockit.domain.blog.entity.Blog;
import com.dockit.domain.blog.service.BlogService;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.security.DocKitUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 博客控制器 */
@Controller
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;
    private final AttachmentService attachmentService;
    private final DocKitProperties minDocProperties;
    private final MemberMapper memberMapper;

    /** 公开博客列表 */
    @GetMapping({"/blog", "/blogs"})
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "") String keyword,
                       Model model) {
        IPage<Blog> blogs = blogService.listPublic(page, 10, keyword);
        model.addAttribute("blogs", blogs);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activePage", "blog");
        return "blog/list";
    }

    /** 博客详情 */
    @GetMapping({"/blog/{id}", "/blogs/{id}"})
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal DocKitUserDetails userDetails,
                         Model model, HttpServletRequest request) {
        Blog blog = blogService.getDetail(id);
        // 密码保护文章检查：非作者非管理员且 session 未验证时显示密码输入页
        if ("password".equals(blog.getBlogStatus())) {
            boolean isAuthor = userDetails != null && blog.getMemberId().equals(userDetails.getMember().getId());
            boolean isAdmin = userDetails != null && userDetails.getMember().getRole() <= 1;
            String sessionKey = "blog:read:" + id;
            boolean sessionVerified = request.getSession().getAttribute(sessionKey) != null;
            if (!isAuthor && !isAdmin && !sessionVerified) {
                model.addAttribute("blogId", id);
                return "blog/password";
            }
        }
        model.addAttribute("blog", blog);
        Member author = memberMapper.selectById(blog.getMemberId());
        model.addAttribute("author", author);
        model.addAttribute("previous", blogService.getPrevious(blog.getBlogId()));
        model.addAttribute("next", blogService.getNext(blog.getBlogId()));
        model.addAttribute("activePage", "blog");
        if (userDetails != null) {
            model.addAttribute("currentMemberId", userDetails.getMember().getMemberId());
        }
        return "blog/detail";
    }

    /** POST /blog/{id} - 验证文章访问密码 */
    @PostMapping({"/blog/{id}", "/blogs/{id}"})
    @ResponseBody
    public R<?> checkBlogPassword(@PathVariable Long id,
                                  @RequestParam(defaultValue = "") String password,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails,
                                  HttpServletRequest request) {
        Blog blog = blogService.getDetail(id);
        if (!"password".equals(blog.getBlogStatus())) {
            return R.ok();
        }
        if (blog.getPassword() != null && blog.getPassword().equals(password)) {
            request.getSession().setAttribute("blog:read:" + id, id);
            return R.ok();
        }
        return R.fail("密码错误");
    }

    /** 创建博客页面 */
    @GetMapping({"/blog/create", "/blogs/create"})
    public String createPage(@AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        return "blog/edit";
    }

    /** 提交创建 */
    @PostMapping({"/blog/create", "/blogs/create"})
    public String create(@AuthenticationPrincipal DocKitUserDetails userDetails,
                         @RequestParam String title,
                         @RequestParam String content,
                         @RequestParam(defaultValue = "0") Integer isOpen,
                         RedirectAttributes ra) {
        Blog blog = blogService.createBlog(userDetails.getMember().getId(), title, content, isOpen);
        return "redirect:/blog/" + blog.getId();
    }

    /** 编辑页面 */
    @GetMapping({"/blog/{id}/edit", "/blogs/{id}/edit"})
    public String editPage(@PathVariable Long id,
                           @AuthenticationPrincipal DocKitUserDetails userDetails,
                           Model model) {
        Blog blog = blogService.getById(id);
        if (!blog.getMemberId().equals(userDetails.getMember().getId())) return "redirect:/error/403";
        model.addAttribute("blog", blog);
        return "blog/edit";
    }

    /** 提交编辑 */
    @PostMapping({"/blog/{id}/edit", "/blogs/{id}/edit"})
    public String edit(@PathVariable Long id,
                       @AuthenticationPrincipal DocKitUserDetails userDetails,
                       @RequestParam String title,
                       @RequestParam String content,
                       @RequestParam(defaultValue = "0") Integer isOpen) {
        blogService.updateBlog(userDetails.getMember().getId(), id, title, content, isOpen);
        return "redirect:/blog/" + id;
    }

    /** 删除博客 */
    @PostMapping({"/blog/{id}/delete", "/blogs/{id}/delete"})
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal DocKitUserDetails userDetails) {
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        blogService.deleteBlog(userDetails.getMember().getId(), id, isAdmin);
        return "redirect:/blogs";
    }

    /** 创建/编辑文章设置页面 GET /manage/blogs/setting */
    @GetMapping("/manage/blogs/setting")
    public String settingPage(Model model,
                              @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        model.addAttribute("blog", new Blog());
        return "blog/manage_setting";
    }

    /** 编辑已有文章设置 GET /manage/blogs/{id}/setting */
    @GetMapping("/manage/blogs/{id}/setting")
    public String settingEditPage(@PathVariable Long id,
                                  Model model,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        Blog blog = blogService.getById(id);
        model.addAttribute("blog", blog != null ? blog : new Blog());
        return "blog/manage_setting";
    }

    /** AJAX 保存文章设置 POST /manage/blogs/setting */
    @PostMapping("/manage/blogs/setting")
    @ResponseBody
    public R<Blog> saveSetting(@RequestParam(required = false) Long id,
                               @RequestParam String title,
                               @RequestParam(defaultValue = "") String identify,
                               @RequestParam(defaultValue = "0") Integer blog_type,
                               @RequestParam(defaultValue = "public") String status,
                               @RequestParam(defaultValue = "") String password,
                               @RequestParam(defaultValue = "") String excerpt,
                               @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail(401, "请先登录");
        Blog blog = blogService.saveBlogSetting(userDetails.getMember().getId(),
                id, title, identify, blog_type, status, password, excerpt);
        return R.ok(blog);
    }

    /** AJAX 删除博客 POST /manage/blogs/delete */
    @PostMapping("/manage/blogs/delete")
    @ResponseBody
    public R<Void> manageBlogDelete(@RequestParam Long blogId,
                                    @AuthenticationPrincipal DocKitUserDetails userDetails) {
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        blogService.deleteBlog(userDetails.getMember().getId(), blogId, isAdmin);
        return R.ok();
    }

    /** 文章编辑器页 GET /manage/blogs/edit/{id} */
    @GetMapping("/manage/blogs/edit/{id}")
    public String manageEditPage(@PathVariable Long id,
                                  Model model,
                                  @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        Blog blog = blogService.getById(id);
        if (blog == null) return "redirect:/manage/blogs";
        if (!blog.getMemberId().equals(userDetails.getMember().getId()) && userDetails.getMember().getRole() > 1) {
            return "redirect:/manage/blogs";
        }
        model.addAttribute("blog", blog);
        return "blog/manage_edit";
    }

    /** AJAX 保存文章内容 POST /manage/blogs/edit */
    @PostMapping("/manage/blogs/edit")
    @ResponseBody
    public R<Blog> manageEditSave(@RequestParam Long blogId,
                                   @RequestParam(defaultValue = "") String content,
                                   @RequestParam(defaultValue = "") String htmlContent,
                                   @RequestParam(defaultValue = "no") String cover,
                                   @RequestParam(defaultValue = "0") Long version,
                                   @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail(401, "请先登录");
        Blog blog = blogService.getById(blogId);
        if (blog == null) return R.fail(404, "文章不存在");
        if (!blog.getMemberId().equals(userDetails.getMember().getId()) && userDetails.getMember().getRole() > 1) {
            return R.fail(403, "没有权限");
        }
        if (version > 0 && blog.getVersion() != null && !blog.getVersion().equals(version) && !"yes".equals(cover)) {
            return R.fail(6005, "文章已被修改，请确认是否覆盖");
        }
        blog.setBlogContent(content);
        blog.setBlogRelease(htmlContent);
        blog.setModifyTime(java.time.LocalDateTime.now());
        blog.setVersion(System.currentTimeMillis());
        blogService.updateById(blog);
        return R.ok(blog);
    }

    /** GET /blog-{id}.html - Go 格式的博客详情 URL，重定向到 /blogs/{id} */
    @GetMapping(value = {"/blog-{id}.html"})
    public String blogHtml(@PathVariable Long id) {
        return "redirect:/blogs/" + id;
    }

    /** GET /blog-attach/{id}/{attachId} - 下载博客附件 */
    @GetMapping("/blog-attach/{id}/{attachId}")
    public ResponseEntity<Resource> downloadBlogAttach(@PathVariable Long id,
                                                        @PathVariable Long attachId) {
        try {
            Blog blog = blogService.getById(id);
            if (blog == null) return ResponseEntity.notFound().build();
            Attachment attachment = attachmentService.getById(attachId);
            if (attachment == null) return ResponseEntity.notFound().build();
            // 验证附件属于该博客
            if (!attachId.equals(attachment.getId())) return ResponseEntity.notFound().build();
            String filePath = attachment.getFilePath();
            File file;
            if (filePath != null && (filePath.startsWith("/uploads/") || filePath.startsWith("uploads/"))) {
                String relative = filePath.startsWith("/") ? filePath.substring(1) : filePath;
                file = new File(minDocProperties.getUpload().getSavePath(), relative.substring("uploads/".length()));
            } else {
                file = new File(filePath != null ? filePath : "");
            }
            if (!file.exists()) return ResponseEntity.notFound().build();
            Resource resource = new FileSystemResource(file);
            String encodedName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}