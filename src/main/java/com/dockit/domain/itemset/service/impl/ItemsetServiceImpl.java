package com.dockit.domain.itemset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.mapper.BookMapper;
import com.dockit.domain.itemset.entity.Itemset;
import com.dockit.domain.itemset.mapper.ItemsetMapper;
import com.dockit.domain.itemset.service.ItemsetService;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemsetServiceImpl extends ServiceImpl<ItemsetMapper, Itemset> implements ItemsetService {

    private final MemberMapper memberMapper;
    private final BookMapper bookMapper;

    private void enrichItems(List<Itemset> items) {
        if (items == null || items.isEmpty()) return;
        // 填充创建人名称
        Set<Integer> memberIds = items.stream()
                .filter(i -> i.getMemberId() != null)
                .map(i -> i.getMemberId().intValue())
                .collect(Collectors.toSet());
        Map<Integer, String> nameMap = memberIds.isEmpty() ? Map.of() :
                memberMapper.selectList(new LambdaQueryWrapper<Member>().in(Member::getMemberId, memberIds))
                        .stream().collect(Collectors.toMap(Member::getMemberId,
                                m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getAccount()));
        // 填充项目数量
        items.forEach(item -> {
            if (item.getMemberId() != null) item.setCreateName(nameMap.get(item.getMemberId().intValue()));
            Long count = bookMapper.selectCount(
                    new LambdaQueryWrapper<Book>().eq(Book::getItemId, item.getItemId()));
            item.setBookNumber(count == null ? 0 : count.intValue());
        });
    }

    @Override
    public IPage<Itemset> listAll(int page, int size) {
        IPage<Itemset> result = this.page(new Page<>(page, size));
        enrichItems(result.getRecords());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Itemset createItemset(Long memberId, String itemsetName, String description, String cover) {
        Itemset item = new Itemset();
        item.setOwnerId(memberId);
        item.setItemName(itemsetName);
        item.setDescription(description != null ? description : "");
        this.save(item);
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItemset(Long memberId, Long id, String itemsetName, String description, String cover) {
        Itemset item = this.getById(id);
        if (item == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (StringUtils.hasText(itemsetName)) item.setItemName(itemsetName);
        if (description != null) item.setDescription(description);
        
        this.updateById(item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItemset(Long memberId, Long id, boolean isAdmin) {
        Itemset item = this.getById(id);
        if (item == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (!isAdmin && !item.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(id);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> searchForSelect2(String q) {
        LambdaQueryWrapper<Itemset> wrapper = new LambdaQueryWrapper<>();
        if (q != null && !q.isEmpty()) {
            wrapper.like(Itemset::getItemName, q);
        }
        wrapper.last("LIMIT 20");
        return this.list(wrapper).stream().map(item -> {
            java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
            map.put("id", item.getItemId());
            map.put("text", item.getItemName());
            return map;
        }).collect(java.util.stream.Collectors.toList());
    }
}
