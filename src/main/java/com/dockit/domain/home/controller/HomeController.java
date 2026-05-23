package com.dockit.domain.home.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.domain.blog.entity.Blog;
import com.dockit.domain.blog.service.BlogService;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.system.service.OptionService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 首页控制器 - 对应 Go HomeController
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BookService bookService;
    private final OptionService optionService;
    private final BlogService blogService;

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "") String keyword,
                        @AuthenticationPrincipal DocKitUserDetails userDetails,
                        Model model) {
        boolean enableAnonymous = optionService.isEnableAnonymous();
        if (userDetails == null && !enableAnonymous) {
            return "redirect:/login";
        }
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        IPage<Book> books = bookService.listBooksForHome(memberId, page, 18, keyword);
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("member", userDetails != null ? userDetails.getMember() : null);
        model.addAttribute("enableRegister", optionService.isEnableRegister());
        model.addAttribute("totalPages", books.getPages());
        model.addAttribute("currentPage", page);
        model.addAttribute("activePage", "home");
        return "home/index";
    }

    /** GET /manage/blogs - 我的文章 */
    @GetMapping("/manage/blogs")
    public String myBlogs(@RequestParam(defaultValue = "1") int page,
                          @AuthenticationPrincipal DocKitUserDetails userDetails,
                          Model model) {
        if (userDetails == null) return "redirect:/login";
        IPage<Blog> blogs = blogService.listByMember(userDetails.getMember().getId(), page, 10);
        model.addAttribute("blogs", blogs);
        model.addAttribute("activePage", "blog");
        return "blog/manage_list";
    }
}
