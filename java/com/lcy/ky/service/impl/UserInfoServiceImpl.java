package com.lcy.ky.service.impl;

import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.mapper.UserInfoMapper;
import com.lcy.ky.service.UserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfoEntity> implements UserInfoService {

    @Autowired
    UserInfoMapper userInfoMapper;

    @Override
    public int batchUpdateIpo(List<UserInfoEntity> list) {
        return userInfoMapper.batchUpdateIpo(list);
    }

    @Override
    public int batchUpdateJbjNextIncomeTime(List<UserInfoEntity> list) {
        return userInfoMapper.batchUpdateJbjNextIncomeTime(list);
    }

    @Override
    public int batchUpdateCash(List<UserInfoEntity> list) {
        return userInfoMapper.batchUpdateCash(list);
    }


    @Override
    public int batchUpdateJxbIncome(List<UserInfoEntity> list) {
        return userInfoMapper.batchUpdateJxbIncome(list);
    }

    @Override
    public int batchUpdateAchievement(List<UserInfoEntity> list) {
        return userInfoMapper.batchUpdateAchievement(list);
    }



    @Override
    public List<UserInfoEntity> batchSelectByParenId(List<Integer> ids) {
        return userInfoMapper.batchSelectByParenId(ids);
    }
}
