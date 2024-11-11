package com.lcy.lt.redis;

public class RedisConstant {

    public static final String user_list = "user_list";//用户列表

    public static final String user_map = "user_map";//用户列表


    public static final String role_list = "role_list";//角色列表

    public static final String user_role_list = "user_role_list";//用户角色表
    public static final String privilege_role_map = "privilege_role_map";//权限 及 拥有该权限的角色


    public static final String goods_map = "goods_map";//商品列表

    public static final String Key_Userinfo = "_userinfo"; //key是user_name,值是用户信息

    public static final String Key_Withdrawal = "_withdrawal_"; //key是user_name,值是用户信息

    public static final String Key_Withdrawal_Balance = "_withdrawal_balance"; //key是user_name,值是用户信息

    public static final String Key_token_user = "token_username"; //key是user_name,值是用户信息

    public static final Integer token_timeout = 30; // 30 分钟



    public static final String User_Cash = "user_cash";//用户现金

    public static final String User_SIgn = "user_sign_";//用户签到



    public static final String User_Pay_Expire = "user_pay_expire_";//用户签到

}
