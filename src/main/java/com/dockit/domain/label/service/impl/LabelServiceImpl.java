package com.dockit.domain.label.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.domain.label.entity.Label;
import com.dockit.domain.label.mapper.LabelMapper;
import com.dockit.domain.label.service.LabelService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LabelServiceImpl extends ServiceImpl<LabelMapper, Label> implements LabelService {

    @Override
    @Cacheable("label:all")
    public List<Label> listAll() {
        return this.list();
    }

    @Override
    @CacheEvict(value = "label:all", allEntries = true)
    public Label createLabel(String labelName, String labelColor) {
        Label label = new Label();
        label.setLabelName(labelName);
        label.setBookCount(0);
        this.save(label);
        return label;
    }

    @Override
    @CacheEvict(value = "label:all", allEntries = true)
    public void deleteLabel(Long id) {
        this.removeById(id);
    }
}
