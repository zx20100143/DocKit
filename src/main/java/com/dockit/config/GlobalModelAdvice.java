package com.dockit.config;

import com.dockit.common.constant.DocKitConst;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.system.service.OptionService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final OptionService optionService;

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof DocKitUserDetails userDetails) {
            model.addAttribute("member", userDetails.getMember());
        }
        String siteName = optionService.getValue(DocKitConst.OPT_SITE_NAME, "DocKit");
        model.addAttribute("siteName", siteName);
        String siteBeian = optionService.getValue("site_beian", "");
        if (!siteBeian.isEmpty()) {
            model.addAttribute("siteBeian", siteBeian);
        }
    }
}
