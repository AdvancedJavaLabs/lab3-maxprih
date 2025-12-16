package org.itmo.lab3;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class SalesDriver {

    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            System.err.println("Usage: SalesDriver <input> <output> <reducers> <blockSizeKb>");
            System.exit(1);
        }

        String input = args[0];
        String output = args[1];
        int reducers = Integer.parseInt(args[2]);
        int blockSize = Integer.parseInt(args[3]) * 1024;

        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", "hdfs://localhost:9000");
        conf.set("mapreduce.input.fileinputformat.split.maxsize", String.valueOf(blockSize));

        String tempOutput = output + "_temp";

        System.out.println("Starting sales analysis...");
        long startTime = System.currentTimeMillis();

        boolean success = runAggregationJob(conf, input, tempOutput, reducers);
        if (success) {
            success = runSortJob(conf, tempOutput, output);
        }

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("Completed in " + elapsed + " ms");

        System.exit(success ? 0 : 1);
    }

    private static boolean runAggregationJob(Configuration conf, String input, String output, int reducers) throws Exception {
        Job job = Job.getInstance(conf, "Sales Aggregation");
        job.setJarByClass(SalesDriver.class);
        job.setNumReduceTasks(reducers);

        job.setMapperClass(SalesMapper.class);
        job.setCombinerClass(SalesCombiner.class);
        job.setReducerClass(SalesReducer.class);

        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(SalesData.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.addInputPath(job, new Path(input));
        FileOutputFormat.setOutputPath(job, new Path(output));

        return job.waitForCompletion(true);
    }

    private static boolean runSortJob(Configuration conf, String input, String output) throws Exception {
        Job job = Job.getInstance(conf, "Sales Sort");
        job.setJarByClass(SalesDriver.class);
        job.setNumReduceTasks(1);

        job.setMapperClass(SortMapper.class);
        job.setReducerClass(SortReducer.class);
        job.setSortComparatorClass(DescendingComparator.class);

        job.setMapOutputKeyClass(DoubleWritable.class);
        job.setMapOutputValueClass(SortData.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.addInputPath(job, new Path(input));
        FileOutputFormat.setOutputPath(job, new Path(output));

        return job.waitForCompletion(true);
    }
}

