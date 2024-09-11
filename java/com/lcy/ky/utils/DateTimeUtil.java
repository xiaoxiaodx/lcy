package com.lcy.ky.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.lcy.ky.response.ResponseInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class DateTimeUtil {

    static RestTemplate restTemplate = new RestTemplate();

    static String holidyUrl = "http://timor.tech/api/holiday/year";

    //时间范围
    public static boolean isWithinRange(LocalTime startT,LocalTime endT) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = LocalDateTime.of(now.toLocalDate(), startT);
        LocalDateTime endTime = LocalDateTime.of(now.toLocalDate(), endT);
//        LocalDateTime startTime = LocalDateTime.of(now.toLocalDate(), LocalTime.of(9, 0));
//        LocalDateTime endTime = LocalDateTime.of(now.toLocalDate(), LocalTime.of(17, 0));
        boolean isWithinRange = !now.isBefore(startTime) && !now.isAfter(endTime);
        return isWithinRange;

    }


    /**
     * @param date 格式为MM-dd
     * @return
     *
     *       DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
     */
    public static boolean isHoliday(String date) {
        HttpHeaders headers = new HttpHeaders();
        LocalDateTime now = LocalDateTime.now();

        ResponseEntity<String> response = restTemplate.exchange(holidyUrl, HttpMethod.GET, new HttpEntity(null, headers), String.class);

        JSONObject jsonObject = JSONObject.parseObject(response.getBody());

        if (jsonObject.containsKey("code")) {
            Integer code = jsonObject.getInteger("code");
            if (code == 0) {


                JSONObject holidayjson = jsonObject.getJSONObject("holiday");
                JSONObject datejson = holidayjson.getJSONObject(date);

                if (datejson != null) {

                    boolean holiday = datejson.getBoolean("holiday");

                    if (holiday)
                        return true;

                }
            }
            response.getBody();
        }
        return false;
    }

    public static JSONObject findJSONObjectByKey(JSONArray jsonArray, String key) {
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            if (jsonObject.containsKey(key)) {
                return jsonObject;
            }
        }
        return null;
    }


}
