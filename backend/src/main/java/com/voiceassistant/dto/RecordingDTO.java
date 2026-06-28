package com.voiceassistant.dto;

import lombok.Data;

@Data
public class RecordingDTO {
    private Long id;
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
    private String createTime;
    private String updateTime;
}
