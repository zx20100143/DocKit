package com.dockit.domain.template.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.template.entity.MdTemplate;
import com.dockit.domain.template.mapper.TemplateMapper;
import com.dockit.domain.template.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TemplateServiceImpl extends ServiceImpl<TemplateMapper, MdTemplate> implements TemplateService {

    @Override
    public List<MdTemplate> listByMember(Long memberId) {
        return this.list(new LambdaQueryWrapper<MdTemplate>()
                .eq(MdTemplate::getMemberId, memberId).or().eq(MdTemplate::getIsGlobal, 1));
    }

    @Override
    public MdTemplate createTemplate(Long memberId, String templateName, String content, Integer isOpen) {
        MdTemplate tpl = new MdTemplate();
        tpl.setMemberId(memberId == null ? null : memberId.intValue());
        tpl.setTemplateName(templateName);
        tpl.setTemplateContent(content);
        tpl.setIsGlobal(isOpen != null ? isOpen : 0);
        tpl.setVersion(System.currentTimeMillis());
        this.save(tpl);
        return tpl;
    }

    @Override
    public void deleteTemplate(Long memberId, Long id, boolean isAdmin) {
        MdTemplate tpl = this.getById(id);
        if (tpl == null) throw new BusinessException(ResultCode.NOT_FOUND);
        Long tplMemberId = tpl.getMemberId() == null ? null : tpl.getMemberId().longValue();
        if (!isAdmin && !memberId.equals(tplMemberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(id);
    }
}
