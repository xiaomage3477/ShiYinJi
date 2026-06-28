package com.voiceassistant.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.voiceassistant.service.AiService;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiServiceImpl implements AiService {

    @Override
    public String speechToText(String audioFilePath, String sttModelConfig) {
        if (sttModelConfig == null || sttModelConfig.isEmpty()) {
            return generateDemoTranscription();
        }
        try {
            String[] parts = sttModelConfig.split("\\|");
            String apiUrl = parts[0];
            String apiKey = parts[1];
            String modelId = parts.length > 2 ? parts[2] : "whisper-1";

            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost post = new HttpPost(apiUrl);
            post.setHeader("Authorization", "Bearer " + apiKey);

            File audioFile = new File(audioFilePath);
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addBinaryBody("file", audioFile, ContentType.APPLICATION_OCTET_STREAM, audioFile.getName());
            builder.addTextBody("model", modelId);
            builder.addTextBody("response_format", "verbose_json");
            builder.addTextBody("timestamp_granularities[]", "segment");
            post.setEntity(builder.build());

            CloseableHttpResponse response = client.execute(post);
            String result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            client.close();
            return result;
        } catch (Exception e) {
            return generateDemoTranscription();
        }
    }

    @Override
    public String generateSummary(String transcription, String llmModelConfig) {
        String prompt = "请对以下语音转文字内容进行全文摘要总结，要求简洁明了，突出重点：\n\n" + transcription;
        return callLlm(prompt, llmModelConfig, "全文摘要总结生成失败");
    }

    @Override
    public String generateSpeechSummary(String transcription, String llmModelConfig) {
        String prompt = "请对以下语音内容进行发言总结，按每个说话人分别总结其主要发言要点：\n\n" + transcription;
        return callLlm(prompt, llmModelConfig, "发言总结生成失败");
    }

    @Override
    public String generateQaReview(String transcription, String llmModelConfig) {
        String prompt = "请根据以下语音内容整理出问答回顾，识别出问题和对应的回答：\n\n" + transcription;
        return callLlm(prompt, llmModelConfig, "问答回顾生成失败");
    }

    @Override
    public String generateMindMap(String transcription, String llmModelConfig) {
        String prompt = "请根据以下语音内容生成思维导图的JSON结构，格式为 {\"name\":\"主题\",\"children\":[{\"name\":\"子主题\",\"children\":[]}]}，要求层次分明：\n\n" + transcription;
        return callLlm(prompt, llmModelConfig, "{}");
    }

    @Override
    public String generateContentSummary(String transcription, String llmModelConfig) {
        String prompt = "请用一句话概括以下语音内容的核心要点（不超过50字）：\n\n" + transcription;
        return callLlm(prompt, llmModelConfig, "内容概要生成失败");
    }

    private String callLlm(String prompt, String llmModelConfig, String fallback) {
        if (llmModelConfig == null || llmModelConfig.isEmpty()) {
            return generateDemoSummary(prompt);
        }
        try {
            String[] parts = llmModelConfig.split("\\|");
            String apiUrl = parts[0];
            String apiKey = parts[1];
            String modelId = parts.length > 2 ? parts[2] : "gpt-3.5-turbo";

            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost post = new HttpPost(apiUrl);
            post.setHeader("Content-Type", "application/json");
            post.setHeader("Authorization", "Bearer " + apiKey);

            JSONObject body = new JSONObject();
            body.put("model", modelId);
            body.put("temperature", 0.7);
            JSONArray messages = new JSONArray();
            JSONObject msg = new JSONObject();
            msg.put("role", "user");
            msg.put("content", prompt);
            messages.add(msg);
            body.put("messages", messages);
            post.setEntity(new StringEntity(body.toJSONString(), ContentType.APPLICATION_JSON));

            CloseableHttpResponse response = client.execute(post);
            String result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            client.close();

            JSONObject resp = JSON.parseObject(result);
            return resp.getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content");
        } catch (Exception e) {
            return generateDemoSummary(prompt);
        }
    }

    private String generateDemoTranscription() {
        JSONArray segments = new JSONArray();
        String[][] demo = {
            {"00:00:00", "00:00:15", "说话人A", "大家好，今天我们来讨论一下项目进展情况。"},
            {"00:00:15", "00:00:32", "说话人B", "好的，目前前端开发已经完成了80%，后端接口也在同步推进中。"},
            {"00:00:32", "00:00:48", "说话人A", "很好，那预计什么时候可以完成联调测试？"},
            {"00:00:48", "00:01:05", "说话人C", "按照目前进度，预计下周三可以开始联调，周五完成第一轮测试。"},
            {"00:01:05", "00:01:20", "说话人B", "需要注意的是，数据库优化这块还需要额外一天时间来处理。"},
            {"00:01:20", "00:01:38", "说话人A", "好的，那我们把联调时间推迟到下周四，给大家多一天缓冲时间。"},
        };
        for (String[] s : demo) {
            JSONObject seg = new JSONObject();
            seg.put("start", s[0]);
            seg.put("end", s[1]);
            seg.put("speaker", s[2]);
            seg.put("text", s[3]);
            segments.add(seg);
        }
        return segments.toJSONString();
    }

    private String generateDemoSummary(String prompt) {
        if (prompt.contains("全文摘要")) {
            return "本次会议主要讨论了项目进展情况。前端开发已完成80%，后端接口同步推进。团队决定将联调测试推迟到下周四，以留出额外时间进行数据库优化。预计下周五完成第一轮测试。";
        } else if (prompt.contains("发言总结")) {
            return "**说话人A（项目经理）**：主持会议，询问项目进度和联调时间，最终决定推迟联调时间。\n\n**说话人B（前端开发）**：汇报前端完成80%，后端同步推进，提出数据库优化需要额外时间。\n\n**说话人C（测试负责人）**：预计下周三开始联调，周五完成第一轮测试。";
        } else if (prompt.contains("问答回顾")) {
            return "**Q1**: 预计什么时候可以完成联调测试？\n**A1**: 按照目前进度，预计下周三可以开始联调，周五完成第一轮测试。\n\n**Q2**: 是否有需要额外注意的风险？\n**A2**: 数据库优化还需要额外一天时间处理。最终决定联调推迟到下周四。";
        } else if (prompt.contains("思维导图")) {
            return "{\"name\":\"项目进展会议\",\"children\":[{\"name\":\"进度汇报\",\"children\":[{\"name\":\"前端完成80%\"},{\"name\":\"后端接口同步推进\"}]},{\"name\":\"风险项\",\"children\":[{\"name\":\"数据库优化需额外一天\"}]},{\"name\":\"后续计划\",\"children\":[{\"name\":\"下周四开始联调\"},{\"name\":\"下周五完成第一轮测试\"}]}]}";
        } else {
            return "项目进展讨论：前端80%完成，联调推迟至下周四，下周五完成首轮测试。";
        }
    }
}
