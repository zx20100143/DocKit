package com.dockit.domain.template.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.template.entity.MdTemplate;

import java.util.List;

public interface TemplateService extends IService<MdTemplate> {
    List<MdTemplate> listByMember(Long memberId);
    MdTemplate createTemplate(Long memberId, String templateName, String content, Integer isOpen);
    void deleteTemplate(Long memberId, Long id, boolean isAdmin);
}
