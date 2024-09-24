package com.lcy.lt.utils;

/**
 * 正则表达式工具
 */
public class RegUtils {

    /**
     * 校验手机号是否合法
     * 参考：https://blog.csdn.net/u011415782/article/details/85601655
     * @param phone
     * @return
     */
    public static boolean checkPhone(String phone) {
        String reg = "^[1](([3][0-9])|([4][5-9])|([5][0-3,5-9])|([6][5,6])|([7][0-8])|([8][0-9])|([9][1,8,9]))[0-9]{8}$";
        return phone.matches(reg);
    }

    /**
     * 校验邮箱是否合法
     * 参考：https://www.cnblogs.com/lst619247/p/9289719.html
     * @param email
     * @return
     */
    public static boolean checkEmail(String email) {
        String reg = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$";
        return email.matches(reg);
    }

    /**
     * 校验身份证号是否合法
     * 参考：https://blog.csdn.net/qiphon3650/article/details/95541641
     * @param idCard
     * @return
     */
    public static boolean checkIdCard(String idCard) {
        String reg = "^[1-9]\\d{5}(18|19|20|(3\\d))\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
        return idCard.matches(reg);
    }
}

