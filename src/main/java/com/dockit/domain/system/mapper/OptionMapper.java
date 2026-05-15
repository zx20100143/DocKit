package com.dockit.domain.system.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dockit.domain.system.entity.Option;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
public interface OptionMapper extends BaseMapper<Option> {
    @Select("SELECT option_value FROM md_options WHERE option_name=#{name} LIMIT 1")
    String findValueByName(@Param("name") String name);
}
