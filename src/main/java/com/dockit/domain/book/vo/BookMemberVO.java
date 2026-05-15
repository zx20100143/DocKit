package com.dockit.domain.book.vo;

import lombok.Data;

/**
 * 知识库成员视图对象 - 包含成员账号信息，供模板渲染
 */
@Data
public class BookMemberVO {
    private Long memberId;
    private String account;
    private String realName;
    private String avatar;
    /** 0创建者, 1管理员, 2编辑者, 3观察者 */
    private Integer roleId;
}