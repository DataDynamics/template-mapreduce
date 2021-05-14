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

    public static int min_eqp_index = 101;
    public static int max_eqp_index = 217;
    public static int min_trace_param_index = 100001;
    public static int max_trace_param_index = 100001 + 696;
    public static int min_substrate_id = 1;
    public static int max_substrate_id = 861;
    public static int min_ch_step = 1;
    public static int max_ch_step = 10;
    public static int min_stepseq = 1;
    public static int max_stepseq = 10;

    /*
    0. 기본 데이터
    1. ch_step 컬럼의 값을 1씩 증가하면서 증식
    2. stepseq 컬럼의 값을 1씩 증가하면서 증식
    3. 2번 데이터셋을 substrate_id 컬럼의 값을 1씩 증가하면서 증식
    4. 3번 데이터셋을 eqp_index컬럼의 값을 1씩 증가하면서 증식
    단, eqp_index가 증가할때마다 substrate_id도 셋트로 증가해야 함.
    */
    public static String generate(int index, Configuration configuration, String actDate, String eqpIndex) {
        // 램덤으로 생성할 데이터를 여기에서 정의한다.
        String EQP_INDEX = eqpIndex;
        String UNIT_INDEX = "2012";
        String TRACE_PARAM_INDEX = "" + org.apache.commons.lang3.RandomUtils.nextInt(min_trace_param_index, max_trace_param_index);
        String ACT_DATE = actDate + " 22:07:00"; // 날짜 별 변경
        String SENSOR_VALN = "-" + RandomUtils.nextInt(9999) + "." + RandomUtils.nextInt(9999);
        String LOT_ID = "G100000000";
        String PPID = "PP1";
        String RECIPEID = "R1";
        String CH_STEP = String.valueOf(org.apache.commons.lang3.RandomUtils.nextInt(min_ch_step, max_ch_step));
        String STEPSEQ = "S" + String.format("%2d", org.apache.commons.lang3.RandomUtils.nextInt(min_stepseq, max_stepseq)); // 증가 대상
        String PART_ID = "83A";
        String SLOT_NO = "7";
        String SUBSTRATE_ID = "G100000000" + String.format("%3d", org.apache.commons.lang3.RandomUtils.nextInt(min_substrate_id, max_substrate_id)); // 증가 대상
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
