package com.demo.mapper;

import com.demo.entity.TreeHoleReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TreeHoleReplyMapper {

    List<TreeHoleReply> listByTreeHoleId(@Param("treeHoleId") Integer treeHoleId);

    TreeHoleReply getById(@Param("replyId") Integer replyId);

    int create(TreeHoleReply reply);

    int delete(@Param("replyId") Integer replyId);

    int deleteByTreeHoleId(@Param("treeHoleId") Integer treeHoleId);

    int updateLikeCount(@Param("replyId") Integer replyId, @Param("likeCount") Integer likeCount);
}
