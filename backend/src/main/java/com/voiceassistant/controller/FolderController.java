package com.voiceassistant.controller;

import com.voiceassistant.dto.FolderDTO;
import com.voiceassistant.entity.Folder;
import com.voiceassistant.entity.User;
import com.voiceassistant.service.FolderService;
import com.voiceassistant.service.UserService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/folder")
public class FolderController {

    @Autowired
    private FolderService folderService;
    @Autowired
    private UserService userService;

    private Long getUserId(Authentication auth) {
        return userService.getUserByUsername(auth.getName()).getId();
    }

    @PostMapping
    public Result<Folder> create(Authentication auth, @Valid @RequestBody FolderDTO dto) {
        return folderService.create(getUserId(auth), dto);
    }

    @PutMapping("/{id}")
    public Result<Folder> update(Authentication auth, @PathVariable Long id, @Valid @RequestBody FolderDTO dto) {
        return folderService.update(getUserId(auth), id, dto);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(Authentication auth, @PathVariable Long id) {
        return folderService.delete(getUserId(auth), id);
    }

    @GetMapping("/list")
    public Result<List<Folder>> list(Authentication auth) {
        return folderService.list(getUserId(auth));
    }
}
