package org.itmo.lab3;

import java.io.IOException;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class SortMapper extends Mapper<LongWritable, Text, DoubleWritable, SortData> {

    private DoubleWritable revenueKey = new DoubleWritable();
    private SortData sortValue = new SortData();

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String[] fields = value.toString().split("\t");
        if (fields.length < 3) return;

        String category = fields[0];
        double revenue = Double.parseDouble(fields[1]);
        int quantity = Integer.parseInt(fields[2]);

        revenueKey.set(revenue);
        sortValue = new SortData(category, quantity);

        context.write(revenueKey, sortValue);
    }
}

