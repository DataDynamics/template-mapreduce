package com.yourcompany.hadoop.mapreduce.generate;

import org.apache.hadoop.io.MapWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.InputSplit;
import org.apache.hadoop.mapreduce.RecordReader;
import org.apache.hadoop.mapreduce.TaskAttemptContext;

import java.io.IOException;
import java.security.InvalidParameterException;

import static com.yourcompany.hadoop.mapreduce.generate.RandomStackOverflowInputFormat.NUM_RECORDS_PER_TASK;

/**
 * 랜덤으로 데이터를 생성하기 위해서 빈 입력 파일을 처리하는 Record Reader.
 */
public class RandomStackoverflowRecordReader extends RecordReader<MapWritable, NullWritable> {

    private int numRecordsToCreate = 0;
    private TaskAttemptContext context;
    private int createdRecords = 0;

    private MapWritable key = new MapWritable();
    private NullWritable value = NullWritable.get();

    String eqpIndex = String.valueOf(org.apache.commons.lang3.RandomUtils.nextInt(101, 217));

    @Override
    public void initialize(InputSplit split, TaskAttemptContext context) throws IOException, InterruptedException {
        this.context = context;

        // 생성할 레코드의 개수
        this.numRecordsToCreate = context.getConfiguration().getInt(NUM_RECORDS_PER_TASK, -1);
        if (numRecordsToCreate < 0) {
            // 생성할 레코드의 개수를 설정하지 않으면 예외를 발생시킨다.
            throw new InvalidParameterException(NUM_RECORDS_PER_TASK + " is not set.");
        }
    }

    /**
     * 원 동작은 HDFS의 Input Split에서 데이터를 로딩하는 역할을 하나 데이터가 없고 임의로 생성하는 것이므로
     * 여기에서는 마치 읽은 것처럼 Key Value를 생성하여 만들어 낸다. 단 생성할 레코드의 개수만큼 만들어낸다.
     */
    @Override
    public boolean nextKeyValue() throws IOException, InterruptedException {
        // 생성할 레코드의 개수를 지정하면 그 개수 만큼 생성한다.
        String actDate = context.getConfiguration().get("act-date");
        if (createdRecords < numRecordsToCreate) {
            key.put(new Text("data"), new Text(RowGenerator.generate(createdRecords, context.getConfiguration(), actDate, eqpIndex)));
            key.put(new Text("act-date"), new Text(actDate));
            key.put(new Text("eqp-index"), new Text(eqpIndex));
            ++createdRecords;
            return true;
        } else {
            // 생성할 레코드의 개수를 초과하면 중지한다.
            return false;
        }
    }

    @Override
    public MapWritable getCurrentKey() throws IOException, InterruptedException {
        return key;
    }

    @Override
    public NullWritable getCurrentValue() throws IOException, InterruptedException {
        return value;
    }

    @Override
    public float getProgress() throws IOException, InterruptedException {
        // 진행 상태를 YARN에 리포팅한다.
        return (float) createdRecords / (float) numRecordsToCreate;
    }

    @Override
    public void close() throws IOException {
        // nothing to do here...
    }
}