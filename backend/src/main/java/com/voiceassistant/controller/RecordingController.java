package com.voiceassistant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.voiceassistant.entity.Recording;
import com.voiceassistant.entity.User;
import com.voiceassistant.service.RecordingService;
import com.voiceassistant.service.UserService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/recording")
public class RecordingController {

    @Autowired
    private RecordingService recordingService;
    @Autowired
    private UserService userService;

    private Long getUserId(Authentication auth) {
        return userService.getUserByUsername(auth.getName()).getId();
    }

    @PostMapping("/upload")
    public Result<Recording> upload(Authentication auth,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folderId", required = false) Long folderId,
            @RequestParam(value = "title", required = false) String title) {
        return recordingService.upload(getUserId(auth), folderId, title, file);
    }

    @GetMapping("/{id}")
    public Result<Recording> getById(Authentication auth, @PathVariable Long id) {
        return recordingService.getById(getUserId(auth), id);
    }

    @GetMapping("/list")
    public Result<IPage<Recording>> list(Authentication auth,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) Integer important,
            @RequestParam(required = false) Integer deleted) {
        return recordingService.list(getUserId(auth), page, size, folderId, important, deleted);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(Authentication auth, @PathVariable Long id) {
        return recordingService.delete(getUserId(auth), id);
    }

    @PutMapping("/{id}/restore")
    public Result<Void> restore(Authentication auth, @PathVariable Long id) {
        return recordingService.restore(getUserId(auth), id);
    }

    @PutMapping("/{id}/important")
    public Result<Void> toggleImportant(Authentication auth, @PathVariable Long id) {
        return recordingService.toggleImportant(getUserId(auth), id);
    }

    @PutMapping("/{id}/move")
    public Result<Void> moveToFolder(Authentication auth, @PathVariable Long id,
            @RequestParam Long folderId) {
        return recordingService.moveToFolder(getUserId(auth), id, folderId);
    }
}
