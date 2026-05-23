package com.dockit.domain.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** 用户 - 对应 Go md_members */
@Data
@TableName("md_members")
public class Member implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @TableId(value = "member_id", type = IdType.AUTO)
    private Integer memberId;
    private String account;
    private String realName;
    @TableField(select = false)
    private String password;
    private String authMethod;
    private String description;
    private String email;
    private String phone;
    private String avatar;
    private Integer role;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer createAt;
    private LocalDateTime lastLoginTime;

    // ===== 兼容别名 =====
    public Long getId() { return memberId == null ? null : memberId.longValue(); }
    public void setId(Long id) { this.memberId = id == null ? null : id.intValue(); }
    public Integer getIsDeleted() { return 0; }
    public void setIsDeleted(Integer v) { /* Go版无此字段 */ }
}