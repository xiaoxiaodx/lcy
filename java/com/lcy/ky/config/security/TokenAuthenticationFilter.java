package com.lcy.ky.config.security;


import com.lcy.ky.entity.RedisUserInfoEntity;
import com.lcy.ky.entity.RoleEntity;
import com.lcy.ky.entity.UserInfoEntity;
import com.lcy.ky.redis.RedisUserinfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.lcy.ky.redis.RedisConstant.token_timeout;

import static java.util.concurrent.TimeUnit.MINUTES;

/**
 * token 过滤器
 * <p>
 * 在首次登录成功后，LoginSuccessHandler将生成token，并返回给前端。
 * 在之后的所有请求中（包括再次登录请求），都会携带此token信息。
 * 我们需要写一个token过滤器TokenAuthenticationFilter，
 * 当前端发来的请求有JWT信息时，该过滤器将检验JWT是否正确以及是否过期，
 * 若检验成功，则获取token中的信息，组合前缀生成一个key，检索redis数据库获得用户实体类，并将用户信息告知Spring Security，
 * 后续我们就能调用security的接口获取到当前登录的用户信息。
 * <p>
 * 若前端发的请求不含JWT，我们也不能拦截该请求，因为一般的项目都是允许匿名访问的，
 * 有的接口允许不登录就能访问，没有JWT也放行是安全的，因为我们可以通过Spring Security进行权限管理，
 * 设置一些接口需要权限才能访问，不允许匿名访问
 */
public class TokenAuthenticationFilter extends BasicAuthenticationFilter {


    @Autowired
    RedisUserinfo redisUserinfo;



    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public TokenAuthenticationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {

        //1.获取前端token,并校验
//        logger.info("doFilterInternal");
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            //token为空直接放行,让后续过滤器链来执行
            chain.doFilter(request, response);
            return;
        }
        //2.获取redis中存储的数据
        RedisUserInfoEntity userInfoEntity = redisUserinfo.getTokenUser(token);
//        //3.判断是否为空,即是否为无效key
        if (userInfoEntity == null) {
            throw new AccountExpiredException("token 已过期");
        }
        //4.若token对应账户不为空,那么将查询出来的对象转化为account对象
        List<RoleEntity> rolelist = new ArrayList<>();
        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setName((userInfoEntity.getRole()));
        rolelist.add(roleEntity);

        List<GrantedAuthority> grantedAuthorityList = rolelist.stream()
                .map(authority -> new SimpleGrantedAuthority(authority.getAuthority()))
                .collect(Collectors.toList());
//
//        //5.构建UsernamePasswordAuthenticationToken,这里密码为null，是因为提供了正确的Token,实现自动登录
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userInfoEntity.getUsername(), null, grantedAuthorityList);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
//
//        //6.刷新token有效期
        redisUserinfo.updateTokenExpire(token);

        //7.过滤器继续执行
        chain.doFilter(request, response);

    }
}
