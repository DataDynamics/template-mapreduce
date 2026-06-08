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

import org.apache.commons.lang3.StringUtils;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.parquet.example.data.Group;
import org.apache.parquet.schema.GroupType;

import java.io.IOException;

/**
 * Parquet 파일에서 읽어들인 {@link Group}에서 Group By 대상 컬럼값을 추출하여
 * {@code (컬럼값, 1)}을 출력하는 Mapper.
 *
 * @author Data Dynamics
 * @since 0.1
 */
public class ParquetMapper extends Mapper<Void, Group, Text, LongWritable> {

    /**
     * 집계를 위해 출력하는 카운트 값. 항상 1을 출력한다.
     */
    private static final LongWritable ONE = new LongWritable(1);

    /**
     * 출력 키 객체. 재사용하여 객체 생성을 줄인다.
     */
    private final Text outputKey = new Text();

    /**
     * Group By의 기준이 될 Parquet 컬럼명.
     */
    private String groupByField;

    @Override
    protected void setup(Context context) throws IOException, InterruptedException {
        groupByField = context.getConfiguration().get("groupByField");
        if (StringUtils.isBlank(groupByField)) {
            throw new IllegalArgumentException("You must specify 'groupByField' for Group By");
        }
    }

    @Override
    protected void map(Void key, Group value, Context context) throws IOException, InterruptedException {
        GroupType type = value.getType();
        int fieldIndex = type.getFieldIndex(groupByField);

        // 해당 컬럼에 값이 없는 경우(Optional 컬럼의 NULL 등)는 집계 대상에서 제외한다.
        if (value.getFieldRepetitionCount(fieldIndex) == 0) {
            return;
        }

        // 컬럼 타입에 무관하게 문자열로 변환하여 키로 사용한다.
        String fieldValue = value.getValueToString(fieldIndex, 0);
        outputKey.set(fieldValue);
        context.write(outputKey, ONE);
    }
}
