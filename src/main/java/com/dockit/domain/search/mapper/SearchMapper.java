package com.dockit.domain.search.mapper;

import com.dockit.domain.search.dto.SearchResultDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 搜索 Mapper - 执行跨表 UNION ALL 搜索，对应 Go DocumentSearchResult.FindToPager
 */
@Mapper
public interface SearchMapper {

    // 已登录用户搜索：包含有权限的私有知识库
    String SEARCH_SQL_WITH_MEMBER = """
            SELECT * FROM (
              SELECT
                doc.document_id,
                doc.modify_time,
                doc.create_time,
                doc.document_name,
                doc.identify,
                SUBSTRING(doc.`release`, 1, 200) AS description,
                book.book_id,
                book.identify AS book_identify,
                book.book_name,
                mdmb.account AS author,
                'document' AS search_type
              FROM md_documents AS doc
                LEFT JOIN md_books AS book ON doc.book_id = book.book_id
                LEFT JOIN md_relationship AS rel ON book.book_id = rel.book_id AND rel.role_id = 0
                LEFT JOIN md_members AS mdmb ON rel.member_id = mdmb.member_id
                LEFT JOIN md_relationship AS rel1 ON doc.book_id = rel1.book_id AND rel1.member_id = #{memberId}
              WHERE book.status = 0
                AND (book.privately_owned = 0 OR rel1.relationship_id > 0)
                AND (doc.document_name LIKE #{keyword} OR doc.`release` LIKE #{keyword})
            UNION ALL
              SELECT
                book.book_id AS document_id,
                book.modify_time,
                book.create_time,
                book.book_name AS document_name,
                book.identify,
                book.description,
                book.book_id,
                book.identify AS book_identify,
                book.book_name,
                mdmb.account AS author,
                'book' AS search_type
              FROM md_books AS book
                LEFT JOIN md_relationship AS rel ON book.book_id = rel.book_id AND rel.role_id = 0
                LEFT JOIN md_members AS mdmb ON rel.member_id = mdmb.member_id
                LEFT JOIN md_relationship AS rel1 ON book.book_id = rel1.book_id AND rel1.member_id = #{memberId}
              WHERE book.status = 0
                AND (book.privately_owned = 0 OR rel1.relationship_id > 0)
                AND (book.book_name LIKE #{keyword} OR book.description LIKE #{keyword})
            UNION ALL
              SELECT
                blog.blog_id AS document_id,
                blog.modify_time,
                blog.create_time,
                blog.blog_title AS document_name,
                blog.blog_identify AS identify,
                SUBSTRING(blog.blog_release, 1, 200) AS description,
                0 AS book_id,
                blog.blog_identify AS book_identify,
                blog.blog_title AS book_name,
                mdmb.account AS author,
                'blog' AS search_type
              FROM md_blogs AS blog
                LEFT JOIN md_members AS mdmb ON blog.member_id = mdmb.member_id
              WHERE blog.blog_status = 'public'
                AND (blog.blog_release LIKE #{keyword} OR blog.blog_title LIKE #{keyword})
            ) AS union_table
            ORDER BY create_time DESC
            LIMIT #{size} OFFSET #{offset}
            """;

    String COUNT_SQL_WITH_MEMBER = """
            SELECT
              (SELECT COUNT(*) FROM md_documents doc
                LEFT JOIN md_books book ON doc.book_id = book.book_id
                LEFT JOIN md_relationship rel1 ON doc.book_id = rel1.book_id AND rel1.member_id = #{memberId}
               WHERE book.status = 0
                 AND (book.privately_owned = 0 OR rel1.relationship_id > 0)
                 AND (doc.document_name LIKE #{keyword} OR doc.`release` LIKE #{keyword})
              ) +
              (SELECT COUNT(*) FROM md_books book
                LEFT JOIN md_relationship rel1 ON book.book_id = rel1.book_id AND rel1.member_id = #{memberId}
               WHERE book.status = 0
                 AND (book.privately_owned = 0 OR rel1.relationship_id > 0)
                 AND (book.book_name LIKE #{keyword} OR book.description LIKE #{keyword})
              ) +
              (SELECT COUNT(*) FROM md_blogs blog
               WHERE blog.blog_status = 'public'
                 AND (blog.blog_release LIKE #{keyword} OR blog.blog_title LIKE #{keyword})
              ) AS total
            """;

