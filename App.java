package de.hnu;

import de.hnu.repository.RideRepository;
import de.hnu.repository.UserRepository;
import de.hnu.service.*;
import de.hnu.ui.NavigationService;
import de.hnu.ui.NavigationService.ViewType;

import javafx.application.Application;
import javafx.stage.Stage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Hauptklasse der Car Sharing Anwendung.
 *
 * Diese JavaFX-Anwendung ist ein Prototyp basierend auf Balsamiq-Mockups.
 * Sie demonstriert einen vollständigen Use Case: Fahrt suchen → Details → Buchen.
 *
 * Architektur:
 * - UI Layer (ui/): JavaFX Views
 * - Controller Layer (controller/): Event-Handling, Navigation
 * - Service Layer (service/): Business-Logik
 * - Repository Layer (repository/): In-Memory Datenhaltung (parallel zur DB)
 * - Model Layer (model/): JPA Entities
 * - Backend: Spring Boot REST API mit Derby Datenbank
 *
 * ISO 9241-11 Usability:
 * - Effektivität: Nutzer kann Hauptaufgabe (Fahrt buchen) abschließen
 * - Effizienz: Minimale Klicks, klare Navigation
 * - Zufriedenheit: Konsistentes Design, klares Feedback
 *
 * @author Samuel Klefe
 * @version 1.0
 */
@SpringBootApplication
public class App extends Application {

    private static ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Spring Boot Context parallel zu JavaFX starten
        springContext = SpringApplication.run(App.class);
        System.out.println("Spring Boot Backend gestartet auf http://localhost:8080");
    }

    @Override
    public void start(Stage primaryStage) {
        // Repositories initialisieren (In-Memory Datenspeicher)
        RideRepository rideRepository = new RideRepository();
        UserRepository userRepository = new UserRepository();

        // Services initialisieren (Business-Logik)
        RideService rideService = new RideService(rideRepository);
        FavoriteService favoriteService = new FavoriteService(userRepository, rideRepository);
        BookingService bookingService = new BookingService(userRepository);
        SessionService sessionService = new SessionService(userRepository);

        // Navigation-Service initialisieren
        NavigationService navigationService = new NavigationService(
                primaryStage,
                rideService,
                favoriteService,
                bookingService,
                sessionService
        );

        // Stage konfigurieren
        primaryStage.setTitle("Car Sharing - Find a Ride");
        primaryStage.setResizable(false); // Feste Größe wie Smartphone-Mockup

        // Startseite anzeigen (Page 115 - Find a Ride)
        navigationService.navigateTo(ViewType.FIND_RIDE);

        primaryStage.show();

        // ISO 9241-11: Anwendung ist sofort nutzbar ohne zusätzliche Schritte
        System.out.println("Car Sharing App gestartet.");
        System.out.println("Eingeloggter Benutzer: " + sessionService.getCurrentUser().getFullName());
    }

    @Override
    public void stop() {
        // Spring Boot Context beim Beenden schließen
        if (springContext != null) {
            springContext.close();
            System.out.println("Spring Boot Backend beendet.");
        }
    }

    /**
     * Main-Methode zum Starten der Anwendung.
     * Startet JavaFX Application, die dann Spring Boot initialisiert.
     */
    public static void main(String[] args) {
        // JavaFX Application.launch() ruft init() und start() auf
        launch(args);
    }
}

