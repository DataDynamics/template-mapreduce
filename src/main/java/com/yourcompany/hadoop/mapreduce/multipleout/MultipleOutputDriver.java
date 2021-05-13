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
package com.yourcompany.hadoop.mapreduce.multipleout;

import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.PathFilter;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.ExtendedMultipleOutputs;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.ToolRunner;
import org.apache.parquet.hadoop.ParquetOutputFormat;
import org.apache.parquet.hadoop.metadata.CompressionCodecName;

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
public class MultipleOutputDriver extends org.apache.hadoop.conf.Configured implements org.apache.hadoop.util.Tool {

    boolean deleteZeroSize = true;

    public static void main(String[] args) throws Exception {
        int res = ToolRunner.run(new MultipleOutputDriver(), args);
        System.exit(res);
    }

    public int run(String[] args) throws Exception {
        Job job = Job.getInstance();

        parseArguments(args, job);

        job.setJarByClass(MultipleOutputDriver.class);

        // Mapper Class
        job.setMapperClass(MultipleOutputMapper.class);

        job.setMapOutputKeyClass(NullWritable.class);
        job.setMapOutputValueClass(Text.class);

        // Reducer Task
        job.setNumReduceTasks(0);

        ParquetOutputFormat.setCompression(job, CompressionCodecName.SNAPPY);

        ExtendedMultipleOutputs.addNamedOutput(job, "a_b", TextOutputFormat.class, NullWritable.class, Text.class);
        ExtendedMultipleOutputs.addNamedOutput(job, "c_d", TextOutputFormat.class, NullWritable.class, Text.class);
        ExtendedMultipleOutputs.addNamedOutput(job, "e_f", TextOutputFormat.class, NullWritable.class, Text.class);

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

    private void parseArguments(String[] args, Job job) throws IOException {
        for (int i = 0; i < args.length; ++i) {
            if ("-input".equals(args[i])) {
                FileInputFormat.addInputPaths(job, args[++i]);
            } else if ("-output".equals(args[i])) {
                FileOutputFormat.setOutputPath(job, new Path(args[++i]));
            } else if ("-delete-zero-size".equals(args[i])) {
                try {
                    deleteZeroSize = Boolean.parseBoolean(args[++i]);
                } catch (Exception e) {
                    deleteZeroSize = true;
                }
            }
        }
    }
}