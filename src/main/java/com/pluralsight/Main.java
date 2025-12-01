package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // requires username/password same as Northwind project
        if (args.length != 2) {
            System.out.println("Application needs two arguments to run:");
            System.out.println("java com.pluralsight.Main <username> <password>");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        // Create DataSource
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Sakila Movies ---");
            System.out.println("1) Search actors by last name");
            System.out.println("2) Search movies by actor name");
            System.out.println("0) Exit");
            System.out.print("Select an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // clear newline

            switch (choice) {
                case 1:
                    searchActorsByLastName(dataSource, scanner);
                    break;
                case 2:
                    searchMoviesByActor(dataSource, scanner);
                    break;
                case 0:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // OPTION 1: SEARCH ACTORS BY LAST NAME
    // -------------------------------------------------------------------------
    private static void searchActorsByLastName(BasicDataSource dataSource, Scanner scanner) {
        System.out.print("\nEnter last name: ");
        String lastName = scanner.nextLine();

        String sql = """
            SELECT actor_id, first_name, last_name
            FROM actor
            WHERE last_name LIKE ?
            ORDER BY first_name;
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, lastName + "%");

            try (ResultSet results = statement.executeQuery()) {

                // check for empty result (using try-with-resources style)
                if (!results.next()) {
                    System.out.println("No actors found with that last name.");
                    return;
                }

                System.out.println("\nMatching actors:\n");

                do {
                    int id = results.getInt("actor_id");
                    String first = results.getString("first_name");
                    String last = results.getString("last_name");

                    System.out.printf("%d - %s %s%n", id, first, last);

                } while (results.next());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // OPTION 2: SEARCH MOVIES BY ACTOR NAME
    // -------------------------------------------------------------------------
    private static void searchMoviesByActor(BasicDataSource dataSource, Scanner scanner) {

        System.out.print("\nEnter actor FIRST name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter actor LAST name: ");
        String lastName = scanner.nextLine();

        String sql = """
            SELECT f.film_id, f.title, f.description, f.release_year, f.length
            FROM film f
            INNER JOIN film_actor fa ON f.film_id = fa.film_id
            INNER JOIN actor a ON a.actor_id = fa.actor_id
            WHERE a.first_name = ? AND a.last_name = ?
            ORDER BY title;
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);

            try (ResultSet results = statement.executeQuery()) {

                if (!results.next()) {
                    System.out.println("\nNo movies found for that actor.");
                    return;
                }

                System.out.println("\nMovies featuring " + firstName + " " + lastName + ":\n");

                do {
                    int filmId = results.getInt("film_id");
                    String title = results.getString("title");
                    String desc = results.getString("description");
                    int releaseYear = results.getInt("release_year");
                    int length = results.getInt("length");

                    System.out.printf("""
                            Film ID: %d
                            Title: %s
                            Year: %d
                            Length: %d min
                            Description: %s
                            -----------------------------------------
                            """,
                            filmId, title, releaseYear, length, desc);

                } while (results.next());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
