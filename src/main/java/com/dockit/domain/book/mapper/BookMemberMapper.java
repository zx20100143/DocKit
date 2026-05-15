package com.dockit.domain.book.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dockit.domain.book.entity.BookMember;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
public interface BookMemberMapper extends BaseMapper<BookMember> {
    @Select("SELECT role_id FROM md_relationship WHERE book_id=#{bookId} AND member_id=#{memberId} LIMIT 1")
    Integer findRole(@Param("bookId") Long bookId, @Param("memberId") Long memberId);
}
