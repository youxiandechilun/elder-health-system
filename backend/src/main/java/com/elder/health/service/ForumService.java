package com.elder.health.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.health.entity.*;
import com.elder.health.mapper.*;
import com.elder.health.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ForumService {

    private final ForumPostMapper postMapper;
    private final ForumCommentMapper commentMapper;
    private final ForumChannelMapper channelMapper;
    private final ForumChannelMemberMapper forumChannelMemberMapper;
    private final SysUserMapper userMapper;
    private final ForumLikeMapper forumLikeMapper;
    private final ForumFavoriteMapper forumFavoriteMapper;
    private final ForumPostReportMapper forumPostReportMapper;
    private final ForumModerationLogMapper forumModerationLogMapper;
    private final ForumPostMediaMapper forumPostMediaMapper;
    private final ForumAtMentionMapper forumAtMentionMapper;
    private final JdbcTemplate jdbcTemplate;

    public R<?> listChannels() {
        return R.ok(channelMapper.selectList(null));
    }

    public R<?> listChannelMembers(Long channelId) {
        List<ForumChannelMember> members = forumChannelMemberMapper.selectList(new LambdaQueryWrapper<ForumChannelMember>()
                .eq(ForumChannelMember::getChannelId, channelId)
                .orderByAsc(ForumChannelMember::getJoinedAt)
                .last("LIMIT 200"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ForumChannelMember member : members) {
            Map<String, Object> item = new HashMap<>();
            item.put("member", member);
            SysUser user = userMapper.selectById(member.getUserId());
            if (user != null) {
                item.put("userId", user.getId());
                item.put("name", user.getName());
                item.put("avatar", user.getAvatar());
                item.put("role", user.getRole());
            }
            result.add(item);
        }
        return R.ok(result);
    }

    @Transactional
    public R<?> joinChannel(Long channelId, Long userId) {
        ForumChannel channel = channelMapper.selectById(channelId);
        if (channel == null) return R.fail("频道不存在");
        ForumChannelMember existed = forumChannelMemberMapper.selectOne(new LambdaQueryWrapper<ForumChannelMember>()
                .eq(ForumChannelMember::getChannelId, channelId)
                .eq(ForumChannelMember::getUserId, userId)
                .last("LIMIT 1"));
        if (existed != null) return R.ok("已加入");

        ForumChannelMember member = new ForumChannelMember();
        member.setChannelId(channelId);
        member.setUserId(userId);
        forumChannelMemberMapper.insert(member);

        channel.setMemberCount((channel.getMemberCount() == null ? 0 : channel.getMemberCount()) + 1);
        channelMapper.updateById(channel);
        return R.ok(member);
    }

    @Transactional
    public R<?> quitChannel(Long channelId, Long userId) {
        ForumChannel channel = channelMapper.selectById(channelId);
        if (channel == null) return R.fail("频道不存在");
        ForumChannelMember existed = forumChannelMemberMapper.selectOne(new LambdaQueryWrapper<ForumChannelMember>()
                .eq(ForumChannelMember::getChannelId, channelId)
                .eq(ForumChannelMember::getUserId, userId)
                .last("LIMIT 1"));
        if (existed == null) return R.ok("未加入频道");

        forumChannelMemberMapper.deleteById(existed.getId());
        channel.setMemberCount(Math.max(0, (channel.getMemberCount() == null ? 0 : channel.getMemberCount()) - 1));
        channelMapper.updateById(channel);
        return R.ok();
    }

    public R<?> myChannels(Long userId) {
        List<ForumChannelMember> members = forumChannelMemberMapper.selectList(new LambdaQueryWrapper<ForumChannelMember>()
                .eq(ForumChannelMember::getUserId, userId)
                .orderByDesc(ForumChannelMember::getJoinedAt));
        List<ForumChannel> channels = new ArrayList<>();
        for (ForumChannelMember member : members) {
            ForumChannel channel = channelMapper.selectById(member.getChannelId());
            if (channel != null) {
                channels.add(channel);
            }
        }
        return R.ok(channels);
    }

    public R<?> listPosts(Long channelId, int page, int size) {
        var wrapper = new LambdaQueryWrapper<ForumPost>()
                .eq(ForumPost::getStatus, 1)
                .eq(channelId != null, ForumPost::getChannelId, channelId)
                .orderByDesc(ForumPost::getPinned)
                .orderByDesc(ForumPost::getCreatedAt)
                .last("LIMIT " + size + " OFFSET " + (page - 1) * size);
        var posts = postMapper.selectList(wrapper);
        // 填充作者信息
        for (var p : posts) {
            SysUser u = userMapper.selectById(p.getAuthorId());
            if (u != null) { p.setAuthorName(u.getName()); p.setAuthorAvatar(u.getAvatar()); }
            ForumChannel ch = channelMapper.selectById(p.getChannelId());
            if (ch != null) p.setChannelName(ch.getName());
        }
        return R.ok(posts);
    }

    public R<?> getPost(Long postId) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");
        SysUser u = userMapper.selectById(p.getAuthorId());
        if (u != null) { p.setAuthorName(u.getName()); p.setAuthorAvatar(u.getAvatar()); }
        ForumChannel ch = channelMapper.selectById(p.getChannelId());
        if (ch != null) p.setChannelName(ch.getName());
        Map<String, Object> result = new HashMap<>();
        result.put("post", p);
        // 评论
        var comments = commentMapper.selectList(new LambdaQueryWrapper<ForumComment>()
                .eq(ForumComment::getPostId, postId)
                .eq(ForumComment::getStatus, 1)
                .orderByAsc(ForumComment::getCreatedAt));
        for (var c : comments) {
            SysUser cu = userMapper.selectById(c.getAuthorId());
            if (cu != null) { c.setAuthorName(cu.getName()); c.setAuthorAvatar(cu.getAvatar()); }
        }
        result.put("comments", comments);
        return R.ok(result);
    }

    @Transactional
    public R<?> createPost(ForumPost post) {
        post.setLikes(0);
        post.setCommentCount(0);
        post.setPinned(0);
        post.setElite(0);
        post.setStatus(1);
        postMapper.insert(post);
        // 更新频道帖子数
        ForumChannel ch = channelMapper.selectById(post.getChannelId());
        if (ch != null) { ch.setPostCount(ch.getPostCount() + 1); channelMapper.updateById(ch); }
        return R.ok(post);
    }

    @Transactional
    public R<?> addComment(ForumComment comment) {
        comment.setLikes(0);
        comment.setStatus(1);
        commentMapper.insert(comment);
        // 更新帖子评论数
        ForumPost p = postMapper.selectById(comment.getPostId());
        if (p != null) { p.setCommentCount(p.getCommentCount() + 1); postMapper.updateById(p); }
        return R.ok(comment);
    }

    @Transactional
    public R<?> likePost(Long postId, Long userId) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");
        ForumLike existed = forumLikeMapper.selectOne(new LambdaQueryWrapper<ForumLike>()
                .eq(ForumLike::getUserId, userId)
                .eq(ForumLike::getPostId, postId));
        if (existed != null) return R.ok(p.getLikes());

        ForumLike forumLike = new ForumLike();
        forumLike.setUserId(userId);
        forumLike.setPostId(postId);
        forumLikeMapper.insert(forumLike);

        p.setLikes((p.getLikes() == null ? 0 : p.getLikes()) + 1);
        postMapper.updateById(p);
        return R.ok(p.getLikes());
    }

    @Transactional
    public R<?> unlikePost(Long postId, Long userId) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");

        ForumLike existed = forumLikeMapper.selectOne(new LambdaQueryWrapper<ForumLike>()
                .eq(ForumLike::getUserId, userId)
                .eq(ForumLike::getPostId, postId));
        if (existed == null) return R.ok(p.getLikes());

        forumLikeMapper.deleteById(existed.getId());

        p.setLikes(Math.max(0, (p.getLikes() == null ? 0 : p.getLikes()) - 1));
        postMapper.updateById(p);
        return R.ok(p.getLikes());
    }

    public R<?> favoritePost(Long postId, Long userId) {
        ForumFavorite existed = forumFavoriteMapper.selectOne(new LambdaQueryWrapper<ForumFavorite>()
                .eq(ForumFavorite::getUserId, userId)
                .eq(ForumFavorite::getPostId, postId)
                .last("LIMIT 1"));
        if (existed != null) return R.ok("已收藏");
        ForumFavorite favorite = new ForumFavorite();
        favorite.setUserId(userId);
        favorite.setPostId(postId);
        forumFavoriteMapper.insert(favorite);
        return R.ok("收藏成功");
    }

    public R<?> unfavoritePost(Long postId, Long userId) {
        forumFavoriteMapper.delete(new LambdaQueryWrapper<ForumFavorite>()
                .eq(ForumFavorite::getUserId, userId)
                .eq(ForumFavorite::getPostId, postId));
        return R.ok("已取消收藏");
    }

    public R<?> myFavorites(Long userId) {
        List<ForumFavorite> favorites = forumFavoriteMapper.selectList(new LambdaQueryWrapper<ForumFavorite>()
                .eq(ForumFavorite::getUserId, userId)
                .orderByDesc(ForumFavorite::getCreatedAt));
        List<ForumPost> posts = new ArrayList<>();
        for (ForumFavorite favorite : favorites) {
            ForumPost post = postMapper.selectById(favorite.getPostId());
            if (post != null && Objects.equals(post.getStatus(), 1)) {
                posts.add(post);
            }
        }
        return R.ok(posts);
    }

    public R<?> reportPost(Long postId, Long userId, String reason) {
        if (reason == null || reason.isBlank()) return R.fail(400, "举报原因不能为空");
        ForumPostReport report = new ForumPostReport();
        report.setPostId(postId);
        report.setReporterId(userId);
        report.setReason(reason);
        report.setStatus("pending");
        forumPostReportMapper.insert(report);
        return R.ok("举报已提交");
    }

    public R<?> editPost(Long postId, Long userId, ForumPost updates) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");
        if (!Objects.equals(p.getAuthorId(), userId)) return R.fail(403, "仅作者可编辑");
        if (updates.getTitle() != null) p.setTitle(updates.getTitle());
        if (updates.getContent() != null) p.setContent(updates.getContent());
        if (updates.getChannelId() != null) p.setChannelId(updates.getChannelId());
        postMapper.updateById(p);
        return R.ok(p);
    }

    public R<?> deletePost(Long postId, Long userId, String role) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");
        if (!p.getAuthorId().equals(userId) && !"admin".equals(role)) return R.fail(403, "无权删除");
        p.setStatus(0);
        postMapper.updateById(p);
        return R.ok();
    }

    public R<?> searchPosts(String keyword) {
        var posts = postMapper.selectList(new LambdaQueryWrapper<ForumPost>()
                .eq(ForumPost::getStatus, 1)
                .and(w -> w.like(ForumPost::getTitle, keyword).or().like(ForumPost::getContent, keyword))
                .orderByDesc(ForumPost::getCreatedAt)
                .last("LIMIT 20"));
        for (var p : posts) {
            SysUser u = userMapper.selectById(p.getAuthorId());
            if (u != null) { p.setAuthorName(u.getName()); p.setAuthorAvatar(u.getAvatar()); }
        }
        return R.ok(posts);
    }

    public R<?> myPosts(Long userId) {
        var posts = postMapper.selectList(new LambdaQueryWrapper<ForumPost>()
                .eq(ForumPost::getAuthorId, userId)
                .eq(ForumPost::getStatus, 1)
                .orderByDesc(ForumPost::getCreatedAt));
        return R.ok(posts);
    }

    // 管理端：审核/屏蔽
    public R<?> moderatePost(Long postId, int status) {
        ForumPost p = postMapper.selectById(postId);
        if (p == null) return R.fail("帖子不存在");
        Integer beforeStatus = p.getStatus();
        p.setStatus(status);
        postMapper.updateById(p);

        ForumModerationLog log = new ForumModerationLog();
        log.setPostId(postId);
        log.setAction("moderate");
        log.setBeforeJson("status=" + beforeStatus);
        log.setAfterJson("status=" + status);
        log.setRemark("管理员审核帖子");
        forumModerationLogMapper.insert(log);
        return R.ok();
    }

    public R<?> listReports() {
        var reports = forumPostReportMapper.selectList(new LambdaQueryWrapper<ForumPostReport>()
                .orderByDesc(ForumPostReport::getCreatedAt)
                .last("LIMIT 200"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (var r : reports) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("postId", r.getPostId());
            item.put("reporterId", r.getReporterId());
            item.put("reason", r.getReason());
            item.put("detail", r.getDetail());
            item.put("status", r.getStatus());
            item.put("reviewerId", r.getReviewerId());
            item.put("reviewerRemark", r.getReviewerRemark());
            item.put("createdAt", r.getCreatedAt());
            item.put("reviewedAt", r.getReviewedAt());
            SysUser reporter = userMapper.selectById(r.getReporterId());
            item.put("reporterName", reporter != null ? reporter.getName() : "用户#" + r.getReporterId());
            ForumPost post = postMapper.selectById(r.getPostId());
            item.put("postTitle", post != null ? post.getTitle() : "帖子#" + r.getPostId());
            result.add(item);
        }
        return R.ok(result);
    }

    @Transactional
    public R<?> reviewReport(Long reportId, Long reviewerId, String status, String reviewerRemark) {
        ForumPostReport report = forumPostReportMapper.selectById(reportId);
        if (report == null) return R.fail("举报不存在");
        report.setStatus(status);
        report.setReviewerId(reviewerId);
        report.setReviewerRemark(reviewerRemark);
        forumPostReportMapper.updateById(report);
        return R.ok(report);
    }

    public R<?> listPostMedia(Long postId) {
        return R.ok(forumPostMediaMapper.selectList(new LambdaQueryWrapper<ForumPostMedia>()
                .eq(ForumPostMedia::getPostId, postId)
                .orderByAsc(ForumPostMedia::getSortOrder)
                .orderByAsc(ForumPostMedia::getId)));
    }

    public R<?> myMentions(Long userId) {
        return R.ok(forumAtMentionMapper.selectList(new LambdaQueryWrapper<ForumAtMention>()
                .eq(ForumAtMention::getToUserId, userId)
                .orderByDesc(ForumAtMention::getCreatedAt)
                .last("LIMIT 100")));
    }
}
