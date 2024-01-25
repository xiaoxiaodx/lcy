package com.lcy.ky.service.impl;

import com.lcy.ky.entity.SignInEntity;
import com.lcy.ky.mapper.SignInMapper;
import com.lcy.ky.service.SignInService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author dmj
 * @since 2024-01-11
 */
@Service
public class SignInServiceImpl extends ServiceImpl<SignInMapper, SignInEntity> implements SignInService {


    @Autowired
    SignInMapper signInMapper;

    @Override
    public int batchInsert(List<SignInEntity> list) {
        return signInMapper.batchInsert(list);
    }

    @Override
    public List<SignInEntity> monthList(int userid,int year,int month) {
        return signInMapper.monthList(userid,year,month);
    }
}
