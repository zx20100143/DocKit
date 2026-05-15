package com.dockit.domain.document.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.document.entity.Document;
import com.dockit.domain.document.entity.DocumentHistory;
import com.dockit.domain.document.vo.DocumentTreeVO;

import java.util.List;

public interface DocumentService extends IService<Document> {
    /** 创建文档（含自动生成 identify） */
    Document createDocument(Long memberId, Long bookId, Long parentId, String docName);

    /** 保存文档内容 */
    Document saveDocument(Long memberId, Long docId, String docName, String markdown,
                          String content, String markdownTheme);

    /** 删除文档 */
    void deleteDocument(Long memberId, Long docId, Long bookId);

    /** 获取文档内容 */
    Document getContent(Long docId);

    /** 获取文档树（按知识库） */
    List<DocumentTreeVO> getDocumentTree(Long bookId);

    /** 搜索文档（全文检索） */
    IPage<Document> search(Long bookId, String keyword, int page, int size);

    /** 获取历史版本列表 */
    IPage<DocumentHistory> getHistory(Long docId, int page, int size);

    /** 回滚到历史版本 */
    void rollback(Long memberId, Long docId, Long historyId);

    /** 发布单个文档（markdown -> release） */
    void releaseDocument(Long docId);

    /** 根据 bookId 和 identify 查找文档 */
    Document findByBookAndIdentify(Long bookId, String identify);

    /** 增加阅读量 */
    void incrementViewCount(Long docId);

    /** 在知识库内全文搜索 */
    List<Document> searchInBook(Long bookId, String keyword);
}
