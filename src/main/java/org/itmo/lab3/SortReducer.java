package org.itmo.lab3;

import java.io.IOException;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class SortReducer extends Reducer<DoubleWritable, SortData, Text, Text> {

    private Text categoryKey = new Text();
    private Text result = new Text();

    @Override
    protected void reduce(DoubleWritable key, Iterable<SortData> values, Context context) throws IOException, InterruptedException {
        for (SortData val : values) {
            categoryKey.set(val.getCategory());
            result.set(String.format("%.2f\t%d", key.get(), val.getQuantity()));
            context.write(categoryKey, result);
        }
    }
}

