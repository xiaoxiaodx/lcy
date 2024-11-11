package com.lcy.lt.service;

import com.lcy.lt.entity.SignInEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface SignInService extends IService<SignInEntity> {
    int batchInsert(List<SignInEntity> list);

    List<SignInEntity> monthList(@Param("userid")int userid, @Param("year")int year,@Param("month") int month);
    List<SignInEntity> signBeforedays(@Param("userid")int userid, @Param("days")int days);

}
