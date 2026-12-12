import java.util.ArrayList;

public class MovieManager {

    // Display all movies
    void displayAllMovies(ArrayList<Movie> movies) {

        for (Movie m : movies) {

            m.displayMovie();
        }
    }

    // Sort a COPY of the list.
    // "rating": lambda as Comparator (highest first)
    // "title":  anonymous inner class as Comparator (A to Z)
    // anything else: Comparable (natural order = by name), using Collections.sort
    ArrayList<Movie> sortMovies(ArrayList<Movie> movies, String sortBy) {

        ArrayList<Movie> copy = new ArrayList<>(movies);

        if (sortBy.equalsIgnoreCase("rating")) {
            copy.sort((a, b) -> Double.compare(b.rating, a.rating));

        } else if (sortBy.equalsIgnoreCase("title")) {
            copy.sort(new java.util.Comparator<Movie>() {
                @Override
                public int compare(Movie a, Movie b) {
                    return a.movieName.compareTo(b.movieName);
                }
            });

        } else {
            java.util.Collections.sort(copy);
        }
        return copy;
    }
}
