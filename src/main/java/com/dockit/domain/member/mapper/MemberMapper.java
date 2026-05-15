package com.dockit.domain.member.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dockit.domain.member.entity.Member;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
public interface MemberMapper extends BaseMapper<Member> {
    @Select("SELECT * FROM md_members WHERE (account = #{q} OR email = #{q}) LIMIT 1")
    Member findByAccountOrEmail(@Param("q") String accountOrEmail);
}
