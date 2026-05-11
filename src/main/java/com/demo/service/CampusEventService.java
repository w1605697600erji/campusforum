package com.demo.service;

import com.demo.entity.CampusEvent;
import com.demo.entity.EventRegistration;
import com.demo.mapper.CampusEventMapper;
import com.demo.mapper.EventRegistrationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CampusEventService {

    @Autowired
    private CampusEventMapper campusEventMapper;

    @Autowired
    private EventRegistrationMapper eventRegistrationMapper;

    public CampusEvent createEvent(CampusEvent event) {
        if (event.getStatus() == null) event.setStatus("upcoming");
        if (event.getCurrentParticipants() == null) event.setCurrentParticipants(0);
        if (event.getMaxParticipants() == null) event.setMaxParticipants(0);
        campusEventMapper.insert(event);
        return event;
    }

    public CampusEvent getEventById(Integer eventId) {
        return campusEventMapper.findById(eventId);
    }

    public Map<String, Object> getEventList(String status, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<CampusEvent> events;
        int total;
        if (status != null && !status.isEmpty()) {
            events = campusEventMapper.findByStatus(status, offset, pageSize);
            total = campusEventMapper.countByStatus(status);
        } else {
            events = campusEventMapper.findAll(offset, pageSize);
            total = campusEventMapper.countAll();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("events", events);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean updateEvent(CampusEvent event) {
        return campusEventMapper.update(event) > 0;
    }

    public boolean deleteEvent(Integer eventId) {
        return campusEventMapper.deleteById(eventId) > 0;
    }

    @Transactional
    public boolean register(Integer eventId, String userName) {
        if (eventRegistrationMapper.countByEventAndUser(eventId, userName) > 0) {
            return false; // 已报名
        }
        CampusEvent event = campusEventMapper.findById(eventId);
        if (event == null) return false;
        if (event.getMaxParticipants() > 0 && event.getCurrentParticipants() >= event.getMaxParticipants()) {
            return false; // 已满
        }

        EventRegistration reg = new EventRegistration();
        reg.setEventId(eventId);
        reg.setUserName(userName);
        eventRegistrationMapper.insert(reg);
        campusEventMapper.incrementParticipants(eventId);
        return true;
    }

    @Transactional
    public boolean cancelRegistration(Integer eventId, String userName) {
        if (eventRegistrationMapper.countByEventAndUser(eventId, userName) == 0) {
            return false;
        }
        eventRegistrationMapper.deleteByEventAndUser(eventId, userName);
        campusEventMapper.decrementParticipants(eventId);
        return true;
    }

    public boolean isRegistered(Integer eventId, String userName) {
        return eventRegistrationMapper.countByEventAndUser(eventId, userName) > 0;
    }

    public Map<String, Object> getMyRegistrations(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<EventRegistration> registrations = eventRegistrationMapper.findByUserName(userName, offset, pageSize);
        int total = eventRegistrationMapper.countByUserName(userName);

        // 批量查活动详情
        List<CampusEvent> events = new java.util.ArrayList<>();
        for (EventRegistration reg : registrations) {
            CampusEvent event = campusEventMapper.findById(reg.getEventId());
            if (event != null) {
                events.add(event);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("events", events);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }
}
