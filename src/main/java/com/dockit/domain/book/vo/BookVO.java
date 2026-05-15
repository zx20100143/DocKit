package com.dockit.domain.book.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookVO {
    private Long id;
    private String bookName;
    private String identify;
    private String description;
    private String cover;
    private String theme;
    private String editor;
    private Integer privatelyOwned;
    private Integer docCount;
    private Integer autoRelease;
    private String commentStatus;
    private String label;
    private Long ownerId;
    private String ownerName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    /** 当前登录用户在此知识库的角色 */
    private Integer roleId;
}
