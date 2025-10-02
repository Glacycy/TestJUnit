package fr.cda.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibraryTest {

    private Library library;

    @Mock
    private ExternalBookService externalService;

    @BeforeEach
    void setUp() {
        library = new Library();
    }

    // Etape 2: Tests unitaires avec JUnit

    @Test
    void testAddBookThenVerifyPresence() {
        Book book = new Book("1984", "George Orwell");
        library.addBook(book);

        assertNotNull(library.getLivres());
        assertEquals(1, library.getLivres().size());
        assertTrue(library.getLivres().contains(book));
    }

    @Test
    void testBorrowAvailableBookShouldSucceed() {
        Book book = new Book("Le Petit Prince", "Antoine de Saint-Exupéry");
        library.addBook(book);

        boolean result = library.borrowBook("Le Petit Prince");

        assertTrue(result);
        assertFalse(book.isDisponible());
    }

    @Test
    void testBorrowNonExistentBookShouldFail() {
        boolean result = library.borrowBook("Livre Inexistant");

        assertFalse(result);
    }

    @Test
    void testBorrowAlreadyBorrowedBookShouldFail() {
        Book book = new Book("Harry Potter", "J.K. Rowling");
        library.addBook(book);
        library.borrowBook("Harry Potter");

        boolean result = library.borrowBook("Harry Potter");

        assertFalse(result);
    }

    @Test
    void testReturnBorrowedBookShouldBecomeAvailable() {
        Book book = new Book("Les Misérables", "Victor Hugo");
        library.addBook(book);
        library.borrowBook("Les Misérables");

        boolean result = library.returnBook("Les Misérables");

        assertTrue(result);
        assertTrue(book.isDisponible());
    }

    // Etape 3: Tests paramétrés

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0",      // Aucun livre ajouté
        "3, 0, 3",      // 3 livres ajoutés, aucun emprunté
        "5, 2, 3",      // 5 livres ajoutés, 2 empruntés
        "10, 10, 0",    // 10 livres ajoutés, tous empruntés
        "1, 1, 0"       // 1 livre ajouté, 1 emprunté
    })
    void testCountAvailableBooks(int totalBooks, int borrowedBooks, int expectedAvailable) {
        Library testLibrary = new Library();

        for (int i = 0; i < totalBooks; i++) {
            testLibrary.addBook(new Book("Livre " + i, "Auteur " + i));
        }

        for (int i = 0; i < borrowedBooks; i++) {
            testLibrary.borrowBook("Livre " + i);
        }

        assertEquals(expectedAvailable, testLibrary.countAvailableBooks());
    }

    // Etape 4: Mocking avec Mockito

    @Test
    void testCheckExternalAvailabilityReturnsTrue() {
        Library libraryWithService = new Library(externalService);
        when(externalService.isBookAvailable("Dune")).thenReturn(true);

        boolean result = libraryWithService.checkExternalAvailability("Dune");

        assertTrue(result);
        verify(externalService, times(1)).isBookAvailable("Dune");
    }

    @Test
    void testImportBookFromExternalAddsBookToLibrary() {
        Library libraryWithService = new Library(externalService);
        Book externalBook = new Book("Foundation", "Isaac Asimov");
        when(externalService.fetchBookDetails("Foundation")).thenReturn(externalBook);

        libraryWithService.importBookFromExternal("Foundation");

        assertEquals(1, libraryWithService.getLivres().size());
        assertTrue(libraryWithService.getLivres().contains(externalBook));
        verify(externalService, times(1)).fetchBookDetails("Foundation");
    }

    @Test
    void testImportBookFromExternalThrowsExceptionWhenNotFound() {
        Library libraryWithService = new Library(externalService);
        when(externalService.fetchBookDetails("Livre Inexistant")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            libraryWithService.importBookFromExternal("Livre Inexistant");
        });

        verify(externalService, times(1)).fetchBookDetails("Livre Inexistant");
    }

    @Test
    void testMultipleCallsToIsBookAvailable() {
        Library libraryWithService = new Library(externalService);
        when(externalService.isBookAvailable("Book1")).thenReturn(true);
        when(externalService.isBookAvailable("Book2")).thenReturn(false);
        when(externalService.isBookAvailable("Book3")).thenReturn(true);

        boolean result1 = libraryWithService.checkExternalAvailability("Book1");
        boolean result2 = libraryWithService.checkExternalAvailability("Book2");
        boolean result3 = libraryWithService.checkExternalAvailability("Book3");

        assertTrue(result1);
        assertFalse(result2);
        assertTrue(result3);

        verify(externalService, times(1)).isBookAvailable("Book1");
        verify(externalService, times(1)).isBookAvailable("Book2");
        verify(externalService, times(1)).isBookAvailable("Book3");
        verify(externalService, times(3)).isBookAvailable(anyString());

        inOrder(externalService).verify(externalService).isBookAvailable("Book1");
        inOrder(externalService).verify(externalService).isBookAvailable("Book2");
        inOrder(externalService).verify(externalService).isBookAvailable("Book3");
    }

    @Test
    void testCheckExternalAvailabilityWithoutServiceThrowsException() {
        Library libraryWithoutService = new Library();

        assertThrows(IllegalStateException.class, () -> {
            libraryWithoutService.checkExternalAvailability("Any Book");
        });
    }

    @Test
    void testImportBookFromExternalWithoutServiceThrowsException() {
        Library libraryWithoutService = new Library();

        assertThrows(IllegalStateException.class, () -> {
            libraryWithoutService.importBookFromExternal("Any Book");
        });
    }

    // Etape 5 – Analyse de couverture avec JaCoCo
    // Voir le rapport Jacoco target/site/jacoco/index.html en faisant start ou directement depuis l'IDE
}