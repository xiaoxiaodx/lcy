package com.lcy.lt.config.security;




import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.access.SecurityConfig;
import org.springframework.security.web.FilterInvocation;
import org.springframework.security.web.access.intercept.FilterInvocationSecurityMetadataSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.util.Collection;
import java.util.List;

/**
 * @作者 江南一点雨
 * @公众号 江南一点雨
 * @微信号 a_java_boy
 * @GitHub https://github.com/lenve
 * @博客 http://wangsong.blog.csdn.net
 * @网站 http://www.javaboy.org
 * @时间 2019-09-29 7:37
 *
 * 这个类的作用，主要是根据用户传来的请求地址，分析出请求需要的角色
 */
@Component
public class CustomFilterInvocationSecurityMetadataSource implements FilterInvocationSecurityMetadataSource {

    AntPathMatcher antPathMatcher = new AntPathMatcher();





    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Collection<ConfigAttribute> getAttributes(Object object) throws IllegalArgumentException {


//        logger.info("getAttributes");
        String requestUrl = ((FilterInvocation) object).getRequestUrl();
        //权限列表返回
        //List<PrivilegeEntity> privilegeEntities = privilegeService.getAllPrivilegeWithRole();

//        List<PrivilegeEntity> privilegeEntities = redisRole.privilegeRoleMap();
//
//        for (PrivilegeEntity privilegeEntity : privilegeEntities) {
//            if (antPathMatcher.match(privilegeEntity.getUrl(), requestUrl)) {
//                List<RoleEntity> roles = privilegeEntity.getRoles();
//                String[] str = new String[roles.size()];
//                for (int i = 0; i < roles.size(); i++) {
//                    str[i] = roles.get(i).getName();
//                }
//                return SecurityConfig.createList(str);
//            }
//        }

//        logger.info("getAttributes  222");
        return SecurityConfig.createList("ROLE_LOGIN");
//        return SecurityConfig.createList("");
    }

    @Override
    public Collection<ConfigAttribute> getAllConfigAttributes() {
        return null;
    }

    @Override
    public boolean supports(Class<?> clazz) {
        return true;
    }
}
