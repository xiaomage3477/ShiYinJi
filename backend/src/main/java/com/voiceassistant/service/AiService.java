package com.voiceassistant.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public interface AiService {
    String speechToText(String audioFilePath, String sttModelConfig);
    String generateSummary(String transcription, String llmModelConfig);
    String generateSpeechSummary(String transcription, String llmModelConfig);
    String generateQaReview(String transcription, String llmModelConfig);
    String generateMindMap(String transcription, String llmModelConfig);
    String generateContentSummary(String transcription, String llmModelConfig);
}
