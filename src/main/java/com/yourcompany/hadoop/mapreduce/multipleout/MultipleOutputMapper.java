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

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.MapWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.output.ExtendedMultipleOutputs;

import java.io.IOException;

/**
 * HDFS의 지정한 경로의 작은 파일들을 큰 단위의 파일들로 묶는 Mapper.
 * 큰 단위로 묶는 경우 단위는 HDFS의 Block Size가 된다.
 *
 * @author Data Dynamics
 * @version 0.1
 */
public class MultipleOutputMapper extends Mapper<LongWritable, MapWritable, NullWritable, Text> {

    private ExtendedMultipleOutputs<NullWritable, Text> mos;

    @Override
    protected void setup(Context context) throws IOException, InterruptedException {
        this.mos = new ExtendedMultipleOutputs<NullWritable, Text>(context);
    }

    @Override
    protected void map(LongWritable key, MapWritable value, Context context) throws IOException, InterruptedException {
        Text data = (Text) value.get("data");
        Text actDate = (Text) value.get("act-date");
        Text eqpIndex = (Text) value.get("eqp-index");
        mos.write(actDate + "%" + eqpIndex + "%", NullWritable.get(), data);
    }

}









