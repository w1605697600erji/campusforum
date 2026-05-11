package com.demo.mapper;

import com.demo.entity.ProductOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductOrderMapper {

    int insert(ProductOrder order);

    ProductOrder findByOrderNo(@Param("orderNo") String orderNo);

    ProductOrder findById(@Param("orderId") Integer orderId);

    List<ProductOrder> findByBuyerName(@Param("buyerName") String buyerName, @Param("offset") int offset, @Param("limit") int limit);

    List<ProductOrder> findBySellerName(@Param("sellerName") String sellerName, @Param("offset") int offset, @Param("limit") int limit);

    int countByBuyerName(@Param("buyerName") String buyerName);

    int countBySellerName(@Param("sellerName") String sellerName);

    int updateStatus(@Param("orderId") Integer orderId, @Param("status") String status);
}
