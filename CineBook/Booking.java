import java.util.ArrayList;

public class Booking implements Identifiable {

    int bookingId;
    Customer customer;
    Show show;
    ArrayList<Integer> seatNumbers;
    int numberOfTickets;
    double totalAmount;   // amount actually paid (after discount)

    // Constructor
    Booking(int bookingId, Customer customer, Show show,
            ArrayList<Integer> seatNumbers, double totalAmount) {

        this.bookingId = bookingId;
        this.customer = customer;
        this.show = show;
        this.seatNumbers = seatNumbers;
        this.numberOfTickets = seatNumbers.size();
        this.totalAmount = totalAmount;
    }

    // Required by the Identifiable interface
    @Override
    public int getId() {
        return bookingId;
    }

    // Seats as text, for example "3-4-5"
    String seatsAsText() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < seatNumbers.size(); i++) {
            if (i > 0) {
                text.append("-");
            }
            text.append(seatNumbers.get(i));
        }
        return text.toString();
    }

    // Display booking details
    void displayBooking() {

        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer: " + customer.name);
        System.out.println("Movie: " + show.movie.movieName);
        System.out.println("Seats: " + seatsAsText());
        System.out.println("Number of Tickets: " + numberOfTickets);
        System.out.println("Total Amount: Rs. " + totalAmount);
    }
}
