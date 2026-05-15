package com.dockit.domain.itemset.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.itemset.entity.Itemset;

public interface ItemsetService extends IService<Itemset> {
    IPage<Itemset> listAll(int page, int size);
    Itemset createItemset(Long memberId, String itemsetName, String description, String cover);
    void updateItemset(Long memberId, Long id, String itemsetName, String description, String cover);
    void deleteItemset(Long memberId, Long id, boolean isAdmin);
    java.util.List<java.util.Map<String, Object>> searchForSelect2(String q);
}
