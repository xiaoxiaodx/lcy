package com.lcy.ky.config.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.response.ResponseInfo;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

@Component
public class CustomLogoutHandler implements LogoutHandler {

    @Autowired
    RedisUserinfo redisUserinfo;

    @SneakyThrows
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication)  {


//        if (authentication != null) {
//            new SecurityContextLogoutHandler().logout(request, response, authentication);
            //TODO:获取到token信息,删除Redis中的数据
            //1.获取到的token信息
            String token = request.getHeader("token");
            //2.使用token来删除redis数据

//        }

        RedisUserInfoEntity loginusr = redisUserinfo.getTokenUser(token);
        if(loginusr != null)
            redisUserinfo.deleteUserinfo(loginusr.getUsername());

        redisUserinfo.deleteToken(token);

        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = null;

        out = response.getWriter();
        ResponseInfo ok = ResponseInfo.success("退出成功!");
        String s = new ObjectMapper().writeValueAsString(ok);
        out.write(s);
        out.flush();
        out.close();


    }
}
