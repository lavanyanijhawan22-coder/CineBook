import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.io.BufferedWriter;
import java.io.FileWriter;

// Byte streams, character streams, StreamTokenizer, validation with multi-catch.
public class FileLessons {

    // Byte stream: write bytes with FileOutputStream, read them back with FileInputStream
    static String byteRoundTrip(String fileName) throws IOException {

        byte[] data = "CineBook".getBytes();

        try (FileOutputStream out = new FileOutputStream(fileName)) {
            out.write(data);
        }

        try (FileInputStream in = new FileInputStream(fileName)) {
            return new String(in.readAllBytes());
        }
    }

    // StreamTokenizer: reads numbers from a text file and adds them
    static double sumNumbers(String fileName) throws IOException {

        double sum = 0;

        try (FileReader reader = new FileReader(fileName)) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);
            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) {
                if (tokenizer.ttype == StreamTokenizer.TT_NUMBER) {
                    sum += tokenizer.nval;
                }
            }
        }
        return sum;
    }

    // Validate and parse: bad lines are skipped. Uses multi-catch and finally.
    static int countValidAmounts(String fileName) {

        int valid = 0;
        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Double.parseDouble(line.trim());
                    valid++;
                } catch (NumberFormatException e) {
                    System.out.println("Bad value skipped: " + line);
                }
            }
        } catch (IOException | IllegalStateException e) {   // multi-catch: two types in one catch
            System.out.println("Could not read file: " + e.getMessage());
        } finally {
            System.out.println("Validation finished.");
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                System.out.println("Could not close file.");
            }
        }
        return valid;
    }

    // Creates sample files, runs all three checks, and deletes the files
    static void demo() throws IOException {

        System.out.println("Byte stream read back: " + byteRoundTrip("bytes_demo.bin"));

        try (BufferedWriter w = new BufferedWriter(new FileWriter("numbers_demo.txt"))) {
            w.write("10 20 30.5");
        }
        System.out.println("Sum from StreamTokenizer: " + sumNumbers("numbers_demo.txt"));

        try (BufferedWriter w = new BufferedWriter(new FileWriter("amounts_demo.txt"))) {
            w.write("250\nabc\n180\n");
        }
        System.out.println("Valid amounts: " + countValidAmounts("amounts_demo.txt"));

        new java.io.File("bytes_demo.bin").delete();
        new java.io.File("numbers_demo.txt").delete();
        new java.io.File("amounts_demo.txt").delete();
    }
}
