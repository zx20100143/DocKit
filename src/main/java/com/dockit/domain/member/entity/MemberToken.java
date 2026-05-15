package com.dockit.domain.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 用户Token（邮件验证/密码重置）- 对应 Go md_member_token */
@Data
@TableName("md_member_token")
public class MemberToken {
    @TableId(value = "token_id", type = IdType.AUTO)
    private Integer tokenId;
    private Integer memberId;
    private String token;
    private String email;
    private Integer isValid;
    private LocalDateTime validTime;
    private LocalDateTime sendTime;
}