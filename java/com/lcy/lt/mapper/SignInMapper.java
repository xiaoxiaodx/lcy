package com.lcy.lt.mapper;

import com.lcy.lt.entity.SignInEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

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
    int batchInsert(List<SignInEntity> list);
}
