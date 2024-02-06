package com.lcy.ky.service;

import com.lcy.ky.entity.ShareEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.response.ResponseInfo;

import java.math.BigDecimal;

/**
 * <p>
 * 产品:股份	 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface ShareService extends IService<ShareEntity> {
    ResponseInfo purchaseShare(Integer userid, Integer shareId, BigDecimal price, ShareEntity shareEntity);
}
