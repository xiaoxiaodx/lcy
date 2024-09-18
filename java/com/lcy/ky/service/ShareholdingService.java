package com.lcy.ky.service;

import com.lcy.ky.entity.ShareholdingEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 股权 服务类
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
public interface ShareholdingService extends IService<ShareholdingEntity> {

    void updateInventory(int count);
}
