package com.dockit.domain.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 企业微信账号 - 对应 Go md_workweixin_accounts */
@Data
@TableName("md_workweixin_accounts")
public class WorkweixinAccount {
    @TableId(value = "user_db_id", type = IdType.AUTO)
    private Integer userDbId;
    private Integer memberId;
    private String workweixinUserId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer createAt;
    private LocalDateTime lastLoginTime;
}