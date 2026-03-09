import java.io.*;
import java.util.*;
import java.util.concurrent.*;

class FileResult {
    String fileName;
    int lines;
    int words;

    FileResult(String fileName, int lines, int words) {
        this.fileName = fileName;
        this.lines = lines;
        this.words = words;
    }
}

class FileProcessor implements Callable<FileResult> {

    private File file;

    FileProcessor(File file) {
        this.file = file;
    }

    @Override
    public FileResult call() throws Exception {

        int lineCount = 0;
        int wordCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {
                lineCount++;

                String[] words = line.trim().split("\\s+");
                if (!line.trim().isEmpty()) {
                    wordCount += words.length;
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + file.getName());
        }

        return new FileResult(file.getName(), lineCount, wordCount);
    }
}

public class multiThreads {

    public static void main(String[] args) throws Exception {

        String directoryPath = "files";

        File directory = new File(directoryPath);
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.out.println("No files found.");
            return;
        }

        int maxFiles = Math.min(files.length, 100);

        ExecutorService executor = Executors.newFixedThreadPool(4);

        List<Future<FileResult>> results = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        System.out.println("Processing files using 4 threads...\n");

        for (int i = 0; i < maxFiles; i++) {
            FileProcessor task = new FileProcessor(files[i]);
            Future<FileResult> future = executor.submit(task);
            results.add(future);
        }

        int totalLines = 0;
        int totalWords = 0;

        for (Future<FileResult> future : results) {
            FileResult result = future.get();

            System.out.println("File: " + result.fileName);
            System.out.println("Lines: " + result.lines);
            System.out.println("Words: " + result.words);
            System.out.println();

            totalLines += result.lines;
            totalWords += result.words;
        }

        executor.shutdown();

        long endTime = System.currentTimeMillis();

        System.out.println("----------------------------------");
        System.out.println("Summary");
        System.out.println("----------------------------------");
        System.out.println("Total Files Processed: " + maxFiles);
        System.out.println("Total Lines: " + totalLines);
        System.out.println("Total Words: " + totalWords);

        System.out.println("Total Execution Time: " + (endTime - startTime) + " ms");
    }
}