    String SEARCH_SQL = """
            SELECT * FROM (
              SELECT
                doc.document_id,
                doc.modify_time,
                doc.create_time,
                doc.document_name,
                doc.identify,
                SUBSTRING(doc.`release`, 1, 200) AS description,
                book.book_id,
                book.identify AS book_identify,
                book.book_name,
                mdmb.account AS author,
                'document' AS search_type
              FROM md_documents AS doc
                LEFT JOIN md_books AS book ON doc.book_id = book.book_id
                LEFT JOIN md_relationship AS rel ON book.book_id = rel.book_id AND rel.role_id = 0
                LEFT JOIN md_members AS mdmb ON rel.member_id = mdmb.member_id
              WHERE book.privately_owned = 0
                AND book.status = 0
                AND (doc.document_name LIKE #{keyword} OR doc.`release` LIKE #{keyword})
            UNION ALL
              SELECT
                book.book_id AS document_id,
                book.modify_time,
                book.create_time,
                book.book_name AS document_name,
                book.identify,
                book.description,
                book.book_id,
                book.identify AS book_identify,
                book.book_name,
                mdmb.account AS author,
                'book' AS search_type
              FROM md_books AS book
                LEFT JOIN md_relationship AS rel ON book.book_id = rel.book_id AND rel.role_id = 0
                LEFT JOIN md_members AS mdmb ON rel.member_id = mdmb.member_id
              WHERE book.privately_owned = 0
                AND book.status = 0
                AND (book.book_name LIKE #{keyword} OR book.description LIKE #{keyword})
            UNION ALL
              SELECT
                blog.blog_id AS document_id,
                blog.modify_time,
                blog.create_time,
                blog.blog_title AS document_name,
                blog.blog_identify AS identify,
                SUBSTRING(blog.blog_release, 1, 200) AS description,
                0 AS book_id,
                blog.blog_identify AS book_identify,
                blog.blog_title AS book_name,
                mdmb.account AS author,
                'blog' AS search_type
              FROM md_blogs AS blog
                LEFT JOIN md_members AS mdmb ON blog.member_id = mdmb.member_id
              WHERE blog.blog_status = 'public'
                AND (blog.blog_release LIKE #{keyword} OR blog.blog_title LIKE #{keyword})
            ) AS union_table
            ORDER BY create_time DESC
            LIMIT #{size} OFFSET #{offset}
            """;

    String COUNT_SQL = """
            SELECT
              (SELECT COUNT(*) FROM md_documents doc
                LEFT JOIN md_books book ON doc.book_id = book.book_id
               WHERE book.privately_owned = 0 AND book.status = 0
                 AND (doc.document_name LIKE #{keyword} OR doc.`release` LIKE #{keyword})
              ) +
              (SELECT COUNT(*) FROM md_books book
               WHERE book.privately_owned = 0 AND book.status = 0
                 AND (book.book_name LIKE #{keyword} OR book.description LIKE #{keyword})
              ) +
              (SELECT COUNT(*) FROM md_blogs blog
               WHERE blog.blog_status = 'public'
                 AND (blog.blog_release LIKE #{keyword} OR blog.blog_title LIKE #{keyword})
              ) AS total
            """;

    @Select(SEARCH_SQL)
    List<SearchResultDTO> search(@Param("keyword") String keyword,
                                 @Param("size") int size,
                                 @Param("offset") int offset);

    @Select(COUNT_SQL)
    long count(@Param("keyword") String keyword);

    @Select(SEARCH_SQL_WITH_MEMBER)
    List<SearchResultDTO> searchWithMember(@Param("keyword") String keyword,
                                           @Param("memberId") long memberId,
                                           @Param("size") int size,
                                           @Param("offset") int offset);

    @Select(COUNT_SQL_WITH_MEMBER)
    long countWithMember(@Param("keyword") String keyword,
                         @Param("memberId") long memberId);
}
