package com.lcy.ky.config.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.lcy.ky.response.ResponseCodeEnums;
import com.lcy.ky.response.ResponseInfo;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@Component
public class UnauthorizedEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {


//        response.setContentType("application/json;charset=utf-8");
//        PrintWriter out = response.getWriter();
//        HttpServletResponse resp = event.getResponse();
//        resp.setContentType("application/json;charset=utf-8");
//        resp.setStatus(401);
//        ResponseInfo ok = ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_401,"请先登录");
//        String s = new ObjectMapper().writeValueAsString(ok);
//        out.write(s);
//        out.flush();
//        out.close();



        response.setContentType("application/json;charset=utf-8");
        response.setStatus(200);
        PrintWriter out = response.getWriter();
        ResponseInfo ok = ResponseInfo.fail(ResponseCodeEnums.HTTP_STATUS_401,null);
        String s = new ObjectMapper().writeValueAsString(ok);
        out.write(s);
        out.flush();
        out.close();


    }
}
