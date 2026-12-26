package org.example;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class Q3 {

    // Mapper class processes each line of input files and emits word + filename pairs
    public static class TokenizerMapper extends Mapper<Object, Text, Text, Text> {

        private Text word = new Text();  // Variable to store processed words
        private Text fileTag = new Text();  // Variable to store the filename

        public void map(Object key, Text value, Context context) throws IOException, InterruptedException {
            FileSplit fileSplit = (FileSplit) context.getInputSplit();  // Get the current file being processed
            String fileName = fileSplit.getPath().getName();  // Extract the filename
            fileTag.set(fileName);  // Store the filename in fileTag

            String[] words = value.toString().split("\\s+");  // Split the line into words
            for (String w : words) {
                // Remove punctuation from both ends and convert to lowercase (letters of any language are kept)
                w = w.replaceAll("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$", "").toLowerCase(Locale.ROOT);
                if (!w.isEmpty()) {  // Ensure the word is not empty
                    word.set(w);  // Store the processed word
                    context.write(word, fileTag);  // Emit the word with its corresponding filename
                }
            }
        }
    }

    // Reducer class collects filenames for each word and combines them into a comma-separated list
    public static class WordFileReducer extends Reducer<Text, Text, Text, Text> {
        public void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
            Set<String> fileSet = new TreeSet<>();  // Store unique filenames, always in the same order

            for (Text val : values) {
                fileSet.add(val.toString());  // Add filenames to the set
            }

            // Convert the set of file names to a comma-separated string
            String files = String.join(", ", fileSet);
            context.write(key, new Text(files));  // Write the word and associated filenames
        }
    }

    // Main method to configure and run the Hadoop job
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();  // Create a new Hadoop configuration
        Job job = Job.getInstance(conf, "word file index");  // Create a job instance with a descriptive name

        job.setJarByClass(Q3.class);  // Set the main class containing the job
        job.setMapperClass(TokenizerMapper.class);  // Set the Mapper class
        job.setReducerClass(WordFileReducer.class);  // Set the Reducer class

        job.setOutputKeyClass(Text.class);  // Define output key type
        job.setOutputValueClass(Text.class);  // Define output value type

        FileInputFormat.addInputPath(job, new Path(args[0]));  // Set input path from command line argument
        FileOutputFormat.setOutputPath(job, new Path(args[1]));  // Set output path from command line argument

        System.exit(job.waitForCompletion(true) ? 0 : 1);  // Wait for the job to finish and exit accordingly
    }
}
