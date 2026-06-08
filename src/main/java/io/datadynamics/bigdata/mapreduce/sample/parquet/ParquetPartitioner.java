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

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Partitioner;

/**
 * Group By 키의 해시값을 기준으로 Reduce Task에 균등하게 분배하는 Partitioner.
 * 동일한 키는 항상 동일한 Reducer로 전달되어 키별 집계가 한 곳에서 이루어지도록 보장한다.
 *
 * @author Data Dynamics
 * @since 0.1
 */
public class ParquetPartitioner extends Partitioner<Text, LongWritable> {

    @Override
    public int getPartition(Text key, LongWritable value, int numPartitions) {
        // 음수 해시값을 방지하기 위해 부호 비트를 제거한 후 파티션 수로 나눈 나머지를 사용한다.
        return (key.hashCode() & Integer.MAX_VALUE) % numPartitions;
    }
}
