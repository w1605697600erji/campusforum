package com.demo.mapper;

import com.demo.entity.CampusNews;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CampusNewsMapper {

    int insert(CampusNews news);

    CampusNews findById(@Param("newsId") Integer newsId);

    List<CampusNews> findPublished(@Param("offset") int offset, @Param("limit") int limit);

    List<CampusNews> findAll(@Param("offset") int offset, @Param("limit") int limit);

    List<CampusNews> findByCategory(@Param("category") String category, @Param("offset") int offset, @Param("limit") int limit);

    int countPublished();

    int countAll();

    int countByCategory(@Param("category") String category);

    int update(CampusNews news);

    int deleteById(@Param("newsId") Integer newsId);

    int incrementViewCount(@Param("newsId") Integer newsId);
}
