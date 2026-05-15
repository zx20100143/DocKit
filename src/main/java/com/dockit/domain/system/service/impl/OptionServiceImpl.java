package com.dockit.domain.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.constant.DocKitConst;
import com.dockit.domain.system.entity.Option;
import com.dockit.domain.system.mapper.OptionMapper;
import com.dockit.domain.system.service.OptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OptionServiceImpl extends ServiceImpl<OptionMapper, Option> implements OptionService {

    @Override
    @Cacheable(value = "option", key = "#name")
    public String getValue(String name, String defaultValue) {
        String val = baseMapper.findValueByName(name);
        return val != null ? val : defaultValue;
    }

    @Override
    public Map<String, String> getAllAsMap() {
        List<Option> list = this.list();
        Map<String, String> map = new HashMap<>();
        for (Option opt : list) {
            map.put(opt.getOptionName().toUpperCase(), opt.getOptionValue());
        }
        return map;
    }

    @Override
    @CacheEvict(value = "option", key = "#name")
    public void setValue(String name, String value) {
        Option existing = this.getOne(
                new LambdaQueryWrapper<Option>().eq(Option::getOptionName, name));
        if (existing == null) {
            Option opt = new Option();
            opt.setOptionName(name);
            opt.setOptionValue(value);
            this.save(opt);
        } else {
            existing.setOptionValue(value);
            this.updateById(existing);
        }
    }

    @Override
    public boolean isEnableRegister() {
        return "1".equals(getValue(DocKitConst.OPT_ENABLE_REGISTER, "1"));
    }

    @Override
    public boolean isEnableAnonymous() {
        return "1".equals(getValue(DocKitConst.OPT_ENABLE_ANONYMOUS, "1"));
    }

    @Override
    public boolean isEnableComment() {
        return "1".equals(getValue(DocKitConst.OPT_ENABLE_COMMENT, "1"));
    }
}
