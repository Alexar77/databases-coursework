package org.example;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;


public class Q2 {

    // Mapper class processes each line of input files and emits word + filename pairs
    public static class TokenizerMapper extends Mapper<Object, Text, Text, Text> {

        private Text word = new Text();  // Store the processed word
        private Text fileTag = new Text();  // Store the filename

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

    // Reducer class collects all filenames for each word and checks specific conditions
    public static class FileComparisonReducer extends Reducer<Text, Text, Text, NullWritable> {

        public void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
            Set<String> fileSet = new HashSet<>();  // Use a set to store unique filenames

            for (Text val : values) {
                fileSet.add(val.toString());  // Add the filename to the set
            }

            // If the word only appears in the specific file "pg46.txt", write it to the output
            if (fileSet.size() == 1 && fileSet.contains("pg46.txt")) {
                context.write(key, NullWritable.get());
            }
        }
    }

    // Main method to set up and configure the Hadoop job
    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();  // Create a new Hadoop configuration
        Job job = Job.getInstance(conf, "file comparison");  // Create a job instance with a descriptive name

        job.setJarByClass(Q2.class);  // Set the main class containing the job
        job.setMapperClass(TokenizerMapper.class);  // Set the Mapper class
        job.setReducerClass(FileComparisonReducer.class);  // Set the Reducer class

        job.setOutputKeyClass(Text.class);  // Define output key type
        job.setMapOutputValueClass(Text.class);  // Define the value type between map and reduce
        job.setOutputValueClass(NullWritable.class);  // Define output value type

        FileInputFormat.addInputPath(job, new Path(args[0]));  // Set input path from command line argument
        FileOutputFormat.setOutputPath(job, new Path(args[1]));  // Set output path from command line argument

        System.exit(job.waitForCompletion(true) ? 0 : 1);  // Wait for the job to finish and exit accordingly
    }
}
