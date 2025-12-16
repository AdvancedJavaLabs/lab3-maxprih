package org.itmo.lab3;

import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class SalesMapper extends Mapper<LongWritable, Text, Text, SalesData> {

    private Text categoryKey = new Text();
    private SalesData salesValue = new SalesData();

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String line = value.toString();

        if (key.get() == 0 && line.contains("transaction_id")) {
            return;
        }

        String[] fields = line.split(",");
        if (fields.length < 5) return;

        String category = fields[2];
        double price = Double.parseDouble(fields[3]);
        int quantity = Integer.parseInt(fields[4]);
        double revenue = price * quantity;

        categoryKey.set(category);
        salesValue.setRevenue(revenue);
        salesValue.setQuantity(quantity);

        context.write(categoryKey, salesValue);
    }
}

