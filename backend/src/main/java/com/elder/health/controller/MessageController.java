package com.elder.health.controller;

import com.elder.health.service.MessageService;
import com.elder.health.util.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/unread-count")
    public R<?> unreadCount(HttpServletRequest req) {
        return messageService.unreadCount((Long) req.getAttribute("userId"));
    }

    @GetMapping
    public R<?> list(HttpServletRequest req, @RequestParam(required = false) String type) {
        return messageService.list((Long) req.getAttribute("userId"), type);
    }

    @PutMapping("/{id}/read")
    public R<?> markRead(HttpServletRequest req, @PathVariable Long id) {
        return messageService.markRead((Long) req.getAttribute("userId"), id);
    }

    @PutMapping("/read-all")
    public R<?> markAllRead(HttpServletRequest req) {
        return messageService.markAllRead((Long) req.getAttribute("userId"));
    }

    @PostMapping
    public R<?> send(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        return messageService.send((Long) req.getAttribute("userId"), body);
    }

    @GetMapping("/family")
    public R<?> listFamilyMessages(HttpServletRequest req) {
        return messageService.listFamilyMessages((Long) req.getAttribute("userId"));
    }

    @PostMapping("/family")
    public R<?> sendFamilyMessage(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        return messageService.sendFamilyMessage((Long) req.getAttribute("userId"), body);
    }

    @PutMapping("/family/{id}/read")
    public R<?> markFamilyMessageRead(HttpServletRequest req, @PathVariable Long id) {
        return messageService.markFamilyMessageRead((Long) req.getAttribute("userId"), id);
    }
}
