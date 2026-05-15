package com.dockit.domain.search.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 搜索控制器 - 对应 Go SearchController
 */
@Controller
@RequiredArgsConstructor
public class SearchController {

    private final BookService bookService;
    private final DocumentService documentService;

    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String keyword,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "book") String scope,
                         Model model) {
        if ("doc".equals(scope)) {
            // 搜索所有公开知识库的文档
            IPage<Document> docs = documentService.page(
                    new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, 10),
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Document>()
                            .eq(Document::getIsOpen, 1)
                            .and(w -> w.like(Document::getDocName, keyword)
                                    .or().like(Document::getMarkdown, keyword)));
            model.addAttribute("docs", docs);
        } else {
            IPage<Book> books = bookService.listPublicBooks(page, 10, keyword, null);
            model.addAttribute("books", books);
        }
        model.addAttribute("keyword", keyword);
        model.addAttribute("scope", scope);
        return "home/search";
    }
}
