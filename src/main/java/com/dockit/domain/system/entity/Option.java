package com.dockit.domain.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/** 系统配置 - 对应 Go md_options */
@Data
@TableName("md_options")
public class Option {
    @TableId(value = "option_id", type = IdType.AUTO)
    private Integer optionId;
    private String optionTitle;
    private String optionName;
    private String optionValue;
    private String remark;
}