package com.lcy.ky.interceptor;



import com.lcy.ky.utils.AccessLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.concurrent.TimeUnit;


@Component
public class ApiAccessInterceptor implements HandlerInterceptor {
    @Autowired
    RedisTemplate redisTemplate;

    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

//        logger.info("preHandle");
//       1. 判断请求是否属于方法的请求
        if (handler instanceof HandlerMethod) {
//       2. 取出当前方法的对象
            HandlerMethod handler1 = (HandlerMethod) handler;
//       3. 获取方法中的注解,看是否有该注解
            AccessLimit accessLimit = handler1.getMethodAnnotation(AccessLimit.class);
//            3.1 : 不包含此注解,则不进行操作
            if (accessLimit != null) {
//                3.2 ： 判断请求是否受限制
                if (isLimit(request, accessLimit)) {
                    render(response, "{\"code\":\"403\",\"msg\":\"请求过快\"}");
                    return false;
                }
            }
        }
        //logger.info("preHandle1");
        return true;
    }

    //判断请求是否受限
    public boolean isLimit(HttpServletRequest request, AccessLimit accessLimit) {
        // 受限的redis 缓存key ,因为这里用浏览器做测试，我就用sessionid 来做唯一key,如果是app ,可以使用 用户ID 之类的唯一标识。
        String api_key = request.getServletPath()+"_accesslimit";
        String api_token_key = request.getServletPath() +"_accesslimit_"+ request.getHeader("token");


        //logger.info("限制判断:"+api_key+","+request.getHeader("token"));

        // 从缓存中获取，当前这个请求访问了几次
        Integer apiCount = (Integer) redisTemplate.opsForValue().get(api_key);

        //logger.info("api访问次数:"+apiCount);

        if (apiCount == null) {
            redisTemplate.opsForValue().set(api_key, 1, accessLimit.apiCycle(), TimeUnit.SECONDS);
        }else {
            if(apiCount.intValue()>=accessLimit.apiMaxCount())
                return true;
            redisTemplate.opsForValue().increment(api_key);
        }

        //从缓存中获取，当前这个token对应的请求访问了几次
        Integer apiTokenCount = (Integer) redisTemplate.opsForValue().get(api_token_key);

        //logger.info("当前token,api访问次数:"+apiTokenCount);
        if (apiTokenCount == null) {
            //初始 次数
            redisTemplate.opsForValue().set(api_token_key, 1, accessLimit.apiTokenCycle(), TimeUnit.SECONDS);

        } else {

            if (apiTokenCount.intValue() >= accessLimit.apiTokenMaxCount()) {
                return true;
            }
            // 次数自增
            redisTemplate.opsForValue().increment(api_token_key);
        }
        //logger.info("逻辑结束！");
        return false;
    }

    private void render(HttpServletResponse response, String cm) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        OutputStream out = response.getOutputStream();
        out.write(cm.getBytes("UTF-8"));
        out.flush();
        out.close();
    }
}
