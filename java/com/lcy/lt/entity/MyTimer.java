package com.lcy.lt.entity;

import com.lcy.lt.service.RecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Random;
@Service
public class MyTimer {


    static public String ctr_big_or_small = null;
    static public String ctr_single_or_double = null;
    static public Integer ctr_isbaozi = null;
    static public Integer ctr_n1 = null;
    static public Integer ctr_n2 = null;
    static public Integer ctr_n3 = null;
    final static public long COUNTDOWN_MAX = 5*60;//5分钟 300秒
    static public long countdown_remain = COUNTDOWN_MAX;//当前剩余时间

    @Autowired
    RecordService recordService;

    public void start() {


        new Thread(new Runnable() {
            @Override
            public void run() {
                runInThread();
            }
        }).start();

    }




    void runInThread(){
        while (true) {

            // 获取当前时间
            LocalTime currentTime = LocalTime.now();
            // 计算距离凌晨的秒数
            LocalTime midnight = LocalTime.MIDNIGHT;
            long secondsToMidnight = Math.abs(currentTime.until(midnight, ChronoUnit.SECONDS));
            countdown_remain = COUNTDOWN_MAX - secondsToMidnight % COUNTDOWN_MAX;


//            System.out.println("countdown_remain:" + countdown_remain);
            int[] res = null;
            if (countdown_remain % COUNTDOWN_MAX == 0) {

                if(ctr_n1 != null && ctr_n2 != null && ctr_n3 != null){
                    res = new int[3];
                    res[0] = ctr_n1;
                    res[1] = ctr_n2;
                    res[2] = ctr_n3;
                }else {
                    res = generate(ctr_single_or_double, ctr_big_or_small, ctr_isbaozi);
                }
                int sum = res[0] + res[1] + res[2];
                boolean isdouble = (sum % 2) == 0;
                boolean isbig = sum > 13;

                RecordEntity r = new RecordEntity();
                r.setN1(res[0]);
                r.setN2(res[1]);
                r.setN3(res[2]);
                r.setBigOrSmall(isbig?"大":"小");
                r.setSingleOrDouble(isdouble?"双":"单");
                r.setIsBaozi((res[0]==res[1] && res[0] == res[2])?1:0);
                r.setSum(res[0]+res[1]+res[2]);
                int min5Count = (int) (secondsToMidnight / COUNTDOWN_MAX);
                int index = min5Count==0?288:min5Count;
                r.setIdx(index);
                recordService.save(r);
                ctr_big_or_small = null;
                ctr_single_or_double = null;
                ctr_isbaozi = null;
                ctr_n1 = null;
                ctr_n2 = null;
                ctr_n3 = null;
                try {
                    Thread.sleep(1000);
                    continue;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }



            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

    }






    int[] generate(String singleOrdouble, String bigOrSmall, Integer isBaozi) {

        int[] res = new int[3];
        Random random = new Random();


        while (true) {
            if (isBaozi != null && isBaozi.intValue() == 1) {
                res[0] = random.nextInt(10);
                res[1] = res[0];
                res[2] = res[0];
            } else {
                res[0] = random.nextInt(10);
                res[1] = random.nextInt(10);
                res[2] = random.nextInt(10);
            }

            int sum = res[0] + res[1] + res[2];
            boolean isdouble = (sum % 2)== 0;
            boolean isbig = sum > 13;

            System.out.println("output:"+res[0]+" "+res[1]+" "+res[2]);
            if (singleOrdouble != null) {

                if (singleOrdouble.compareTo("单") == 0 && isdouble)
                    continue;

                if (singleOrdouble.compareTo("双") == 0 && !isdouble)
                    continue;

            }
            if (bigOrSmall != null) {

                if (bigOrSmall.compareTo("大") == 0 && !isbig)
                    continue;

                if (bigOrSmall.compareTo("小") == 0 && isbig)
                    continue;

            }
            return res;
        }
    }


}
