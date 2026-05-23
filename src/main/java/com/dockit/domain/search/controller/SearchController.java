package com.dockit.domain.search.controller;

import com.dockit.domain.search.dto.SearchResultDTO;
import com.dockit.domain.search.mapper.SearchMapper;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 搜索控制器 - 对应 Go SearchController
 * 支持文档/项目/文章三种类型联合搜索，含分页
 */
@Controller
@RequiredArgsConstructor
public class SearchController {

    private static final int PAGE_SIZE = 20;

    private final SearchMapper searchMapper;

    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String keyword,
                         @RequestParam(defaultValue = "1") int page,
                         @AuthenticationPrincipal DocKitUserDetails userDetails,
                         Model model) {
        if (!StringUtils.hasText(keyword)) {
            model.addAttribute("keyword", keyword);
            model.addAttribute("lists", List.of());
            model.addAttribute("totalPages", 0);
            model.addAttribute("currentPage", 1);
            model.addAttribute("pageHtml", "");
            return "home/search";
        }

        // 转义 LIKE 特殊字符并拼接通配符
        String likeKeyword = "%" + keyword.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";

        long memberId = userDetails != null ? userDetails.getMember().getId() : 0L;
        long total;
        List<SearchResultDTO> lists;
        if (memberId > 0) {
            total = searchMapper.countWithMember(likeKeyword, memberId);
        } else {
            total = searchMapper.count(likeKeyword);
        }

        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        if (page < 1) page = 1;
        if (page > totalPages && totalPages > 0) page = totalPages;

        int offset = (page - 1) * PAGE_SIZE;
        if (memberId > 0) {
            lists = searchMapper.searchWithMember(likeKeyword, memberId, PAGE_SIZE, offset);
        } else {
            lists = searchMapper.search(likeKeyword, PAGE_SIZE, offset);
        }

        // 关键词高亮：对 documentName 和 description 中的关键词加 <em> 标签
        String escapedKeyword = Pattern.quote(keyword);
        for (SearchResultDTO item : lists) {
            if (item.getDocumentName() != null) {
                item.setDocumentName(item.getDocumentName()
                        .replaceAll("(?i)(" + escapedKeyword + ")", "<em>$1</em>"));
            }
            if (item.getDescription() != null) {
                // 先截取前100字，再高亮
                String desc = item.getDescription()
                        .replaceAll("<[^>]+>", "") // 去除 HTML 标签
                        .strip();
                if (desc.length() > 100) desc = desc.substring(0, 100);
                item.setDescription(desc.replaceAll("(?i)(" + escapedKeyword + ")", "<em>$1</em>"));
            }
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("lists", lists);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", page);
        return "home/search";
    }
}
