package com.dockit.domain.label.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.label.entity.Label;
import com.dockit.domain.label.service.LabelService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 标签/标签浏览 - 对应 Go LabelController
 */
@Controller
@RequiredArgsConstructor
public class LabelController {

    private final LabelService labelService;
    private final BookService bookService;

    /** GET /tag/:key - 显示包含该标签的项目列表 */
    @GetMapping("/tag/{key}")
    public String tagIndex(@PathVariable String key,
                           @RequestParam(defaultValue = "1") int page,
                           @AuthenticationPrincipal DocKitUserDetails userDetails,
                           Model model) {
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        IPage<Book> books = bookService.listByLabel(key, page, 12, memberId);
        model.addAttribute("labelName", key);
        model.addAttribute("books", books);
        return "label/index";
    }

    /** GET /tags - 显示所有标签列表 */
    @GetMapping("/tags")
    public String tagList(@RequestParam(defaultValue = "1") int page,
                          Model model) {
        List<Label> labels = labelService.listAll();
        model.addAttribute("labels", labels);
        return "label/list";
    }
}
