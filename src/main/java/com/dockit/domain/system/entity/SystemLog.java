package com.dockit.domain.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 系统日志 - 对应 Go md_logs */
@Data
@TableName("md_logs")
public class SystemLog {
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;
    private Integer memberId;
    private String category;
    private String content;
    private String originalData;
    private String presentData;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private String userAgent;
    private String ipAddress;
}