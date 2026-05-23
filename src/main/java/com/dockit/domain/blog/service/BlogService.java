package com.dockit.domain.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dockit.domain.blog.entity.Blog;

public interface BlogService extends IService<Blog> {
    /** 列出公开博客（status=1 已发布） */
    IPage<Blog> listPublic(int page, int size, String keyword);
    IPage<Blog> listByMember(Long memberId, int page, int size);
    Blog createBlog(Long memberId, String title, String content, Integer status);
    void updateBlog(Long memberId, Long blogId, String title, String content, Integer status);
    void deleteBlog(Long memberId, Long blogId, boolean isAdmin);
    Blog getDetail(Long blogId);
    /** 创建或更新文章设置（blogId=null 表示新建） */
    Blog saveBlogSetting(Long memberId, Long blogId, String title, String identify,
                         Integer blogType, String status, String password, String excerpt);
    /** 上一篇（id小于当前，取最大） */
    Blog getPrevious(Integer blogId);
    /** 下一篇（id大于当前，取最小） */
    Blog getNext(Integer blogId);
}
