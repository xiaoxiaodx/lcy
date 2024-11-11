package com.lcy.lt.config;

import com.lcy.lt.config.security.*;
import com.lcy.lt.config.security.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.FilterSecurityInterceptor;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;


@Configuration
public class SecurityConfig {


    @Resource
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    CustomFilterInvocationSecurityMetadataSource customFilterInvocationSecurityMetadataSource;
    @Autowired
    CustomUrlDecisionManager customUrlDecisionManager;

    @Resource
    private UserDetailsServiceImpl userDetailsService;


    @Autowired
    private LoginSuccessHandler loginSuccessHandler;

    @Autowired
    private TokenAccessDeniedHandler tokenAccessDeniedHandler;
    @Autowired
    private LoginFailureHandler loginFailureHandler;

    @Autowired
    private CustomLogoutHandler logoutHandler;

    @Autowired
    private UnauthorizedEntryPoint authorizedEntryPoint;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // 自定义从数据库查询用户信息
        http.userDetailsService(userDetailsService);
        http.authorizeRequests()
                // 配置拦截规则
//                .antMatchers(URL_WHITELIST).permitAll()
//                .anyRequest().authenticated()
                .withObjectPostProcessor(new ObjectPostProcessor<FilterSecurityInterceptor>() {
                    @Override
                    public <O extends FilterSecurityInterceptor> O postProcess(O object) {
                        object.setAccessDecisionManager(customUrlDecisionManager);
                        object.setSecurityMetadataSource(customFilterInvocationSecurityMetadataSource);
                        return object;
                    }
                })
                .and()
                .logout()
                .logoutUrl("/doLogout")
                .addLogoutHandler(logoutHandler)
                .permitAll()
//                .deleteCookies()
                // 禁用session
                .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                // 异常处理器
                .and()
                .csrf().disable().exceptionHandling()
                .authenticationEntryPoint(authorizedEntryPoint)
                .accessDeniedHandler(tokenAccessDeniedHandler)
                .and().addFilter(tokenAuthenticationFilter());

        //at: 将filter替换过滤器链中的哪个过滤器
        //before: 将filter放在过滤器链中哪一个之前
        //after: 将filter放在过滤器链中哪一个之后
        http.addFilterAt(loginFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().antMatchers("/css/**", "/js/**", "/index.html","/image/info",
                "/img/**", "/fonts/**", "/favicon.ico", "/verifyCode","/regist","/modify","/forceResetPayPwd",
                "/forceResetLoginPwd","/pay_res","/replacepay_res","/image/onlineCustomerService",
                "/doc.html", "/swagger-ui.html", "/webjars/**", "/swagger-resources/**", "/v2/**");
    }

    @Bean
    public AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * 纳入登录校验过滤器
     *
     * @return
     * @throws Exception
     */
    @Bean
    public TokenAuthenticationFilter tokenAuthenticationFilter() throws Exception {
        return new TokenAuthenticationFilter(authenticationManager());
    }

    @Bean
    PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();

        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                // 直接返回原始密码，不进行任何加密
                return rawPassword.toString();
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                // 比较原始密码和数据库中存储的密码是否相同
                return rawPassword.toString().equals(encodedPassword);
            }
        };
    }

//    @Bean
//    SessionRegistryImpl sessionRegistry() {
//        return new SessionRegistryImpl();
//    }


    @Bean
    LoginFilter loginFilter() throws Exception {
        LoginFilter loginFilter = new LoginFilter();
        loginFilter.setAuthenticationSuccessHandler(loginSuccessHandler);
        loginFilter.setAuthenticationFailureHandler(loginFailureHandler);

        loginFilter.setAuthenticationManager(authenticationManager());
        loginFilter.setFilterProcessesUrl("/doLogin");
//        ConcurrentSessionControlAuthenticationStrategy sessionStrategy = new ConcurrentSessionControlAuthenticationStrategy(sessionRegistry());
//        sessionStrategy.setMaximumSessions(1);
//        loginFilter.setSessionAuthenticationStrategy(sessionStrategy);
//        loginFilter.ad

        return loginFilter;
    }

}