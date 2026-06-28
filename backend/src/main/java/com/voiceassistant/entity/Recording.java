package com.voiceassistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
@TableName("recording")
public class Recording implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long folderId;
    private String title;
    private String filePath;
    private Long fileSize;
    private Integer duration;
    private String contentSummary;
    private String fullSummary;
    private String speechSummary;
    private String qaReview;
    private String mindMap;
    private String transcription;
    private Integer status;
    private Integer isImportant;
    private Integer isDeleted;
    private Date deletedTime;
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
