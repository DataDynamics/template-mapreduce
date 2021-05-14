package com.yourcompany.hadoop.mapreduce.generate;

import org.apache.hadoop.io.Writable;
import org.apache.hadoop.mapreduce.InputSplit;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * 데이터를 자동생성하기 위해서 Input Split을 Fake 처리하는 Input Split.
 */
public class FakeInputSplit extends InputSplit implements Writable {

    int splitNum = 0;

    public FakeInputSplit(int splitNum) {
        this.splitNum = splitNum;
    }

    @Override
    public void readFields(DataInput arg0) throws IOException {
    }

    @Override
    public void write(DataOutput arg0) throws IOException {
    }

    @Override
    public long getLength() throws IOException, InterruptedException {
        return 0;
    }

    @Override
    public String[] getLocations() throws IOException, InterruptedException {
        return new String[0];
    }
}
