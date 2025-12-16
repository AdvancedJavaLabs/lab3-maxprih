package org.itmo.lab3;

import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class SalesCombiner extends Reducer<Text, SalesData, Text, SalesData> {

    private SalesData result = new SalesData();

    @Override
    protected void reduce(Text key, Iterable<SalesData> values, Context context) throws IOException, InterruptedException {
        double totalRevenue = 0;
        int totalQuantity = 0;

        for (SalesData val : values) {
            totalRevenue += val.getRevenue();
            totalQuantity += val.getQuantity();
        }

        result.setRevenue(totalRevenue);
        result.setQuantity(totalQuantity);
        context.write(key, result);
    }
}

