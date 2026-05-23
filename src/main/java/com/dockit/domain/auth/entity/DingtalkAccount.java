package com.dockit.domain.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 钉钉账号 - 对应 Go md_dingtalk_accounts */
@Data
@TableName("md_dingtalk_accounts")
public class DingtalkAccount {
    @TableId(value = "user_db_id", type = IdType.AUTO)
    private Integer userDbId;
    private Integer memberId;
    private String dingtalkUserId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer createAt;
    private LocalDateTime lastLoginTime;
}