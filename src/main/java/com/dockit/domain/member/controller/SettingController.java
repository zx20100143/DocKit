package com.dockit.domain.member.controller;

import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.R;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.service.MemberService;
import com.dockit.infra.storage.FileStorageService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户设置控制器 - 对应 Go controllers/SettingController.go
 */
@Slf4j
@Controller
@RequestMapping("/setting")
@RequiredArgsConstructor
public class SettingController {

    private final MemberService memberService;
    private final FileStorageService fileStorageService;

    @GetMapping("")
    public String settingPage(@AuthenticationPrincipal DocKitUserDetails userDetails, Model model) {
        model.addAttribute("member", userDetails.getMember());
        return "setting/index";
    }

    @PostMapping("")
    @ResponseBody
    public R<?> updateProfile(@AuthenticationPrincipal DocKitUserDetails userDetails,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String realName,
                              @RequestParam(required = false) String description) {
        try {
            memberService.updateProfile(userDetails.getMember().getId(), email, phone, realName, description);
            return R.ok("保存成功");
        } catch (BusinessException e) {
            return R.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/password")
    public String passwordPage() {
        return "setting/password";
    }

    @PostMapping("/password")
    @ResponseBody
    public R<?> changePassword(@AuthenticationPrincipal DocKitUserDetails userDetails,
                               @RequestParam String password1,
                               @RequestParam String password2,
                               @RequestParam String password3) {
        if (!password2.equals(password3)) {
            return R.fail(6003, "确认密码不正确");
        }
        if (password2.length() < 6 || password2.length() > 50) {
            return R.fail(6009, "密码长度需在6-50位之间");
        }
        try {
            memberService.changePassword(userDetails.getMember().getId(), password1, password2);
            return R.ok("密码修改成功");
        } catch (BusinessException e) {
            return R.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/avatar")
    @ResponseBody
    public R<?> uploadAvatar(@AuthenticationPrincipal DocKitUserDetails userDetails,
                             @RequestParam("image-file") MultipartFile file,
                             @RequestParam(defaultValue = "0") double x,
                             @RequestParam(defaultValue = "0") double y,
                             @RequestParam(defaultValue = "120") double width,
                             @RequestParam(defaultValue = "120") double height) {
        try {
            String avatarPath = fileStorageService.saveAvatar(file, (int) x, (int) y, (int) width, (int) height);
            memberService.updateAvatar(userDetails.getMember().getId(), avatarPath);
            return R.ok(avatarPath);
        } catch (Exception e) {
            log.error("[头像上传失败]", e);
            return R.fail("头像上传失败: " + e.getMessage());
        }
    }
}
