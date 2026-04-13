package com.elder.health.controller;

import com.elder.health.entity.*;
import com.elder.health.service.ForumService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/forum")
@RequiredArgsConstructor
public class ForumController {

    private final ForumService forumService;

    @GetMapping("/channels")
    public R<?> channels() { return forumService.listChannels(); }

    @GetMapping("/channels/{id}/members")
    public R<?> channelMembers(@PathVariable Long id) { return forumService.listChannelMembers(id); }

    @PostMapping("/channels/{id}/join")
    public R<?> joinChannel(HttpServletRequest req, @PathVariable Long id) {
        return forumService.joinChannel(id, (Long) req.getAttribute("userId"));
    }

    @DeleteMapping("/channels/{id}/join")
    public R<?> quitChannel(HttpServletRequest req, @PathVariable Long id) {
        return forumService.quitChannel(id, (Long) req.getAttribute("userId"));
    }

    @GetMapping("/my/channels")
    public R<?> myChannels(HttpServletRequest req) {
        return forumService.myChannels((Long) req.getAttribute("userId"));
    }

    @GetMapping("/posts")
    public R<?> posts(@RequestParam(required = false) Long channelId,
                      @RequestParam(defaultValue = "1") int page,
                      @RequestParam(defaultValue = "20") int size) {
        return forumService.listPosts(channelId, page, size);
    }

    @GetMapping("/posts/{id}")
    public R<?> post(@PathVariable Long id) { return forumService.getPost(id); }

    @PostMapping("/posts")
    public R<?> create(HttpServletRequest req, @RequestBody ForumPost post) {
        post.setAuthorId((Long) req.getAttribute("userId"));
        return forumService.createPost(post);
    }

    @PostMapping("/posts/{id}/comment")
    public R<?> comment(HttpServletRequest req, @PathVariable Long id, @RequestBody ForumComment comment) {
        comment.setPostId(id);
        comment.setAuthorId((Long) req.getAttribute("userId"));
        return forumService.addComment(comment);
    }

    @PostMapping("/posts/{id}/like")
    public R<?> like(HttpServletRequest req, @PathVariable Long id) {
        return forumService.likePost(id, (Long) req.getAttribute("userId"));
    }

    @DeleteMapping("/posts/{id}/like")
    public R<?> unlike(HttpServletRequest req, @PathVariable Long id) {
        return forumService.unlikePost(id, (Long) req.getAttribute("userId"));
    }

    @PutMapping("/posts/{id}")
    public R<?> edit(HttpServletRequest req, @PathVariable Long id, @RequestBody ForumPost post) {
        return forumService.editPost(id, (Long) req.getAttribute("userId"), post);
    }

    @PostMapping("/posts/{id}/report")
    public R<?> report(HttpServletRequest req, @PathVariable Long id, @RequestBody java.util.Map<String, Object> body) {
        return forumService.reportPost(id, (Long) req.getAttribute("userId"), String.valueOf(body.getOrDefault("reason", "")));
    }

    @PostMapping("/posts/{id}/favorite")
    public R<?> favorite(HttpServletRequest req, @PathVariable Long id) {
        return forumService.favoritePost(id, (Long) req.getAttribute("userId"));
    }

    @DeleteMapping("/posts/{id}/favorite")
    public R<?> unfavorite(HttpServletRequest req, @PathVariable Long id) {
        return forumService.unfavoritePost(id, (Long) req.getAttribute("userId"));
    }

    @DeleteMapping("/posts/{id}")
    public R<?> delete(HttpServletRequest req, @PathVariable Long id) {
        return forumService.deletePost(id, (Long) req.getAttribute("userId"), (String) req.getAttribute("role"));
    }

    @GetMapping("/search")
    public R<?> search(@RequestParam String q) { return forumService.searchPosts(q); }

    @GetMapping("/my")
    public R<?> myPosts(HttpServletRequest req) {
        return forumService.myPosts((Long) req.getAttribute("userId"));
    }

    @GetMapping("/my/favorites")
    public R<?> myFavorites(HttpServletRequest req) {
        return forumService.myFavorites((Long) req.getAttribute("userId"));
    }

    @GetMapping("/posts/{id}/media")
    public R<?> postMedia(@PathVariable Long id) {
        return forumService.listPostMedia(id);
    }

    @GetMapping("/my/mentions")
    public R<?> myMentions(HttpServletRequest req) {
        return forumService.myMentions((Long) req.getAttribute("userId"));
    }
}
