package com.voiceassistant.service;

import com.voiceassistant.dto.FolderDTO;
import com.voiceassistant.entity.Folder;
import com.voiceassistant.util.Result;
import java.util.List;

public interface FolderService {
    Result<Folder> create(Long userId, FolderDTO dto);
    Result<Folder> update(Long userId, Long id, FolderDTO dto);
    Result<Void> delete(Long userId, Long id);
    Result<List<Folder>> list(Long userId);
}
