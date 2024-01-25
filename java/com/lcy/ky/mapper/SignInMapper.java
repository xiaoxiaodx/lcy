package com.lcy.ky.mapper;

import com.lcy.ky.entity.SignInEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.time.LocalDate;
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
