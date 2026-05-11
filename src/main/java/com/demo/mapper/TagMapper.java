package com.demo.mapper;

import com.demo.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TagMapper {

    /**
     * 插入标签
     */
    int insert(Tag tag);

    /**
     * 根据名称查找标签
     */
    Tag findByName(@Param("tagName") String tagName);

    /**
     * 查询热门标签
     */
    List<Tag> findPopular(@Param("limit") int limit);

    /**
     * 查询帖子的所有标签
     */
    List<Tag> findByTieId(@Param("tieId") Integer tieId);

    /**
     * 帖子计数+1
     */
    int incrementPostCount(@Param("tagId") Integer tagId);

    /**
     * 帖子计数-1
     */
    int decrementPostCount(@Param("tagId") Integer tagId);
}
