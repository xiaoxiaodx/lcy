package com.lcy.ky.config.security;


import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.entity.RoleEntity;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.redis.RedisUserinfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    RedisUserinfo redisUserinfo;


    private Logger log = LoggerFactory.getLogger(this.getClass());
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UserInfoEntity userInfo = redisUserinfo.getUserInfoEntity(username);
        if (null == userInfo) {
            throw new UsernameNotFoundException("用户名不存在");
        }

        List<RoleEntity> roles = new ArrayList<>();

        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setName((userInfo.getRole()));
        roles.add(roleEntity);
        userInfo.setRoles(roles);

        return userInfo;
    }




}