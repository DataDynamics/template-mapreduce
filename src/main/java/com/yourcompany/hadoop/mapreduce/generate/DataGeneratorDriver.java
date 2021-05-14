/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.yourcompany.hadoop.mapreduce.generate;

import com.yourcompany.hadoop.mapreduce.multipleout.MultipleOutputMapper;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.PathFilter;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.output.ExtendedMultipleOutputs;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;
import org.apache.hadoop.util.ToolRunner;

import java.io.IOException;

/**
 * Hadoop MapReduce Sample Driver.
 * <p/>
 * <pre>
 *     #hadoop jar JAR_FILE CLASS -libjars LIB_JAR COMMAND_OPTS
 * </pre>
 *
 * @author Data Dynamics
 * @version 0.1
 */
public class DataGeneratorDriver extends org.apache.hadoop.conf.Configured implements org.apache.hadoop.util.Tool {

    boolean deleteZeroSize = true;

    public static void main(String[] args) throws Exception {
        int res = ToolRunner.run(new DataGeneratorDriver(), args);
        System.exit(res);
    }

    public int run(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] otherArgs = new GenericOptionsParser(conf, args).getRemainingArgs();
        if (otherArgs.length != 3) {
            System.err.println("Usage: DataGeneratorDriver <Map Task 개수> <Task당 레코드수> <ACT_DATE> <저장 경로>");
            System.exit(1);
        }

        int numMapTasks = Integer.parseInt(otherArgs[0]);
        int numRecordsPerTask = Integer.parseInt(otherArgs[1]);
        String actDate = otherArgs[2];
        Path outputDir = new Path(otherArgs[3]);

        Job job = new Job(conf, "Generator (" + actDate + ")");
        job.setJarByClass(DataGeneratorDriver.class);

        job.getConfiguration().set("act-date", actDate);

        // 데이터를 생성하는 작업은 Reducer가 필요하지 않다.
        job.setNumReduceTasks(0);

        job.setMapperClass(MultipleOutputMapper.class);

        job.setInputFormatClass(RandomStackOverflowInputFormat.class);

        RandomStackOverflowInputFormat.setNumMapTasks(job, numMapTasks);
        RandomStackOverflowInputFormat.setNumRecordPerTask(job, numRecordsPerTask);

        TextOutputFormat.setOutputPath(job, outputDir);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(NullWritable.class);

        for (int i = 101; i <= 217; i++) {
            ExtendedMultipleOutputs.addNamedOutput(job, actDate + "%" + i + "%", TextOutputFormat.class, NullWritable.class, Text.class);
        }

        // Run a Hadoop Job
        int result = job.waitForCompletion(true) ? 0 : 1;

        if (deleteZeroSize) {
            Path outputPath = new Path(job.getConfiguration().get(FileOutputFormat.OUTDIR));
            final FileSystem fs = FileSystem.get(job.getConfiguration());
            FileStatus[] zeroSizeFiles = fs.listStatus(outputPath, new PathFilter() {
                @Override
                public boolean accept(Path path) {
                    try {
                        return fs.getFileStatus(path).getLen() == 0;
                    } catch (IOException e) {
                        return false;
                    }
                }
            });

            for (FileStatus f : zeroSizeFiles) {
                fs.delete(f.getPath(), false);
                System.out.println(String.format("크기가 0인 {} 파일을 삭제했습니다.", f.getPath().toString()));
            }
        }

        return result;
    }
}