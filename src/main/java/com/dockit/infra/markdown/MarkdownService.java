package com.dockit.infra.markdown;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.task.list.items.TaskListItemsExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Markdown 渲染服务 - 对应 Go 中 blackfriday/v2 的使用
 */
@Slf4j
@Service
public class MarkdownService {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownService() {
        List<org.commonmark.Extension> extensions = Arrays.asList(
                TablesExtension.create(),
                StrikethroughExtension.create(),
                AutolinkExtension.create(),
                TaskListItemsExtension.create()
        );
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(false)
                .build();
    }

    /**
     * 将 Markdown 文本渲染为 HTML
     */
    public String render(String markdown) {
        if (markdown == null || markdown.isEmpty()) return "";
        try {
            Node document = parser.parse(markdown);
            return renderer.render(document);
        } catch (Exception e) {
            log.error("[Markdown渲染失败]", e);
            return markdown;
        }
    }

    /**
     * 提取纯文本摘要（用于搜索预览），去掉 HTML 标签
     */
    public String extractSummary(String markdown, int maxLen) {
        String html = render(markdown);
        String text = Jsoup.clean(html, Safelist.none());
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen) + "...";
    }

    /**
     * XSS 过滤 HTML 内容（用于评论、描述等用户输入）
     */
    public String sanitize(String html) {
        if (html == null) return "";
        return Jsoup.clean(html, Safelist.relaxed()
                .addTags("pre", "code", "kbd", "del", "ins", "strike")
                .addAttributes("pre", "class")
                .addAttributes("code", "class")
                .addAttributes(":all", "id", "name")
                .preserveRelativeLinks(true));
    }
}
