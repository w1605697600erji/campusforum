package com.demo.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ReplyTreeDTO {
    private Integer replyId;
    private String replyContent;
    private LocalDateTime replyCreateTime;
    private String userName;
    private Integer tieId;
    private Integer parentReplyId;
    private Integer likeCount;
    private List<ReplyTreeDTO> children = new ArrayList<>();

    public ReplyTreeDTO() {}

    public ReplyTreeDTO(Integer replyId, String replyContent, LocalDateTime replyCreateTime,
                        String userName, Integer tieId, Integer parentReplyId, Integer likeCount) {
        this.replyId = replyId;
        this.replyContent = replyContent;
        this.replyCreateTime = replyCreateTime;
        this.userName = userName;
        this.tieId = tieId;
        this.parentReplyId = parentReplyId;
        this.likeCount = likeCount;
    }

    /**
     * 从 Reply 实体转换
     */
    public static ReplyTreeDTO fromReply(com.demo.entity.Reply reply) {
        ReplyTreeDTO dto = new ReplyTreeDTO();
        dto.setReplyId(reply.getReplyId());
        dto.setReplyContent(reply.getReplyContent());
        dto.setReplyCreateTime(reply.getReplyCreateTime());
        dto.setUserName(reply.getUserName());
        dto.setTieId(reply.getTieId());
        dto.setParentReplyId(reply.getParentReplyId());
        dto.setLikeCount(reply.getLikeCount());
        return dto;
    }

    /**
     * 添加子回复
     */
    public void addChild(ReplyTreeDTO child) {
        this.children.add(child);
    }
}
