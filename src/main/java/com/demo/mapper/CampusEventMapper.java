package com.demo.mapper;

import com.demo.entity.CampusEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CampusEventMapper {

    int insert(CampusEvent event);

    CampusEvent findById(@Param("eventId") Integer eventId);

    List<CampusEvent> findAll(@Param("offset") int offset, @Param("limit") int limit);

    List<CampusEvent> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    int countAll();

    int countByStatus(@Param("status") String status);

    int update(CampusEvent event);

    int deleteById(@Param("eventId") Integer eventId);

    int incrementParticipants(@Param("eventId") Integer eventId);

    int decrementParticipants(@Param("eventId") Integer eventId);
}
