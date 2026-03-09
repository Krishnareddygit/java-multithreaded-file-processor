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
    public FileResult call() {

        int lineCount = 0;
        int wordCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                lineCount++;

                if (!line.trim().isEmpty()) {
                    wordCount += line.trim().split("\\s+").length;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new FileResult(file.getName(), lineCount, wordCount);
    }
}

public class multiThreads {

    private static final int BATCH_SIZE = 100;

    public static void main(String[] args) throws Exception {

        File folder = new File("generated-files");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.out.println("No files found.");
            return;
        }

        Arrays.sort(files, Comparator.comparingLong(File::lastModified));

        ExecutorService executor = Executors.newFixedThreadPool(4);

        int totalLines = 0;
        int totalWords = 0;

        long start = System.currentTimeMillis();

        System.out.println("Processing files using 4 threads...\n");

        int batchNumber = 1;

        for (int i = 0; i < files.length; i += BATCH_SIZE) {

            int end = Math.min(i + BATCH_SIZE, files.length);

            System.out.println("Processing Batch " + batchNumber++);

            List<Future<FileResult>> futures = new ArrayList<>();

            for (int j = i; j < end; j++) {

                FileProcessor task = new FileProcessor(files[j]);
                futures.add(executor.submit(task));
            }

            for (Future<FileResult> future : futures) {

                FileResult result = future.get();

                System.out.println("File: " + result.fileName);
                System.out.println("Lines: " + result.lines);
                System.out.println("Words: " + result.words);
                System.out.println();

                totalLines += result.lines;
                totalWords += result.words;
            }

            System.out.println("-----------------------------");
        }

        executor.shutdown();

        long endTime = System.currentTimeMillis();

        System.out.println("Summary");
        System.out.println("----------------------------------");

        System.out.println("Total Files Processed: " + files.length);
        System.out.println("Total Lines: " + totalLines);
        System.out.println("Total Words: " + totalWords);

        System.out.println("Execution Time : " + (endTime - start) + " ms");
    }
}