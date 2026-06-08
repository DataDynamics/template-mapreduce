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
package io.datadynamics.bigdata.mapreduce.sample.parquet;

import io.datadynamics.bigdata.mapreduce.core.AbstractJob;
import org.apache.commons.cli.*;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.ToolRunner;
import org.apache.parquet.example.data.Group;
import org.apache.parquet.hadoop.ParquetOutputFormat;
import org.apache.parquet.hadoop.example.ExampleInputFormat;
import org.apache.parquet.hadoop.example.ExampleOutputFormat;
import org.apache.parquet.hadoop.metadata.CompressionCodecName;
import org.apache.parquet.schema.MessageType;
import org.apache.parquet.schema.MessageTypeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Parquet 파일을 입력으로 읽어서 지정한 컬럼으로 Group By 한 후 건수를 집계하여
 * 다시 Parquet 파일로 출력하는 MapReduce 예제 Driver.
 * <p>
 * 입력은 {@link ExampleInputFormat}을 통해 Parquet 파일을 {@link Group}으로 읽어들이며,
 * 출력은 {@link ExampleOutputFormat}을 통해 {@code (key, count)} 스키마의 Parquet 파일로 기록한다.
 * Parquet의 {@link Group} 타입은 Hadoop의 {@code Writable}이 아니므로
 * {@link AbstractJob#prepareJob} 대신 이 Driver에서 직접 Job을 구성한다.
 * <p>
 * 이 MapReduce 예제는 다음의 파라미터를 가진다.
 * <ul>
 * <li><tt>input (i)</tt> - 입력 Parquet 경로 (필수)</li>
 * <li><tt>output (o)</tt> - 출력 Parquet 경로 (필수)</li>
 * <li><tt>groupByField (gf)</tt> - Group By의 기준이 될 Parquet 컬럼명 (필수)</li>
 * <li><tt>reduceTask (rt)</tt> - Reduce Task의 개수 (선택) (기본값 1)</li>
 * </ul>
 *
 * @author Data Dynamics
 * @since 0.1
 */
public class ParquetDriver extends AbstractJob {

    /**
     * SLF4J API
     */
    private static final Logger logger = LoggerFactory.getLogger(ParquetDriver.class);

    /**
     * 필수 옵션
     */
    private final String[][] requiredOptions =
            {
                    {"i", "입력 경로를 지정해 주십시오. 입력 경로가 존재하지 않으면 MapReduce가 동작할 수 없습니다."},
                    {"o", "출력 경로를 지정해 주십시오."},
                    {"f", "Group By의 기준이 될 Parquet 컬럼명을 지정해주십시오. Parquet 파일의 컬럼을 처리할 수 없습니다."},
            };

    /**
     * 출력 Parquet 파일의 스키마. Group By 키와 집계 건수로 구성한다.
     */
    public static final String OUTPUT_SCHEMA =
            "message result {\n" +
                    "  required binary key (UTF8);\n" +
                    "  required int64 count;\n" +
                    "}";

    public static void main(String[] args) throws Exception {
        int res = ToolRunner.run(new ParquetDriver(), args);
        System.exit(res);
    }

    /**
     * 사용가능한 옵션 목록을 구성한다.
     *
     * @return 옵션 목록
     */
    private static Options getOptions() {
        Options options = new Options();
        options.addOption("i", "input", true, "입력 경로 (필수)");
        options.addOption("o", "output", true, "출력 경로 (필수)");
        options.addOption("f", "groupByField", true, "Group By의 기준이 될 Parquet 컬럼명");
        options.addOption("r", "reducer", true, "Reduce Task의 개수(기본값 1)");
        options.addOption("s", "splitSize", true, "입력 Parquet 파일을 나눠서 읽을 Split의 크기(MB, 선택)");
        return options;
    }

    @Override
    public int run(String[] args) throws Exception {
        Job job = Job.getInstance(getConf(), getClass().getSimpleName());

        int result = parseArguments(args, job);
        if (result != 0) {
            return result;
        }

        job.setJarByClass(ParquetDriver.class);

        // 입력 포맷: Parquet 파일을 Group으로 읽어들인다.
        job.setInputFormatClass(ExampleInputFormat.class);

        // Mapper: Group에서 Group By 컬럼값을 추출하여 (컬럼값, 1)을 출력한다.
        job.setMapperClass(ParquetMapper.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(LongWritable.class);

        // Combiner: Map 단계에서 부분 집계하여 셔플 데이터를 줄인다.
        job.setCombinerClass(ParquetCombiner.class);

        // Partitioner: Group By 키를 기준으로 Reducer에 분배한다.
        job.setPartitionerClass(ParquetPartitioner.class);

        // Reducer: 키별 건수를 합산하여 Parquet Group으로 출력한다.
        job.setReducerClass(ParquetReducer.class);
        job.setOutputKeyClass(Void.class);
        job.setOutputValueClass(Group.class);

        // 출력 포맷: (key, count) 스키마의 Parquet 파일로 기록한다.
        job.setOutputFormatClass(ExampleOutputFormat.class);
        MessageType schema = MessageTypeParser.parseMessageType(OUTPUT_SCHEMA);
        ExampleOutputFormat.setSchema(job, schema);
        ParquetOutputFormat.setCompression(job, CompressionCodecName.SNAPPY);

        // Run a Hadoop Job
        return job.waitForCompletion(true) ? 0 : 1;
    }

    private int parseArguments(String[] args, Job job) throws Exception {
        Options options = getOptions();
        HelpFormatter formatter = new HelpFormatter();
        if (args.length == 0) {
            formatter.printHelp("yarn jar <JAR> " + getClass().getName(), options, true);
            return -1;
        }

        // 커맨드 라인을 파싱한다.
        CommandLineParser parser = new BasicParser();
        CommandLine cmd = parser.parse(options, args);

        // 파라미터를 검증한다.
        for (String[] requiredOption : requiredOptions) {
            if (!cmd.hasOption(requiredOption[0])) {
                formatter.printHelp("yarn <JAR> " + getClass().getName(), options, true);
                return -1;
            }
        }

        ////////////////////////////////////////
        // 파라미터를 Hadoop Configuration에 추가한다
        ////////////////////////////////////////

        FileInputFormat.addInputPaths(job, cmd.getOptionValue("i"));
        FileOutputFormat.setOutputPath(job, new Path(cmd.getOptionValue("o")));
        job.getConfiguration().set("groupByField", cmd.getOptionValue("f"));

        if (cmd.hasOption("r")) {
            job.setNumReduceTasks(Integer.parseInt(cmd.getOptionValue("r")));
        } else {
            job.setNumReduceTasks(1);
        }

        // 사용자가 지정한 크기(MB) 단위로 입력 Parquet을 나눠서(Split) 읽도록 한다.
        // ParquetInputFormat은 FileInputFormat을 상속하므로 min/max Split 크기를 동일하게 설정하면
        // HDFS 블록 크기와 무관하게 지정한 크기에 맞춰 Split이 생성된다.
        if (cmd.hasOption("s")) {
            long splitSize = Long.parseLong(cmd.getOptionValue("s"));
            FileInputFormat.setMinInputSplitSize(job, splitSize);
            FileInputFormat.setMaxInputSplitSize(job, splitSize);
        }

        return 0;
    }
}
