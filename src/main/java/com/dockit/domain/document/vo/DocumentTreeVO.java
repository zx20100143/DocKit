package com.dockit.domain.document.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DocumentTreeVO {
    private Long id;
    private String docName;
    private String identify;
    private Long parentId;
    private Integer orderSort;
    private Integer isOpen;
    private List<DocumentTreeVO> children = new ArrayList<>();
}
