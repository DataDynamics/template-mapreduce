package com.yourcompany.hadoop.mapreduce.generate;

import org.apache.commons.lang.math.RandomUtils;
import org.apache.hadoop.conf.Configuration;

import java.text.SimpleDateFormat;
import java.util.Random;

/*
EQP_INDEX,UNIT_INDEX,TRACE_PARAM_INDEX,ACT_DATE,SENSOR_VALN,LOT_ID,PPID,RECIPEID,CH_STEP,STEPSEQ,PART_ID,SLOT_NO,SUBSTRATE_ID,LOTTYPE,STATUS,CURDATE
101,1011,100146,2021-02-12 22:07:00,0.5360,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100147,2021-02-12 22:07:00,0.4790,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100148,2021-02-12 22:07:00,-210.1720,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100149,2021-02-12 22:07:00,-21677.5660,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100150,2021-02-12 22:07:00,-43144.9610,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100151,2021-02-12 22:07:00,-64612.3550,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100152,2021-02-12 22:07:00,-86079.7500,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100153,2021-02-12 22:07:00,-107547.1440,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100154,2021-02-12 22:07:00,-129014.5390,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
101,1011,100155,2021-02-12 22:07:00,-150481.9330,G000000000,PP1,R1,1,S001,83A,7,G000000000001,Z,T,2021-05-12 20:03:56
 */
public class RowGenerator {

    private static Random random = new Random();

    // 생성할 날짜 포맷. 날짜 포맷이 변경되는 경우 여기를 수정한다.
    private static SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static String generate(int index, Configuration configuration) {
        // 램덤으로 생성할 데이터를 여기에서 정의한다.
        String EQP_INDEX = String.valueOf(org.apache.commons.lang3.RandomUtils.nextInt(900, 999)); // 900 ~ 999 까지 처리
        String UNIT_INDEX = "2012";
        String TRACE_PARAM_INDEX = String.valueOf(RandomUtils.nextInt(1000000));
        String ACT_DATE = "2020-11-0" + RandomUtils.nextInt(9) + " 22:07:00";
        String SENSOR_VALN = "-" + RandomUtils.nextInt(9999) + "." + RandomUtils.nextInt(9999);
        String LOT_ID = "G100000000";
        String PPID = "PP1";
        String RECIPEID = "R1";
        String CH_STEP = "1";
        String STEPSEQ = "S101";
        String PART_ID = "83A";
        String SLOT_NO = "7";
        String SUBSTRATE_ID = "G10000000000" + RandomUtils.nextInt(9);
        String LOTTYPE = "Z";
        String STATUS = "T";
        String CURDATE = "2021-05-12 20:03:56";

        String randomRecord = String.format(
                "%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                EQP_INDEX, UNIT_INDEX, TRACE_PARAM_INDEX, ACT_DATE, SENSOR_VALN,
                LOT_ID, PPID, RECIPEID, CH_STEP, STEPSEQ, PART_ID, SLOT_NO, SUBSTRATE_ID, LOTTYPE, STATUS, CURDATE
        );
        return randomRecord;
    }

}
