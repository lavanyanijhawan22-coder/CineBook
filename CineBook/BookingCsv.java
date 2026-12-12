import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

// File handling: export bookings to a CSV file and read a CSV file back.
public class BookingCsv {

    // EXPORT: write all bookings to a CSV file
    public static void export(ArrayList<Booking> bookings, String fileName) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {

            writer.write("BookingID,Customer,Movie,Tickets,Amount,Seats");
            writer.newLine();

            for (Booking b : bookings) {
                writer.write(b.bookingId + "," + b.customer.name + "," + b.show.movie.movieName
                        + "," + b.numberOfTickets + "," + b.totalAmount + "," + b.seatsAsText());
                writer.newLine();
            }
        }
    }

    // IMPORT: read a CSV file back. Each line is split into its parts.
    public static ArrayList<String[]> importFile(String fileName) throws IOException {

        ArrayList<String[]> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {

            reader.readLine();   // skip the header line

            String line;
            while ((line = reader.readLine()) != null) {
                rows.add(line.split(","));
            }
        }
        return rows;
    }
}
