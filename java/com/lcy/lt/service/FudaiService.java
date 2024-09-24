package com.lcy.lt.service;

import com.lcy.lt.entity.FudaiEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-09-12
 */
public interface FudaiService extends IService<FudaiEntity> {
    void updateInventory(int count);
}
