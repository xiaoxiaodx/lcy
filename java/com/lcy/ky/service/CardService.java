package com.lcy.ky.service;

import com.lcy.ky.entity.CardEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lcy.ky.response.ResponseInfo;

import java.math.BigDecimal;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface CardService extends IService<CardEntity> {
    ResponseInfo purchaseCard(Integer userid, Integer cardId, BigDecimal price, String cardName);
}
