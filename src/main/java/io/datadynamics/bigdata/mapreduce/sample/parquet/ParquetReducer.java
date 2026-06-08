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
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.parquet.example.data.Group;
import org.apache.parquet.example.data.simple.SimpleGroupFactory;
import org.apache.parquet.hadoop.example.GroupWriteSupport;
import org.apache.parquet.schema.MessageType;
import org.apache.parquet.schema.MessageTypeParser;

import java.io.IOException;

/**
 * Group By 키별로 건수를 합산하여 {@code (key, count)} 스키마의 Parquet {@link Group}으로 출력하는 Reducer.
 * 출력 스키마는 Driver가 {@code parquet.example.schema} 설정으로 전달한 값을 사용한다.
 *
 * @author Data Dynamics
 * @since 0.1
 */
public class ParquetReducer extends Reducer<Text, LongWritable, Void, Group> {

    /**
     * 출력 Parquet 스키마를 기반으로 {@link Group}을 생성하는 팩토리.
     */
    private SimpleGroupFactory groupFactory;

    @Override
    protected void setup(Context context) throws IOException, InterruptedException {
        // Driver에서 ExampleOutputFormat.setSchema()로 설정한 출력 스키마를 읽어온다.
        String schemaString = context.getConfiguration().get(GroupWriteSupport.PARQUET_EXAMPLE_SCHEMA);
        MessageType schema = MessageTypeParser.parseMessageType(schemaString);
        groupFactory = new SimpleGroupFactory(schema);
    }

    @Override
    protected void reduce(Text key, Iterable<LongWritable> values, Context context) throws IOException, InterruptedException {
        long sum = 0;
        for (LongWritable value : values) {
            sum += value.get();
        }

        Group group = groupFactory.newGroup();
        group.append("key", key.toString());
        group.append("count", sum);

        // ExampleOutputFormat은 키를 사용하지 않으므로 null로 출력한다.
        context.write(null, group);
    }
}
