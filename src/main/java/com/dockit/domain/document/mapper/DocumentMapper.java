package com.dockit.domain.document.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dockit.domain.document.entity.Document;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
public interface DocumentMapper extends BaseMapper<Document> {
    @Select("SELECT * FROM md_documents WHERE book_id=#{bookId} ORDER BY order_sort ASC")
    List<Document> findByBookId(@Param("bookId") Long bookId);

    @Select("SELECT * FROM md_documents WHERE book_id=#{bookId} AND identify=#{identify} LIMIT 1")
    Document findByBookIdAndIdentify(@Param("bookId") Long bookId, @Param("identify") String identify);
}
