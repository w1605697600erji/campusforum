package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.ProductOrder;
import com.demo.entity.SecondHandProduct;
import com.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<Map<String, Object>> getProductList(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        try {
            Map<String, Object> data = productService.getProductList(category, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取商品列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/{productId}")
    public Result<SecondHandProduct> getProductById(@PathVariable Integer productId) {
        try {
            SecondHandProduct product = productService.getProductById(productId);
            if (product == null) return Result.error("商品不存在");
            return Result.success(product);
        } catch (Exception e) {
            return Result.error("获取商品详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    public Result<SecondHandProduct> createProduct(@RequestBody SecondHandProduct product, Authentication authentication) {
        try {
            product.setUserName(authentication.getName());
            SecondHandProduct created = productService.createProduct(product);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error("发布商品失败：" + e.getMessage());
        }
    }

    @PutMapping("/{productId}")
    public Result<Void> updateProduct(@PathVariable Integer productId, @RequestBody SecondHandProduct product, Authentication authentication) {
        try {
            SecondHandProduct existing = productService.getProductById(productId);
            if (existing == null) return Result.error("商品不存在");
            if (!existing.getUserName().equals(authentication.getName())) return Result.error("无权编辑此商品");
            product.setProductId(productId);
            productService.updateProduct(product);
            return Result.success();
        } catch (Exception e) {
            return Result.error("更新商品失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{productId}")
    public Result<Void> deleteProduct(@PathVariable Integer productId, Authentication authentication) {
        try {
            SecondHandProduct existing = productService.getProductById(productId);
            if (existing == null) return Result.error("商品不存在");
            if (!existing.getUserName().equals(authentication.getName())) return Result.error("无权删除此商品");
            productService.deleteProduct(productId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除商品失败：" + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<Map<String, Object>> getMyProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer pageSize,
            Authentication authentication) {
        try {
            Map<String, Object> data = productService.getMyProducts(authentication.getName(), page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取我的商品失败：" + e.getMessage());
        }
    }

    @PostMapping("/{productId}/buy")
    public Result<ProductOrder> buyProduct(@PathVariable Integer productId, Authentication authentication) {
        try {
            ProductOrder order = productService.createOrder(productId, authentication.getName());
            if (order == null) return Result.error("购买失败，商品不可购买");
            return Result.success(order);
        } catch (Exception e) {
            return Result.error("购买失败：" + e.getMessage());
        }
    }

    @GetMapping("/orders/my")
    public Result<Map<String, Object>> getMyOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        try {
            Map<String, Object> data = productService.getMyOrders(authentication.getName(), page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取订单失败：" + e.getMessage());
        }
    }

    @GetMapping("/orders/seller")
    public Result<Map<String, Object>> getMySellerOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        try {
            Map<String, Object> data = productService.getMySellerOrders(authentication.getName(), page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取卖家订单失败：" + e.getMessage());
        }
    }

    @PutMapping("/orders/{orderId}/pay")
    public Result<Void> payOrder(@PathVariable Integer orderId, Authentication authentication) {
        try {
            if (productService.payOrder(orderId, authentication.getName())) {
                return Result.success();
            }
            return Result.error("付款失败，订单状态不正确");
        } catch (Exception e) {
            return Result.error("付款失败：" + e.getMessage());
        }
    }

    @PutMapping("/orders/{orderId}/confirm")
    public Result<Void> confirmOrder(@PathVariable Integer orderId, Authentication authentication) {
        try {
            if (productService.confirmOrder(orderId, authentication.getName())) {
                return Result.success();
            }
            return Result.error("确认失败，订单状态不正确或无权操作");
        } catch (Exception e) {
            return Result.error("确认失败：" + e.getMessage());
        }
    }

    @PutMapping("/orders/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Integer orderId, Authentication authentication) {
        try {
            if (productService.cancelOrder(orderId, authentication.getName())) {
                return Result.success();
            }
            return Result.error("取消失败，订单已完成或无权操作");
        } catch (Exception e) {
            return Result.error("取消失败：" + e.getMessage());
        }
    }
}
