import java.io.*;

public class singleThread {
    static void main(String[] args) throws IOException {

        long startTime = System.nanoTime();
        File folder = new File("files");
        File[] files = folder.listFiles();

        for(File file: files){
            int lineCount = 0;
            int wordCount = 0;

            try(BufferedReader br = new BufferedReader(new FileReader(file))){

                String line;

                while ((line = br.readLine()) != null) {
                    lineCount++;

                    String[] words = line.trim().split("\\s+");
                    if(!line.trim().isEmpty()){
                        wordCount += words.length;
                    }
                }

                System.out.println("File Name: " + file.getName());
                System.out.println("Lines: " + lineCount);
                System.out.println("Words: " + wordCount);
                System.out.println();

            }
            catch (IOException e) {
                e.printStackTrace();

            }

            long endTime = System.nanoTime();
            long execTime = (endTime - startTime) / 1_000_000;
            System.out.println("Total execution Time : " + execTime + " ms");
        }
    }
}