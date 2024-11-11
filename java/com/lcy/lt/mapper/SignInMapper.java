package com.lcy.lt.mapper;

import com.lcy.lt.entity.SignInEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
public interface SignInMapper extends BaseMapper<SignInEntity> {
    List<SignInEntity> monthList(int userid,int year,int month);
    List<SignInEntity> signBeforedays(int userid, int days);
    int batchInsert(List<SignInEntity> list);
}
