package com.demo.mapper;

import com.demo.entity.UserFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FileMapper {

    int insert(UserFile file);

    UserFile findById(@Param("fileId") Long fileId);

    List<UserFile> findByUserName(@Param("userName") String userName,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);

    int countByUserName(@Param("userName") String userName);
}
