import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class GenerateFiles {

    public static void main(String[] args) {

        String folderPath = "generated-files";
        int numberOfFiles = 300;
        int linesPerFile = 10000;

        try {
            File folder = new File(folderPath);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            for (int i = 1; i <= numberOfFiles; i++) {

                File file = new File(folderPath + "/file" + i + ".txt");

                BufferedWriter writer = new BufferedWriter(new FileWriter(file));

                for (int j = 1; j <= linesPerFile; j++) {
                    writer.write("This is line " + j + " inside file " + i + ". Some random data for testing multithreading.");
                    writer.newLine();
                }

                writer.close();

                System.out.println("Created: " + file.getName());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}