package com.lcy.ky.service;

import com.lcy.ky.entity.ProductEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.response.ResponseInfo;

import java.math.BigDecimal;

/**
 * <p>
 * xny 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface ProductService extends IService<ProductEntity> {
    ResponseInfo purchaseProduct(Integer userid, Integer productId, BigDecimal price, String productName);
}
