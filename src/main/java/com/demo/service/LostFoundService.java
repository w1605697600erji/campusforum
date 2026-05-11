package com.demo.service;

import com.demo.entity.LostFound;
import com.demo.mapper.LostFoundMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LostFoundService {

    @Autowired
    private LostFoundMapper lostFoundMapper;

    public LostFound createItem(LostFound item) {
        if (item.getStatus() == null) item.setStatus("open");
        lostFoundMapper.insert(item);
        return item;
    }

    public LostFound getItemById(Integer id) {
        return lostFoundMapper.findById(id);
    }

    public Map<String, Object> getItemList(String type, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<LostFound> items;
        int total;
        if (type != null && !type.isEmpty()) {
            items = lostFoundMapper.findByType(type, offset, pageSize);
            total = lostFoundMapper.countByType(type);
        } else {
            items = lostFoundMapper.findAll(offset, pageSize);
            total = lostFoundMapper.countAll();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean updateStatus(Integer id, String status) {
        return lostFoundMapper.updateStatus(id, status) > 0;
    }

    public boolean deleteItem(Integer id) {
        return lostFoundMapper.deleteById(id) > 0;
    }
}
