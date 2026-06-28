package com.voiceassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voiceassistant.entity.ModelConfig;
import com.voiceassistant.entity.Recording;
import com.voiceassistant.mapper.ModelConfigMapper;
import com.voiceassistant.mapper.RecordingMapper;
import com.voiceassistant.service.AiService;
import com.voiceassistant.service.RecordingService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import javax.sound.sampled.*;

@Service
public class RecordingServiceImpl implements RecordingService {

    @Autowired
    private RecordingMapper recordingMapper;
    @Autowired
    private ModelConfigMapper modelConfigMapper;
    @Autowired
    private AiService aiService;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public Result<Recording> upload(Long userId, Long folderId, String title, MultipartFile file) {
        try {
            String dateDir = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String dir = uploadPath + File.separator + dateDir;
            File dirFile = new File(dir);
            if (!dirFile.exists()) dirFile.mkdirs();

            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + ext;
            String filePath = dir + File.separator + fileName;
            file.transferTo(new File(filePath));

            Recording recording = new Recording();
            recording.setUserId(userId);
            recording.setFolderId(folderId);
            recording.setTitle(title != null && !title.isEmpty() ? title : file.getOriginalFilename());
            recording.setFilePath(dateDir + "/" + fileName);
            recording.setFileSize(file.getSize());
            recording.setDuration(getAudioDuration(new File(filePath)));
            recording.setStatus(0);
            recording.setIsImportant(0);
            recording.setIsDeleted(0);
            recordingMapper.insert(recording);

            processRecording(recording.getId(), userId);
            return Result.success(recording);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @Override
    public Result<Recording> getById(Long userId, Long id) {
        Recording recording = recordingMapper.selectOne(
            new LambdaQueryWrapper<Recording>()
                .eq(Recording::getId, id)
                .eq(Recording::getUserId, userId));
        if (recording == null) return Result.error("录音不存在");
        return Result.success(recording);
    }

    @Override
    public Result<IPage<Recording>> list(Long userId, Integer page, Integer size, Long folderId, Integer important, Integer deleted) {
        LambdaQueryWrapper<Recording> wrapper = new LambdaQueryWrapper<Recording>()
            .eq(Recording::getUserId, userId);
        if (folderId != null) wrapper.eq(Recording::getFolderId, folderId);
        if (important != null && important == 1) wrapper.eq(Recording::getIsImportant, 1);
        if (deleted != null && deleted == 1) {
            wrapper.eq(Recording::getIsDeleted, 1);
        } else {
            wrapper.eq(Recording::getIsDeleted, 0);
        }
        wrapper.orderByDesc(Recording::getCreateTime);
        IPage<Recording> result = recordingMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    @Override
    public Result<Void> delete(Long userId, Long id) {
        Recording recording = recordingMapper.selectOne(
            new LambdaQueryWrapper<Recording>()
                .eq(Recording::getId, id).eq(Recording::getUserId, userId));
        if (recording == null) return Result.error("录音不存在");
        if (recording.getIsDeleted() == 1) {
            recordingMapper.deleteById(id);
        } else {
            recording.setIsDeleted(1);
            recording.setDeletedTime(new Date());
            recordingMapper.updateById(recording);
        }
        return Result.success();
    }

    @Override
    public Result<Void> restore(Long userId, Long id) {
        Recording recording = recordingMapper.selectOne(
            new LambdaQueryWrapper<Recording>()
                .eq(Recording::getId, id).eq(Recording::getUserId, userId));
        if (recording == null) return Result.error("录音不存在");
        recording.setIsDeleted(0);
        recording.setDeletedTime(null);
        recordingMapper.updateById(recording);
        return Result.success();
    }

    @Override
    public Result<Void> toggleImportant(Long userId, Long id) {
        Recording recording = recordingMapper.selectOne(
            new LambdaQueryWrapper<Recording>()
                .eq(Recording::getId, id).eq(Recording::getUserId, userId));
        if (recording == null) return Result.error("录音不存在");
        recording.setIsImportant(recording.getIsImportant() == 1 ? 0 : 1);
        recordingMapper.updateById(recording);
        return Result.success();
    }

    @Override
    public Result<Void> moveToFolder(Long userId, Long id, Long folderId) {
        Recording recording = recordingMapper.selectOne(
            new LambdaQueryWrapper<Recording>()
                .eq(Recording::getId, id).eq(Recording::getUserId, userId));
        if (recording == null) return Result.error("录音不存在");
        recording.setFolderId(folderId);
        recordingMapper.updateById(recording);
        return Result.success();
    }

    @Override
    @Async
    public void processRecording(Long recordingId, Long userId) {
        try {
            Recording recording = recordingMapper.selectById(recordingId);
            String sttConfig = null;
            String llmConfig = null;
            ModelConfig sttModel = modelConfigMapper.selectOne(
                new LambdaQueryWrapper<ModelConfig>()
                    .eq(ModelConfig::getUserId, userId)
                    .eq(ModelConfig::getModelType, "STT")
                    .eq(ModelConfig::getIsDefault, 1)
                    .eq(ModelConfig::getStatus, 1));
            if (sttModel != null) sttConfig = sttModel.getApiUrl() + "|" + sttModel.getApiKey() + "|" + sttModel.getModelId();
            ModelConfig llmModel = modelConfigMapper.selectOne(
                new LambdaQueryWrapper<ModelConfig>()
                    .eq(ModelConfig::getUserId, userId)
                    .eq(ModelConfig::getModelType, "LLM")
                    .eq(ModelConfig::getIsDefault, 1)
                    .eq(ModelConfig::getStatus, 1));
            if (llmModel != null) llmConfig = llmModel.getApiUrl() + "|" + llmModel.getApiKey() + "|" + llmModel.getModelId();

            String fullFilePath = uploadPath + File.separator + recording.getFilePath();
            String transcription = aiService.speechToText(fullFilePath, sttConfig);
            recording.setTranscription(transcription);

            String summary = aiService.generateSummary(transcription, llmConfig);
            recording.setFullSummary(summary);

            String speechSummary = aiService.generateSpeechSummary(transcription, llmConfig);
            recording.setSpeechSummary(speechSummary);

            String qaReview = aiService.generateQaReview(transcription, llmConfig);
            recording.setQaReview(qaReview);

            String mindMap = aiService.generateMindMap(transcription, llmConfig);
            recording.setMindMap(mindMap);

            String contentSummary = aiService.generateContentSummary(transcription, llmConfig);
            recording.setContentSummary(contentSummary);

            recording.setStatus(1);
            recordingMapper.updateById(recording);
        } catch (Exception e) {
            Recording recording = recordingMapper.selectById(recordingId);
            if (recording != null) {
                recording.setStatus(2);
                recording.setContentSummary("处理失败: " + e.getMessage());
                recordingMapper.updateById(recording);
            }
        }
    }

    private int getAudioDuration(File file) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            AudioFormat format = audioStream.getFormat();
            long frames = audioStream.getFrameLength();
            int duration = (int) (frames / format.getFrameRate());
            audioStream.close();
            return duration;
        } catch (Exception e) {
            return 0;
        }
    }
}
