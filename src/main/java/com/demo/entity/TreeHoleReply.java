package com.demo.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TreeHoleReply {
    private Integer replyId;

    @NotBlank(message = "回复内容不能为空")
    @Size(min = 1, max = 500, message = "回复内容长度在 1 到 500 个字符")
    private String content;

    private String userName;
    private Integer treeHoleId;
    private Integer parentReplyId;
    private Integer likeCount;
    private LocalDateTime createTime;
}
