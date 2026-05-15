package com.dockit.domain.label.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.label.entity.Label;

import java.util.List;

public interface LabelService extends IService<Label> {
    List<Label> listAll();
    Label createLabel(String labelName, String labelColor);
    void deleteLabel(Long id);
}
