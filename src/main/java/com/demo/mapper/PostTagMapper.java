package com.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PostTagMapper {

    /**
     * 插入帖子-标签关联
     */
    int insert(@Param("tieId") Integer tieId, @Param("tagId") Integer tagId);

    /**
     * 删除帖子的所有标签关联
     */
    int deleteByTieId(@Param("tieId") Integer tieId);

    /**
     * 查询标签下的帖子ID列表（分页）
     */
    List<Integer> findTieIdsByTagId(@Param("tagId") Integer tagId,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    /**
     * 统计标签下的帖子数
     */
    int countByTagId(@Param("tagId") Integer tagId);
}
