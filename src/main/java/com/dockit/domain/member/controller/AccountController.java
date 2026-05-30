package com.dockit.domain.member.controller;

import com.dockit.common.constant.DocKitConst;
import com.dockit.common.exception.BusinessException;
import com.dockit.common.result.R;
import com.dockit.domain.member.service.MemberService;
import com.dockit.domain.system.service.OptionService;
import com.dockit.infra.captcha.CaptchaService;
import com.dockit.security.DocKitUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 账户控制器 - 对应 Go controllers/AccountController.go
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class AccountController {

    private final MemberService memberService;
    private final OptionService optionService;
    private final CaptchaService captchaService;
    private final AuthenticationManager authenticationManager;

    // ==================== 登录 ====================

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "url", defaultValue = "") String url,
                            @RequestParam(value = "error", defaultValue = "") String error,
                            Model model,
                            HttpServletRequest request) {
        // 已登录则直接跳转
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof DocKitUserDetails) {
            return "redirect:/";
        }
        model.addAttribute("url", url);
        model.addAttribute("error", !error.isEmpty());
        model.addAttribute("enableRegister", optionService.isEnableRegister());
        boolean captchaEnabled = "true".equalsIgnoreCase(optionService.getValue("ENABLED_CAPTCHA", "false"));
        model.addAttribute("captchaEnabled", captchaEnabled);
        return "account/login";
    }

    @PostMapping("/login")
    @ResponseBody
    public R<?> doLogin(@RequestParam String account,
                        @RequestParam String password,
                        @RequestParam(required = false) String code,
                        @RequestParam(defaultValue = "") String isRemember,
                        @RequestParam(defaultValue = "/") String url,
                        HttpServletRequest request) {
        try {
            // 验证码校验（如果系统开启）
            boolean captchaEnabled = "true".equalsIgnoreCase(
                    optionService.getValue("ENABLED_CAPTCHA", "false"));
            if (captchaEnabled) {
                if (!captchaService.verify(request, code)) {
                    return R.fail(R.fail(6001, "验证码错误").getErrcode(), "验证码错误");
                }
            }

            // 执行认证
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(account, password);
            Authentication authentication = authenticationManager.authenticate(authToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession().setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());

            // 更新最后登录时间
            if (authentication.getPrincipal() instanceof DocKitUserDetails userDetails) {
                memberService.updateById(userDetails.getMember());
                request.getSession().setAttribute("currentMember", userDetails.getMember());
            }

            return R.ok(url.isEmpty() ? "/" : url);
        } catch (BusinessException e) {
            log.warn("[登录失败] account={}, msg={}", account, e.getMessage());
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.warn("[登录失败] account={}, msg={}", account, e.getMessage());
            return R.fail(500, "账号或密码错误");
        }
    }

    // ==================== 注册 ====================

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!optionService.isEnableRegister()) {
            return "redirect:/login";
        }
        model.addAttribute("siteName", optionService.getValue(DocKitConst.OPT_SITE_NAME, "DocKit"));
        return "account/register";
    }

    @PostMapping("/register")
    @ResponseBody
    public R<?> doRegister(@RequestParam @NotBlank String account,
                           @RequestParam @NotBlank String password,
                           @RequestParam @NotBlank String confirmPassword,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String code,
                           HttpServletRequest request) {
        if (!optionService.isEnableRegister()) {
            return R.fail(6001, "系统未开放注册");
        }
        boolean captchaEnabled = "true".equalsIgnoreCase(
                optionService.getValue("ENABLED_CAPTCHA", "false"));
        if (captchaEnabled && !captchaService.verify(request, code)) {
            return R.fail(6001, "验证码错误");
        }
        try {
            memberService.register(account, password, email, confirmPassword);
            return R.ok("注册成功");
        } catch (BusinessException e) {
            return R.fail(e.getCode(), e.getMessage());
        }
    }

    // ==================== 验证码 ====================

    @GetMapping("/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws Exception {
        captchaService.generate(request, response);
    }

    // ==================== 找回密码 ====================

    @GetMapping("/find_password")
    public String findPasswordPage(Model model) {
        model.addAttribute("siteName", optionService.getValue(DocKitConst.OPT_SITE_NAME, "DocKit"));
        return "account/find_password";
    }

    @PostMapping("/find_password")
    @ResponseBody
    public R<?> doFindPassword(@RequestParam @NotBlank String email,
                               @RequestParam(defaultValue = "") String code,
                               HttpServletRequest request) {
        // 验证码校验（受系统配置控制）
        boolean captchaEnabled = "true".equalsIgnoreCase(optionService.getValue("ENABLED_CAPTCHA", "false"));
        if (captchaEnabled && !captchaService.verify(request, code)) {
            return R.fail("验证码错误或已过期");
        }
        try {
            String siteUrl = request.getScheme() + "://" + request.getServerName()
                    + (request.getServerPort() != 80 && request.getServerPort() != 443
                       ? ":" + request.getServerPort() : "");
            memberService.sendPasswordResetEmail(email, siteUrl);
            return R.ok("重置邮件已发送，请检查邮箱");
        } catch (BusinessException e) {
            return R.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/reset_password")
    public String resetPasswordPage(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "account/reset_password";
    }

    @PostMapping("/reset_password")
    @ResponseBody
    public R<?> doResetPassword(@RequestParam String token,
                                @RequestParam @NotBlank String password,
                                @RequestParam @NotBlank String confirmPassword,
                                @RequestParam(defaultValue = "") String code,
                                HttpServletRequest request) {
        boolean captchaEnabled = "true".equalsIgnoreCase(optionService.getValue("ENABLED_CAPTCHA", "false"));
        if (captchaEnabled && !captchaService.verify(request, code)) {
            return R.fail("验证码错误或已过期");
        }
        if (!password.equals(confirmPassword)) {
            return R.fail("两次密码不一致");
        }
        try {
            memberService.resetPasswordByToken(token, password);
            return R.ok("密码重置成功");
        } catch (BusinessException e) {
            return R.fail(e.getCode(), e.getMessage());
        }
    }
}
