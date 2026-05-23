package com.dockit.domain.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.ResultCode;
import com.dockit.domain.blog.entity.Blog;
import com.dockit.domain.blog.mapper.BlogMapper;
import com.dockit.domain.blog.service.BlogService;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.infra.markdown.MarkdownService;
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
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements BlogService {

    private final MarkdownService markdownService;
    private final MemberMapper memberMapper;

    private void enrichCreateName(List<Blog> blogs) {
        if (blogs == null || blogs.isEmpty()) return;
        Set<Integer> memberIds = blogs.stream()
                .filter(b -> b.getMemberId() != null)
                .map(b -> b.getMemberId().intValue())
                .collect(Collectors.toSet());
        if (memberIds.isEmpty()) return;
        Map<Integer, String> nameMap = memberMapper.selectList(
                new LambdaQueryWrapper<Member>().in(Member::getMemberId, memberIds))
                .stream().collect(Collectors.toMap(Member::getMemberId,
                        m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getAccount()));
        blogs.forEach(b -> {
            if (b.getMemberId() != null) b.setCreateName(nameMap.get(b.getMemberId().intValue()));
        });
    }

    @Override
    public IPage<Blog> listPublic(int page, int size, String keyword) {
        LambdaQueryWrapper<Blog> q = new LambdaQueryWrapper<Blog>().eq(Blog::getBlogStatus, "public");
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(Blog::getBlogTitle, keyword).or().like(Blog::getBlogContent, keyword));
        }
        IPage<Blog> result = this.page(new Page<>(page, size), q.orderByDesc(Blog::getCreateTime));
        enrichCreateName(result.getRecords());
        return result;
    }

    @Override
    public IPage<Blog> listByMember(Long memberId, int page, int size) {
        return this.page(new Page<>(page, size),
                new LambdaQueryWrapper<Blog>().eq(Blog::getMemberId, memberId)
                        .orderByDesc(Blog::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Blog createBlog(Long memberId, String title, String content, Integer isOpen) {
        Blog blog = new Blog();
        blog.setMemberId(memberId);
        blog.setBlogTitle(title);
        blog.setBlogContent(content);
        blog.setBlogRelease(markdownService.render(content));
        blog.setBlogStatus(isOpen != null && isOpen == 1 ? "public" : "private");
        blog.setVersion(System.currentTimeMillis());
        blog.setCreateTime(java.time.LocalDateTime.now());
        blog.setModifyTime(java.time.LocalDateTime.now());
        this.save(blog);
        return blog;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBlog(Long memberId, Long blogId, String title, String content, Integer isOpen) {
        Blog blog = this.getById(blogId);
        if (blog == null || !blog.getMemberId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (StringUtils.hasText(title)) blog.setBlogTitle(title);
        if (content != null) {
            blog.setBlogContent(content);
            blog.setBlogRelease(markdownService.render(content));
        }
        if (isOpen != null) blog.setBlogStatus(isOpen == 1 ? "public" : "private");
        blog.setModifyTime(java.time.LocalDateTime.now());
        this.updateById(blog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBlog(Long memberId, Long blogId, boolean isAdmin) {
        Blog blog = this.getById(blogId);
        if (blog == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (!isAdmin && !blog.getMemberId().equals(memberId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(blogId);
    }

    @Override
    public Blog getDetail(Long blogId) {
        Blog blog = this.getById(blogId);
        if (blog == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return blog;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Blog saveBlogSetting(Long memberId, Long blogId, String title, String identify,
                                Integer blogType, String status, String password, String excerpt) {
        Blog blog;
        if (blogId != null && blogId > 0) {
            blog = this.getById(blogId);
            if (blog == null) throw new BusinessException(ResultCode.NOT_FOUND);
            if (!blog.getMemberId().equals(memberId)) throw new BusinessException(ResultCode.FORBIDDEN);
        } else {
            blog = new Blog();
            blog.setMemberId(memberId);
            blog.setVersion(System.currentTimeMillis());
            blog.setCreateTime(java.time.LocalDateTime.now());
            blog.setModifyTime(java.time.LocalDateTime.now());
            String ident = StringUtils.hasText(identify) ? identify
                    : "post-" + System.nanoTime();
            blog.setBlogIdentify(ident);
        }
        blog.setBlogTitle(title);
        if (blogType != null) blog.setBlogType(blogType);
        if (StringUtils.hasText(status)) blog.setBlogStatus(status);
        if ("password".equals(status) && StringUtils.hasText(password)) blog.setPassword(password);
        if (excerpt != null) blog.setBlogExcerpt(excerpt);
        blog.setModifyTime(java.time.LocalDateTime.now());
        if (blogId != null && blogId > 0) {
            this.updateById(blog);
        } else {
            this.save(blog);
        }
        return blog;
    }

    @Override
    public Blog getPrevious(Integer blogId) {
        return this.getOne(new LambdaQueryWrapper<Blog>()
                .eq(Blog::getBlogStatus, "public")
                .lt(Blog::getBlogId, blogId)
                .orderByDesc(Blog::getBlogId)
                .last("LIMIT 1"), false);
    }

    @Override
    public Blog getNext(Integer blogId) {
        return this.getOne(new LambdaQueryWrapper<Blog>()
                .eq(Blog::getBlogStatus, "public")
                .gt(Blog::getBlogId, blogId)
                .orderByAsc(Blog::getBlogId)
                .last("LIMIT 1"), false);
    }
}
