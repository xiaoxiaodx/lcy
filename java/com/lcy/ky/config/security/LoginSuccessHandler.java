package com.lcy.ky.config.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.redis.RedisUserinfo;
import com.lcy.ky.response.ResponseInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


import static java.util.concurrent.TimeUnit.MINUTES;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {


    @Autowired
    RedisUserinfo redisUserinfo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        UserInfoEntity userInfo = (UserInfoEntity) authentication.getPrincipal();
//        //List<RoleEntity> authorityList = roleService.getAllRolesByUserId(userInfo.getId());
//        List<RoleEntity> authorityList = userInfo.getRoles();
//
//        List<GrantedAuthority> grantedAuthorityList = authorityList.stream()
//                .map(authority -> new SimpleGrantedAuthority(authority.getAuthority()))
//                .collect(Collectors.toList());
//        SecurityContextHolder.getContext().setAuthentication(
//                new UsernamePasswordAuthenticationToken(userInfo.getUsername(), userInfo.getPassword(), grantedAuthorityList));
//

        String token = userInfo.getToken();

        response.setContentType("application/json;charset=utf-8");
        response.setHeader("token", token);

        PrintWriter out = response.getWriter();

        userInfo.setPassword(null);
        userInfo.setPayPassword(null);
        //request.getSession().setAttribute("user", userInfo);


        redisUserinfo.setTokenUser(userInfo);


        ResponseInfo ok = ResponseInfo.success(null);

        ObjectMapper objectMapper = new ObjectMapper();
//为jackjson注册序列化提供能力的对象
        JavaTimeModule javaTimeModule = new JavaTimeModule();
//系列化时间格式化
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
//反序列化时间格式化
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
//注册进入jackson
        objectMapper.registerModule(javaTimeModule);


        String s = objectMapper.writeValueAsString(ok);
        out.write(s);
        out.flush();
        out.close();

    }
}
