package com.yourcompany.hadoop.mapreduce.generate;

import org.apache.hadoop.filecache.DistributedCache;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class RandomStackOverflowInputFormat extends InputFormat<Text, NullWritable> {

    public static final String NUM_MAP_TASKS = "random.generator.map.tasks";
    public static final String NUM_RECORDS_PER_TASK = "random.generator.num.records.per.map.task";

    @Override
    public List<InputSplit> getSplits(JobContext job) throws IOException {
        // Map Task의 개수를 확인한다.
        int numSplits = job.getConfiguration().getInt(NUM_MAP_TASKS, -1);
        if (numSplits <= 0) {
            // Map Task가 0이거나 작으면 더이상 MapReduce Job을 진행할 수 없다.
            throw new IOException(NUM_MAP_TASKS + " is not set.");
        }

        // Task의 개수만큼 Input Split을 임의로 생성한다.
        // 실제로 파일을 읽을 것이 없으므로 Fake Input Split을 생성한다.
        ArrayList<InputSplit> splits = new ArrayList<InputSplit>();
        for (int i = 0; i < numSplits; ++i) {
            splits.add(new FakeInputSplit());
        }

        return splits;
    }

    @Override
    public RecordReader<Text, NullWritable> createRecordReader(InputSplit split, TaskAttemptContext context) throws IOException, InterruptedException {
        // 레코드 리더를 생성하고 초기화한다.
        RandomStackoverflowRecordReader rr = new RandomStackoverflowRecordReader();
        rr.initialize(split, context);
        return rr;
    }

    public static void setNumMapTasks(Job job, int i) {
        job.getConfiguration().setInt(NUM_MAP_TASKS, i);
    }

    public static void setNumRecordPerTask(Job job, int i) {
        job.getConfiguration().setInt(NUM_RECORDS_PER_TASK, i);
    }

    public static void setRandomWordList(Job job, Path file) {
        DistributedCache.addCacheFile(file.toUri(), job.getConfiguration());
    }
}