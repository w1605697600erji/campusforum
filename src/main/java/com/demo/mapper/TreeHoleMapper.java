package com.demo.mapper;

import com.demo.entity.TreeHolePost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TreeHoleMapper {

    List<TreeHolePost> list(@Param("offset") Integer offset, @Param("limit") Integer limit);

    TreeHolePost getById(@Param("id") Integer id);

    int create(TreeHolePost post);

    int delete(@Param("id") Integer id);

    int count();

    int updateViewCount(@Param("id") Integer id);

    int updateLikeCount(@Param("id") Integer id, @Param("likeCount") Integer likeCount);
}
