package com.dockit.domain.search.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 搜索结果 DTO - 对应 Go DocumentSearchResult
 * 统一封装文档、项目、文章三种类型的搜索结果
 */
@Data
public class SearchResultDTO {
    private Integer documentId;
    /** 文档名/项目名/文章标题 */
    private String documentName;
    /** 唯一标识 */
    private String identify;
    /** 摘要描述（文档正文片段、项目描述、文章摘要）*/
    private String description;
    /** 作者账号 */
    private String author;
    private LocalDateTime modifyTime;
    private LocalDateTime createTime;
    private Integer bookId;
    /** 来源知识库名称 */
    private String bookName;
    /** 来源知识库标识 */
    private String bookIdentify;
    /** 结果类型：document / book / blog */
    private String searchType;
}
