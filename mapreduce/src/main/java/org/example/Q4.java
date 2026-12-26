package org.example;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import java.io.IOException;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import java.util.HashMap;
import java.util.HashSet;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import org.apache.hadoop.mapreduce.Job;

public class Q4 {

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

    // Reducer class collects filenames for each word and applies filtering criteria
    public static class WordFileCountReducer extends Reducer<Text, Text, Text, Text> {

        public void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
            Map<String, Integer> fileCountMap = new HashMap<>();  // Store word occurrences per file
            Set<String> uniqueFiles = new HashSet<>();  // Store unique filenames

            for (Text val : values) {
                String fileName = val.toString();  // Convert filename to string
                uniqueFiles.add(fileName);  // Add to unique file set
                fileCountMap.put(fileName, fileCountMap.getOrDefault(fileName, 0) + 1);  // Count occurrences
            }

            // Check if the word appears in at least 2 different files and is at least 4 characters long
            if (uniqueFiles.size() >= 2 && key.toString().length() >= 4) {
                String result = fileCountMap.getOrDefault("pg100.txt", 0) + ", " +
                                fileCountMap.getOrDefault("pg46.txt", 0) + ", " +
                                fileCountMap.getOrDefault("el_quijote.txt", 0);
                context.write(key, new Text(result));
            }
        }
    }

    // Main method to configure and run the Hadoop job
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();  // Create a new Hadoop configuration
        Job job = Job.getInstance(conf, "word file index");  // Create a job instance with a descriptive name

        job.setJarByClass(Q4.class);  // Set the main class containing the job
        job.setMapperClass(TokenizerMapper.class);  // Set the Mapper class
        job.setReducerClass(WordFileCountReducer.class);  // Set the Reducer class

        job.setOutputKeyClass(Text.class);  // Define output key type
        job.setOutputValueClass(Text.class);  // Define output value type

        FileInputFormat.addInputPath(job, new Path(args[0]));  // Set input path from command line argument
        FileOutputFormat.setOutputPath(job, new Path(args[1]));  // Set output path from command line argument

        System.exit(job.waitForCompletion(true) ? 0 : 1);  // Wait for the job to finish and exit accordingly
    }
}
