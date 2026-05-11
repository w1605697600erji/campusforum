package com.demo.service;

import com.demo.entity.ProductOrder;
import com.demo.entity.SecondHandProduct;
import com.demo.mapper.ProductMapper;
import com.demo.mapper.ProductOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductOrderMapper productOrderMapper;

    public SecondHandProduct createProduct(SecondHandProduct product) {
        if (product.getStatus() == null) product.setStatus("on_sale");
        if (product.getViewCount() == null) product.setViewCount(0);
        if (product.getWantCount() == null) product.setWantCount(0);
        productMapper.insert(product);
        return product;
    }

    public SecondHandProduct getProductById(Integer productId) {
        productMapper.incrementViewCount(productId);
        return productMapper.findById(productId);
    }

    public Map<String, Object> getProductList(String category, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<SecondHandProduct> products;
        int total;
        if (category != null && !category.isEmpty()) {
            products = productMapper.findByCategory(category, offset, pageSize);
            total = productMapper.countByCategory(category);
        } else {
            products = productMapper.findByStatus("on_sale", offset, pageSize);
            total = productMapper.countByStatus("on_sale");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("products", products);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public Map<String, Object> getMyProducts(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<SecondHandProduct> products = productMapper.findByUserName(userName, offset, pageSize);
        int total = productMapper.countByUserName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("products", products);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean updateProduct(SecondHandProduct product) {
        return productMapper.update(product) > 0;
    }

    public boolean deleteProduct(Integer productId) {
        return productMapper.deleteById(productId) > 0;
    }

    @Transactional
    public ProductOrder createOrder(Integer productId, String buyerName) {
        SecondHandProduct product = productMapper.findById(productId);
        if (product == null || !"on_sale".equals(product.getStatus())) {
            return null;
        }
        if (product.getUserName().equals(buyerName)) {
            return null; // 不能买自己的
        }

        ProductOrder order = new ProductOrder();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        order.setProductId(productId);
        order.setSellerName(product.getUserName());
        order.setBuyerName(buyerName);
        order.setProductName(product.getProductName());
        order.setProductImage(product.getProductImages() != null ? product.getProductImages().split(",")[0] : null);
        order.setPrice(product.getPrice());
        order.setStatus("pending_payment");

        productOrderMapper.insert(order);
        productMapper.updateStatus(productId, "reserved");
        return order;
    }

    public Map<String, Object> getMyOrders(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<ProductOrder> orders = productOrderMapper.findByBuyerName(userName, offset, pageSize);
        int total = productOrderMapper.countByBuyerName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("orders", orders);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean updateOrderStatus(Integer orderId, String status) {
        return productOrderMapper.updateStatus(orderId, status) > 0;
    }

    public Map<String, Object> getMySellerOrders(String userName, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<ProductOrder> orders = productOrderMapper.findBySellerName(userName, offset, pageSize);
        int total = productOrderMapper.countBySellerName(userName);

        Map<String, Object> result = new HashMap<>();
        result.put("orders", orders);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        return result;
    }

    public boolean confirmOrder(Integer orderId, String sellerName) {
        ProductOrder order = productOrderMapper.findById(orderId);
        if (order == null || !order.getSellerName().equals(sellerName)) {
            return false;
        }
        if (!"paid".equals(order.getStatus())) {
            return false;
        }
        productOrderMapper.updateStatus(orderId, "completed");
        productMapper.updateStatus(order.getProductId(), "sold");
        return true;
    }

    public boolean cancelOrder(Integer orderId, String userName) {
        ProductOrder order = productOrderMapper.findById(orderId);
        if (order == null) return false;
        // 买家或卖家都可以取消
        if (!order.getBuyerName().equals(userName) && !order.getSellerName().equals(userName)) {
            return false;
        }
        if ("completed".equals(order.getStatus())) {
            return false;
        }
        productOrderMapper.updateStatus(orderId, "cancelled");
        productMapper.updateStatus(order.getProductId(), "on_sale");
        return true;
    }

    public boolean payOrder(Integer orderId, String buyerName) {
        ProductOrder order = productOrderMapper.findById(orderId);
        if (order == null || !order.getBuyerName().equals(buyerName)) {
            return false;
        }
        if (!"pending_payment".equals(order.getStatus())) {
            return false;
        }
        productOrderMapper.updateStatus(orderId, "paid");
        return true;
    }
}
