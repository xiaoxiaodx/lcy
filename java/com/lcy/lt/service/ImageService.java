package com.lcy.lt.service;

import com.lcy.lt.entity.ImageEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-29
 */
public interface ImageService extends IService<ImageEntity> {


     List<ImageEntity> banner();
     List<ImageEntity> onlineCustomerService();
}
