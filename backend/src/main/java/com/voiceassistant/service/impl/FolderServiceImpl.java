package com.voiceassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voiceassistant.dto.FolderDTO;
import com.voiceassistant.entity.Folder;
import com.voiceassistant.mapper.FolderMapper;
import com.voiceassistant.service.FolderService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FolderServiceImpl implements FolderService {

    @Autowired
    private FolderMapper folderMapper;

    @Override
    public Result<Folder> create(Long userId, FolderDTO dto) {
        Folder folder = new Folder();
        folder.setUserId(userId);
        folder.setName(dto.getName());
        folder.setColor(dto.getColor() != null ? dto.getColor() : "#409EFF");
        folder.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        folderMapper.insert(folder);
        return Result.success(folder);
    }

    @Override
    public Result<Folder> update(Long userId, Long id, FolderDTO dto) {
        Folder folder = folderMapper.selectOne(
            new LambdaQueryWrapper<Folder>().eq(Folder::getId, id).eq(Folder::getUserId, userId));
        if (folder == null) return Result.error("文件夹不存在");
        folder.setName(dto.getName());
        if (dto.getColor() != null) folder.setColor(dto.getColor());
        if (dto.getSortOrder() != null) folder.setSortOrder(dto.getSortOrder());
        folderMapper.updateById(folder);
        return Result.success(folder);
    }

    @Override
    public Result<Void> delete(Long userId, Long id) {
        Folder folder = folderMapper.selectOne(
            new LambdaQueryWrapper<Folder>().eq(Folder::getId, id).eq(Folder::getUserId, userId));
        if (folder == null) return Result.error("文件夹不存在");
        folderMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<Folder>> list(Long userId) {
        List<Folder> list = folderMapper.selectList(
            new LambdaQueryWrapper<Folder>()
                .eq(Folder::getUserId, userId)
                .orderByAsc(Folder::getSortOrder));
        return Result.success(list);
    }
}
