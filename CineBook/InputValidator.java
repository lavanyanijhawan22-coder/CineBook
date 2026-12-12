import java.util.ArrayList;

public class InputValidator {

    // Check whether name is empty
    boolean validateName(String name) {

        if (name.isEmpty()) {
            return false;
        }

        return true;
    }

    // Check whether email is empty
    boolean validateEmail(String email) {

        if (email.isEmpty()) {
            return false;
        }

        return true;
    }

    // Check number of tickets
    boolean validateTickets(int tickets) {

        if (tickets <= 0) {
            return false;
        }

        return true;
    }

    // throws: this method passes the problem up to the caller with a custom exception
    void checkSeats(ArrayList<Integer> seats, int totalSeats) throws InvalidInputException {

        for (int seat : seats) {
            if (seat < 1 || seat > totalSeats) {
                throw new InvalidInputException("Seat " + seat + " does not exist (valid: 1 to " + totalSeats + ")");
            }
        }
    }
}
