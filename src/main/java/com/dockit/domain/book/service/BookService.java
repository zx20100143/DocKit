package com.dockit.domain.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.entity.BookMember;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface BookService extends IService<Book> {
    /** 创建知识库 */
    Book createBook(Long memberId, String bookName, String identify, String description,
                    String editor, Integer privatelyOwned, Integer itemId);

    /** 更新知识库基本信息 */
    void updateBook(Long memberId, String identify, Book updateData);

    /** 删除知识库（逻辑删除） */
    void deleteBook(Long memberId, String identify);

    /** 获取知识库 by identify */
    Book getByIdentify(String identify);

    /** 公开知识库列表 */
    IPage<Book> listPublicBooks(int page, int size, String keyword, Long itemId);

    /** 管理员查询所有知识库（包括私有） */
    IPage<Book> listAllBooks(int page, int size, String keyword);

    /** 首页知识库列表：公开 + 登录用户参与的私有书（对齐 Go 版 FindForHomeToPager） */
    IPage<Book> listBooksForHome(Long memberId, int page, int size, String keyword);

    /** 我的知识库（包含参与的） */
    IPage<Book> listMyBooks(Long memberId, int page, int size);

    /** 批量发布所有文档（Markdown -> HTML，异步） */
    void releaseBook(Long memberId, String identify);

    /** 添加成员到知识库 */
    void addMember(Long memberId, String identify, Long targetMemberId, Integer roleId);

    /** 移除成员 */
    void removeMember(Long memberId, String identify, Long targetMemberId);

    /** 修改成员角色 */
    void changeMemberRole(Long memberId, String identify, Long targetMemberId, Integer roleId);

    /** 获取知识库成员列表 */
    List<BookMember> getMembers(String identify);

    /** 获取当前用户在指定知识库的角色，null 表示无权限 */
    Integer getMemberRole(Long memberId, String identify);

    /** 文档排序 */
    void sortDocuments(String identify, List<Long> docIds, List<Long> parentIds, List<Integer> sorts);

    /** 按项目空间列出书 */
    List<Book> listByItemset(Long itemsetId, Long memberId);

    /** 设置知识库封面 */
    void updateCover(Long memberId, String identify, String coverPath);

    /** 为书籍填充创建者账号等信息 */
    void enrichBook(Book book);

    /** 转让项目给指定账号的用户 */
    void transferBook(Long memberId, String identify, String targetAccount);
    /** 按标签查找公开知识库 */
    IPage<Book> listByLabel(String labelName, int page, int size, Long memberId);

    /** 复制知识库（仅创始人可操作，复制书籍本体和文档树） */
    Book copyBook(Long memberId, String identify);

    /** 从 zip 文件导入知识库 */
    Book importBook(Long memberId, String bookName, String identify, String description,
                    Integer privatelyOwned, MultipartFile file) throws Exception;
}
