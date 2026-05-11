package com.demo.mapper;

import com.demo.entity.LostFound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LostFoundMapper {

    int insert(LostFound item);

    LostFound findById(@Param("id") Integer id);

    List<LostFound> findByType(@Param("type") String type, @Param("offset") int offset, @Param("limit") int limit);

    List<LostFound> findAll(@Param("offset") int offset, @Param("limit") int limit);

    int countByType(@Param("type") String type);

    int countAll();

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    int deleteById(@Param("id") Integer id);
}
