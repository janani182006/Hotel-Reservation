import java.io.*;
import java.util.*;

class Room {
    int roomNumber;
    String category;
    double price;
    boolean isBooked;

    Room(int roomNumber, String category, double price, boolean isBooked) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.isBooked = isBooked;
    }

    @Override
    public String toString() {
        return roomNumber + "," + category + "," + price + "," + isBooked;
    }
}

class Reservation {
    String customerName;
    int roomNumber;
    double amountPaid;

    Reservation(String customerName, int roomNumber, double amountPaid) {
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.amountPaid = amountPaid;
    }

    @Override
    public String toString() {
        return customerName + "," + roomNumber + "," + amountPaid;
    }
}

public class HotelReservationSystem {
    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<Reservation> reservations = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadRooms();
        loadReservations();

        int choice;
        do {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. Show Available Rooms");
            System.out.println("2. Make Reservation");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View All Reservations");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> showAvailableRooms();
                case 2 -> makeReservation();
                case 3 -> cancelReservation();
                case 4 -> viewReservations();
                case 5 -> {
                    saveRooms();
                    saveReservations();
                    System.out.println("Data saved. Exiting...");
                }
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 5);
    }

    // Load rooms from file
    static void loadRooms() {
        File file = new File("rooms.txt");
        if (!file.exists()) {
            // If file not found, create default rooms
            rooms.add(new Room(101, "Standard", 2000, false));
            rooms.add(new Room(102, "Standard", 2000, false));
            rooms.add(new Room(201, "Deluxe", 3500, false));
            rooms.add(new Room(202, "Deluxe", 3500, false));
            rooms.add(new Room(301, "Suite", 5000, false));
            saveRooms();
            return;
        }
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");
                rooms.add(new Room(
                        Integer.parseInt(data[0]),
                        data[1],
                        Double.parseDouble(data[2]),
                        Boolean.parseBoolean(data[3])
                ));
            }
        } catch (Exception e) {
            System.out.println("Error loading rooms: " + e.getMessage());
        }
    }

    // Save rooms to file
    static void saveRooms() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("rooms.txt"))) {
            for (Room r : rooms) {
                writer.println(r);
            }
        } catch (Exception e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    // Load reservations from file
    static void loadReservations() {
        File file = new File("reservations.txt");
        if (!file.exists()) return;

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String[] data = reader.nextLine().split(",");
                reservations.add(new Reservation(data[0], Integer.parseInt(data[1]), Double.parseDouble(data[2])));
                // mark booked rooms
                for (Room r : rooms) {
                    if (r.roomNumber == Integer.parseInt(data[1])) {
                        r.isBooked = true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }

    // Save reservations to file
    static void saveReservations() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("reservations.txt"))) {
            for (Reservation res : reservations) {
                writer.println(res);
            }
        } catch (Exception e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    // Show available rooms
    static void showAvailableRooms() {
        System.out.println("\nAvailable Rooms:");
        for (Room r : rooms) {
            if (!r.isBooked) {
                System.out.println("Room " + r.roomNumber + " (" + r.category + ") - Price: ₹" + r.price);
            }
        }
    }

    // Make reservation with payment
    static void makeReservation() {
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();

        showAvailableRooms();
        System.out.print("Enter room number to book: ");
        int roomNo = sc.nextInt();
        sc.nextLine();

        for (Room r : rooms) {
            if (r.roomNumber == roomNo && !r.isBooked) {
                System.out.println("Room " + r.roomNumber + " (" + r.category + ") costs ₹" + r.price);
                System.out.print("Enter payment amount: ₹");
                double payment = sc.nextDouble();
                sc.nextLine();

                if (payment >= r.price) {
                    r.isBooked = true;
                    reservations.add(new Reservation(name, roomNo, payment));
                    saveRooms();
                    saveReservations();
                    System.out.println("✅ Reservation successful for " + name + " in Room " + r.roomNumber);
                    return;
                } else {
                    System.out.println("❌ Payment failed! Amount is less than required.");
                    return;
                }
            }
        }
        System.out.println("Room not available or invalid!");
    }

    // Cancel reservation
    static void cancelReservation() {
        System.out.print("Enter customer name to cancel booking: ");
        String name = sc.nextLine();

        for (Reservation res : reservations) {
            if (res.customerName.equalsIgnoreCase(name)) {
                // free the room
                for (Room r : rooms) {
                    if (r.roomNumber == res.roomNumber) {
                        r.isBooked = false;
                    }
                }
                reservations.remove(res);
                saveRooms();
                saveReservations();
                System.out.println("Reservation cancelled for " + name + ". Refund: ₹" + res.amountPaid);
                return;
            }
        }
        System.out.println("No reservation found for " + name);
    }

    // View all reservations
    static void viewReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        System.out.println("\nCurrent Reservations:");
        for (Reservation res : reservations) {
            System.out.println(res.customerName + " -> Room " + res.roomNumber + ", Paid: ₹" + res.amountPaid);
        }
    }
}

