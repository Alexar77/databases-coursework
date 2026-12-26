# Databases Coursework: Hadoop and Oracle

Small Java assignments from a databases course at Harokopio University of Athens: four Hadoop jobs and one Oracle example.

## 1. Word analysis with Hadoop MapReduce

Four jobs that read a folder of text files. `Q2` and `Q4` look for these file names:

| File | Text |
|---|---|
| `pg100.txt` | Project Gutenberg book 100 |
| `pg46.txt` | Project Gutenberg book 46 |
| `el_quijote.txt` | Don Quijote, in Spanish |

| Job | What it finds |
|---|---|
| `Q1` | How many times each word appears (the classic Hadoop word count example) |
| `Q2` | Words that appear only in `pg46.txt` |
| `Q3` | For each word, the files that have it |
| `Q4` | Words with 4 or more letters that appear in at least two files, with the count for each file |

The books are not included. You need Java 8 or newer, Maven and Hadoop 3.

```bash
cd mapreduce
mvn package
hadoop jar target/hadoop-word-analysis-1.0.jar org.example.Q4 input_folder output_folder
```

The output folder must not exist before you run a job.

## 2. Oracle with JDBC

`oracle-jdbc/OracleJDBC.java` connects to an Oracle database with the `EMPLOYEE` and `DEPARTMENT` tables of the course. It creates an index, prints every employee with their department, and prints the execution plan of the query.

You need Java 11 or newer, the Oracle JDBC driver (`ojdbc11.jar`) and a database with those tables.

```bash
cd oracle-jdbc
export DB_URL=jdbc:oracle:thin:@localhost:1521:orcl DB_USER=... DB_PASSWORD=...
java -cp ojdbc11.jar OracleJDBC.java
```

## Changes since the coursework version

- Words that end in an accented letter lost it: "está" was counted as "est".
- Quotes and other marks at the start of a word are now removed, so `"the` and `the` are the same word. This applies to `Q2`, `Q3` and `Q4`. `Q1` still counts words exactly as they are written.
- `Q3` always lists the files in the same order.
- The Oracle example takes the login from environment variables, always closes the connection, and does not stop if the index already exists.
- A Maven file was added.

The four jobs were tested with Hadoop 3.4.1 in local mode, on small sample texts and not on the full books. The Oracle example compiles, but these changes were not tested with a real Oracle database.

## Author

Alex Aratos
