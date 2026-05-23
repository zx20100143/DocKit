package com.dockit.domain.itemset.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.common.result.R;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.itemset.entity.Itemset;
import com.dockit.domain.itemset.service.ItemsetService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目空间控制器 - 对应 Go ItemsetsController
 */
@Controller
@RequiredArgsConstructor
public class ItemsetController {

    private final ItemsetService itemsetService;
    private final BookService bookService;

    /** GET /items - 项目空间列表 */
    @GetMapping("/items")
    public String index(@RequestParam(defaultValue = "1") int page,
                        @AuthenticationPrincipal DocKitUserDetails userDetails,
                        Model model) {
        IPage<Itemset> items = itemsetService.listAll(page, 20);
        model.addAttribute("items", items);
        model.addAttribute("activePage", "items");
        return "items/index";
    }

    /** GET /items/{key} - 项目空间内的书单 */
    @GetMapping("/items/{key}")
    public String list(@PathVariable String key,
                       @RequestParam(defaultValue = "1") int page,
                       @AuthenticationPrincipal DocKitUserDetails userDetails,
                       Model model) {
        Itemset item = itemsetService.getOne(
                new LambdaQueryWrapper<Itemset>().eq(Itemset::getItemKey, key));
        if (item == null) return "redirect:/items";
        Long memberId = userDetails != null ? userDetails.getMember().getId() : null;
        // 查询该空间下的书（已登录用户可见有权限的私有知识库）
        List<Book> books = bookService.listByItemset(item.getId(), memberId);
        model.addAttribute("item", item);
        model.addAttribute("books", books);
        model.addAttribute("activePage", "items");
        return "items/list";
    }

    /** POST /items/create - 创建项目空间（AJAX） */
    @PostMapping("/items/create")
    @ResponseBody
    public R<Itemset> create(@RequestParam String itemName,
                             @RequestParam(required = false) String description,
                             @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail("请先登录");
        Itemset item = itemsetService.createItemset(
                userDetails.getMember().getId(), itemName, description, null);
        return R.ok(item);
    }

    /** POST /items/{id}/edit - 修改项目空间（AJAX） */
    @PostMapping("/items/{id}/edit")
    @ResponseBody
    public R<Void> edit(@PathVariable Long id,
                        @RequestParam String itemName,
                        @RequestParam(required = false) String description,
                        @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail("请先登录");
        itemsetService.updateItemset(
                userDetails.getMember().getId(), id, itemName, description, null);
        return R.ok();
    }

    /** POST /items/{id}/delete - 删除项目空间（AJAX） */
    @PostMapping("/items/{id}/delete")
    @ResponseBody
    public R<Void> delete(@PathVariable Long id,
                          @AuthenticationPrincipal DocKitUserDetails userDetails) {
        if (userDetails == null) return R.fail("请先登录");
        boolean isAdmin = userDetails.getMember().getRole() <= 1;
        itemsetService.deleteItemset(userDetails.getMember().getId(), id, isAdmin);
        return R.ok();
    }

    /** GET /items/search - Select2 AJAX搜索项目空间 */
    @GetMapping("/items/search")
    @ResponseBody
    public R<java.util.Map<String, Object>> search(@RequestParam(required = false) String q) {
        java.util.List<java.util.Map<String, Object>> results = itemsetService.searchForSelect2(q);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("results", results);
        return R.ok(data);
    }
}
