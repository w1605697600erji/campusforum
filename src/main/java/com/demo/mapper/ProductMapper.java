package com.demo.mapper;

import com.demo.entity.SecondHandProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductMapper {

    int insert(SecondHandProduct product);

    SecondHandProduct findById(@Param("productId") Integer productId);

    List<SecondHandProduct> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    List<SecondHandProduct> findByCategory(@Param("category") String category, @Param("offset") int offset, @Param("limit") int limit);

    List<SecondHandProduct> findByUserName(@Param("userName") String userName, @Param("offset") int offset, @Param("limit") int limit);

    int countByStatus(@Param("status") String status);

    int countByCategory(@Param("category") String category);

    int countByUserName(@Param("userName") String userName);

    int update(SecondHandProduct product);

    int updateStatus(@Param("productId") Integer productId, @Param("status") String status);

    int incrementViewCount(@Param("productId") Integer productId);

    int incrementWantCount(@Param("productId") Integer productId);

    int deleteById(@Param("productId") Integer productId);
}
