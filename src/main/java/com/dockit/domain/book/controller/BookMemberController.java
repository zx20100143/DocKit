package com.dockit.domain.book.controller;

import com.dockit.common.result.R;
import com.dockit.domain.book.entity.Book;
import com.dockit.domain.book.entity.BookMember;
import com.dockit.domain.book.service.BookService;
import com.dockit.domain.book.vo.BookMemberVO;
import com.dockit.domain.member.entity.Member;
import com.dockit.domain.member.service.MemberService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 知识库成员管理 - 对应 Go BookMemberController
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/books/{identify}/member")
public class BookMemberController {

    private final BookService bookService;
    private final MemberService memberService;

    @GetMapping({"", "/"})
    public String redirectToList(@PathVariable String identify) {
        return "redirect:/books/" + identify + "/member/list";
    }

    @GetMapping("/list")
    public String memberList(@PathVariable String identify,
                             @AuthenticationPrincipal DocKitUserDetails userDetails,
                             @RequestParam(defaultValue = "1") int page,
                             Model model) {
        if (userDetails == null) return "redirect:/login";
        Integer role = bookService.getMemberRole(userDetails.getMember().getId(), identify);
        if (role == null || role > 1) return "redirect:/error/403";
        Book book = bookService.getByIdentify(identify);
        List<BookMember> members = bookService.getMembers(identify);
        // 批量获取成员信息填充 VO
        List<Long> memberIds = members.stream().map(BookMember::getMemberId).toList();
        Map<Long, Member> memberMap = memberIds.isEmpty() ? Map.of() :
                memberService.listByIds(memberIds).stream()
                        .collect(Collectors.toMap(Member::getId, m -> m));
        List<BookMemberVO> bookMemberVOs = members.stream().map(bm -> {
            BookMemberVO vo = new BookMemberVO();
            vo.setMemberId(bm.getMemberId());
            vo.setRoleId(bm.getRoleId());
            Member m = memberMap.get(bm.getMemberId());
            if (m != null) {
                vo.setAccount(m.getAccount());
                vo.setRealName(m.getRealName());
                vo.setAvatar(m.getAvatar());
            }
            return vo;
        }).toList();
        model.addAttribute("book", book);
        model.addAttribute("bookMembers", bookMemberVOs);
        model.addAttribute("identify", identify);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", 1);
        return "book/members";
    }

    @PostMapping("/add")
    @ResponseBody
    public R<Void> addMember(@PathVariable String identify,
                             @AuthenticationPrincipal DocKitUserDetails userDetails,
                             @RequestParam String memberName,
                             @RequestParam(defaultValue = "3") Integer roleId) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        Member target = memberService.findByAccount(memberName);
        if (target == null) return R.fail("用户不存在");
        bookService.addMember(userDetails.getMember().getId(), identify, target.getId(), roleId);
        return R.ok();
    }

    @PostMapping("/change_role")
    @ResponseBody
    public R<Void> changeRole(@PathVariable String identify,
                              @AuthenticationPrincipal DocKitUserDetails userDetails,
                              @RequestParam Long memberId,
                              @RequestParam Integer roleId) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        bookService.changeMemberRole(userDetails.getMember().getId(), identify, memberId, roleId);
        return R.ok();
    }

    @PostMapping("/remove")
    @ResponseBody
    public R<Void> removeMember(@PathVariable String identify,
                                @AuthenticationPrincipal DocKitUserDetails userDetails,
                                @RequestParam Long memberId) {
        if (userDetails == null) return R.unauthorized("未登录或登录已过期");
        bookService.removeMember(userDetails.getMember().getId(), identify, memberId);
        return R.ok();
    }
}
