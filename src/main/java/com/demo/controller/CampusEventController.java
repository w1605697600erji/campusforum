package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.CampusEvent;
import com.demo.service.CampusEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class CampusEventController {

    @Autowired
    private CampusEventService campusEventService;

    @GetMapping
    public Result<Map<String, Object>> getEventList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Map<String, Object> data = campusEventService.getEventList(status, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取活动列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{eventId}")
    public Result<CampusEvent> getEventById(@PathVariable Integer eventId) {
        try {
            CampusEvent event = campusEventService.getEventById(eventId);
            if (event == null) return Result.error("活动不存在");
            return Result.success(event);
        } catch (Exception e) {
            return Result.error("获取活动详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    public Result<CampusEvent> createEvent(@RequestBody CampusEvent event, Authentication authentication) {
        try {
            event.setUserName(authentication.getName());
            CampusEvent created = campusEventService.createEvent(event);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("创建活动失败：" + e.getMessage());
        }
    }

    @PutMapping("/{eventId}")
    public Result<Void> updateEvent(@PathVariable Integer eventId, @RequestBody CampusEvent event) {
        try {
            event.setEventId(eventId);
            if (campusEventService.updateEvent(event)) {
                return Result.success();
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新活动失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{eventId}")
    public Result<Void> deleteEvent(@PathVariable Integer eventId) {
        try {
            if (campusEventService.deleteEvent(eventId)) {
                return Result.success();
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除活动失败：" + e.getMessage());
        }
    }

    @PostMapping("/{eventId}/register")
    public Result<Void> register(@PathVariable Integer eventId, Authentication authentication) {
        try {
            boolean success = campusEventService.register(eventId, authentication.getName());
            if (success) return Result.success();
            return Result.error("报名失败，可能已报名或名额已满");
        } catch (Exception e) {
            return Result.error("报名失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{eventId}/register")
    public Result<Void> cancelRegistration(@PathVariable Integer eventId, Authentication authentication) {
        try {
            boolean success = campusEventService.cancelRegistration(eventId, authentication.getName());
            if (success) return Result.success();
            return Result.error("取消报名失败");
        } catch (Exception e) {
            return Result.error("取消报名失败：" + e.getMessage());
        }
    }

    @GetMapping("/{eventId}/registration")
    public Result<Map<String, Object>> checkRegistration(@PathVariable Integer eventId, Authentication authentication) {
        try {
            boolean registered = campusEventService.isRegistered(eventId, authentication.getName());
            Map<String, Object> data = new HashMap<>();
            data.put("registered", registered);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    @GetMapping("/registrations/my")
    public Result<Map<String, Object>> getMyRegistrations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        try {
            Map<String, Object> data = campusEventService.getMyRegistrations(authentication.getName(), page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取报名记录失败：" + e.getMessage());
        }
    }
}
