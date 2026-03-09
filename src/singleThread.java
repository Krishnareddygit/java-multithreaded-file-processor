import java.io.*;
import java.util.*;

public class singleThread {

    private static final int BATCH_SIZE = 100;

    public static void main(String[] args) {

        File folder = new File("generated-files");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.out.println("No files found.");
            return;
        }

        Arrays.sort(files, Comparator.comparingLong(File::lastModified));

        int totalLines = 0;
        int totalWords = 0;

        long start = System.currentTimeMillis();

        System.out.println("Processing files using SINGLE thread...\n");

        int batchNumber = 1;

        for (int i = 0; i < files.length; i += BATCH_SIZE) {

            int end = Math.min(i + BATCH_SIZE, files.length);

            System.out.println("Processing Batch " + batchNumber++);

            for (int j = i; j < end; j++) {

                File file = files[j];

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

                System.out.println("File: " + file.getName());
                System.out.println("Lines: " + lineCount);
                System.out.println("Words: " + wordCount);
                System.out.println();

                totalLines += lineCount;
                totalWords += wordCount;
            }

            System.out.println("---------------------------");
        }

        long end = System.currentTimeMillis();


        System.out.println("Summary");
        System.out.println("----------------------------------");

        System.out.println("Total Files Processed: " + files.length);
        System.out.println("Total Lines: " + totalLines);
        System.out.println("Total Words: " + totalWords);

        System.out.println("Execution Time (Single Thread): " + (end - start) + " ms");
    }
}