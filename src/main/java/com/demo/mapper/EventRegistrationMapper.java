package com.demo.mapper;

import com.demo.entity.EventRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EventRegistrationMapper {

    int insert(EventRegistration registration);

    int deleteByEventAndUser(@Param("eventId") Integer eventId, @Param("userName") String userName);

    int countByEventAndUser(@Param("eventId") Integer eventId, @Param("userName") String userName);

    int countByEvent(@Param("eventId") Integer eventId);

    List<EventRegistration> findByUserName(@Param("userName") String userName, @Param("offset") int offset, @Param("limit") int limit);

    int countByUserName(@Param("userName") String userName);
}
