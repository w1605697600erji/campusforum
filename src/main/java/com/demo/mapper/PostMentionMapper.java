package com.demo.mapper;

import com.demo.entity.PostMention;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PostMentionMapper {

    /**
     * 插入提及记录
     */
    int insert(PostMention mention);

    /**
     * 查询用户的提及列表（分页）
     */
    List<PostMention> findByMentionedUser(@Param("userName") String userName,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    /**
     * 统计用户被提及总数
     */
    int countByMentionedUser(@Param("userName") String userName);

    /**
     * 统计用户未读提及数
     */
    int countUnreadByMentionedUser(@Param("userName") String userName);

    /**
     * 标记提及为已读
     */
    int markAsRead(@Param("mentionId") Integer mentionId);
}
