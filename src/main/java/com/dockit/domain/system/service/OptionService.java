package com.dockit.domain.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.system.entity.Option;
import java.util.Map;

public interface OptionService extends IService<Option> {
    String getValue(String name, String defaultValue);
    Map<String, String> getAllAsMap();
    void setValue(String name, String value);
    boolean isEnableRegister();
    boolean isEnableAnonymous();
    boolean isEnableComment();
}
