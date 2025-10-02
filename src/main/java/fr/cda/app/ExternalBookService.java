package fr.cda.app;

public interface ExternalBookService {
    boolean isBookAvailable(String title);
    Book fetchBookDetails(String title);
}
