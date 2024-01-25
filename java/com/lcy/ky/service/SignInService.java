package com.lcy.ky.service;

import com.lcy.ky.entity.SignInEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import io.lettuce.core.dynamic.annotation.Param;

import java.time.LocalDate;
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

}
