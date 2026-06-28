package com.voiceassistant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.voiceassistant.entity.Recording;
import com.voiceassistant.util.Result;
import org.springframework.web.multipart.MultipartFile;

public interface RecordingService {
    Result<Recording> upload(Long userId, Long folderId, String title, MultipartFile file);
    Result<Recording> getById(Long userId, Long id);
    Result<IPage<Recording>> list(Long userId, Integer page, Integer size, Long folderId, Integer important, Integer deleted);
    Result<Void> delete(Long userId, Long id);
    Result<Void> restore(Long userId, Long id);
    Result<Void> toggleImportant(Long userId, Long id);
    Result<Void> moveToFolder(Long userId, Long id, Long folderId);
    void processRecording(Long recordingId, Long userId);
}
