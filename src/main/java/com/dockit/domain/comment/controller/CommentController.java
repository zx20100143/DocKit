package com.dockit.domain.comment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dockit.common.result.R;
import com.dockit.domain.comment.entity.Comment;
import com.dockit.domain.comment.service.CommentService;
import com.dockit.security.DocKitUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器 - 对应 Go CommentController
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    /** GET /comment/index - 用户评论中心页面 */
    @GetMapping("/index")
    public String index() {
        return "comment/index";
    }

    @GetMapping("/list")
    @ResponseBody
    public R<IPage<Comment>> list(@RequestParam Long docId,
                                   @RequestParam(defaultValue = "1") int page) {
        return R.ok(commentService.listByDoc(docId, page, 20));
    }

    @PostMapping("/add")
    @ResponseBody
    public R<Comment> add(@AuthenticationPrincipal DocKitUserDetails userDetails,
                          @RequestParam Long bookId,
                          @RequestParam Long docId,
                          @RequestParam String content,
                          @RequestParam(required = false) Long replyId) {
        if (userDetails == null) return R.fail("请先登录");
        String authorName = userDetails.getMember().getAccount() != null ? userDetails.getMember().getAccount() : "";
        return R.ok(commentService.addComment(userDetails.getMember().getId(), bookId, docId, content, replyId, authorName));
    }

    @PostMapping("/delete")
    @ResponseBody
    public R<Void> delete(@AuthenticationPrincipal DocKitUserDetails userDetails,
                          @RequestParam Long id) {
        if (userDetails == null) return R.fail("请先登录");
        boolean isAdmin = userDetails.getMember().getRole() != null && userDetails.getMember().getRole() <= 1;
        commentService.deleteComment(userDetails.getMember().getId(), id, isAdmin);
        return R.ok();
    }

    @PostMapping("/vote")
    @ResponseBody
    public R<Void> vote(@AuthenticationPrincipal DocKitUserDetails userDetails,
                        @RequestParam Long id,
                        @RequestParam boolean agree) {
        if (userDetails == null) return R.fail("请先登录");
        commentService.vote(userDetails.getMember().getId(), id, agree);
        return R.ok();
    }
}