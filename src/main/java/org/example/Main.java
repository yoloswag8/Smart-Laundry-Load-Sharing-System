package org.example;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice=0;

        do {
            System.out.println("\n");
            System.out.println("================================================");
            System.out.println("          SMART LAUNDRY MANAGEMENT SYSTEM       ");
            System.out.println("================================================");

            System.out.println();
            System.out.println("                 MAIN MENU                      ");
            System.out.println("------------------------------------------------");

            System.out.println("   [1]  User Registration");
            System.out.println("   [2]  User Login");
            System.out.println("   [3]  Admin Login");

            System.out.println("------------------------------------------------");
            System.out.println("   [4]  Exit");
            System.out.println("================================================");

            System.out.print("\n   Enter your choice : ");

            if (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    UserRegistration.registerUser();
                    break;

                case 2:
                    UserLogin.loginUser(sc);

                    if (UserSession.isLoggedIn()
                            && "USER".equalsIgnoreCase(UserSession.getRole())) {
                        userMenu(sc);
                    } else {
                        UserSession.clearSession();
                    }
                    break;

                case 3:
                    AdminLogin.loginAdmin(sc);

                    if (UserSession.isLoggedIn()
                            && "ADMIN".equalsIgnoreCase(UserSession.getRole())) {
                        adminMenu(sc);
                    } else {
                        UserSession.clearSession();
                    }
                    break;

                case 4:
                    System.out.println("\nThank you for using Smart Laundry System!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);

        sc.close();
    }

    // USER MENU

    public static void userMenu(Scanner sc) {

        int choice=0;

        do {
            System.out.println("\n");
            System.out.println("================================================");
            System.out.println("                 USER DASHBOARD                 ");
            System.out.println("================================================");

            System.out.println("\n   Welcome, " + UserSession.getUserName());

            System.out.println("\n---------------- USER SERVICES ----------------");

            System.out.println("   [1]  View Machine Availability");
            System.out.println("   [2]  Machine Booking");
            System.out.println("   [3]  Cancel Booking");
            System.out.println("   [4]  Start Washing");
            System.out.println("   [5]  Complete Washing");
            System.out.println("   [6]  View User Booking History");
            System.out.println("   [7]  View Laundry History");
            System.out.println("   [8]  Report Machine Problem");

            System.out.println("------------------------------------------------");
            System.out.println("   [9]  Logout");
            System.out.println("================================================");

            System.out.print("\n   Enter your choice : ");
            if (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    MachineAvailability.viewMachines();
                    break;

                case 2:
                    if (AccessControl.requireLogin())
                        MachineBooking.bookMachine(sc);
                    break;

                case 3:
                    if (AccessControl.requireLogin())
                        CancelBooking.cancelBooking(sc);
                    break;

                case 4:
                    if (AccessControl.requireLogin())
                        StartWashing.startWashing(sc);
                    break;

                case 5:
                    if (AccessControl.requireLogin())
                        CompleteWashing.completeWashing(sc);
                    break;

                case 6:
                    if (AccessControl.requireLogin())
                        UserBookingHistory.viewHistory();
                    break;

                case 7:
                    if (AccessControl.requireLogin())
                        LaundryHistory.viewHistory();
                    break;

                case 8:
                    if (AccessControl.requireLogin())
                        MaintenanceReport.reportIssue(sc);
                    break;

                case 9:
                    Logout.logout();
                    System.out.println("Returning to Main Menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 9 && UserSession.isLoggedIn());
    }

    // ADMIN MENU

    public static void adminMenu(Scanner sc) {

        int choice=0;

        do {
            System.out.println("\n");
            System.out.println("================================================");
            System.out.println("                ADMIN DASHBOARD                 ");
            System.out.println("================================================");

            System.out.println("\n   Welcome, " + UserSession.getUserName());

            System.out.println("\n-------------- MACHINE MANAGEMENT -------------");

            System.out.println("   [1]  Admin Dashboard");
            System.out.println("   [2]  Add Washing Machine");
            System.out.println("   [3]  Update Washing Machine");
            System.out.println("   [4]  Delete Washing Machine");

            System.out.println("\n--------------- BOOKING MANAGEMENT -------------");

            System.out.println("   [5]  Search Booking");
            System.out.println("   [6]  View Maintenance Reports");
            System.out.println("   [7]  Update Maintenance Status");
            System.out.println("   [8]  View Waiting Queue");
            System.out.println("   [9]  Manage Waiting Queue");

            System.out.println("------------------------------------------------");
            System.out.println("   [10] Logout");
            System.out.println("================================================");

            System.out.print("\n   Enter your choice : ");

            if (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number!");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    AdminDashboard.showDashboard();
                    break;

                case 2:
                    if (AccessControl.requireAdmin())
                        AddMachine.addMachine(sc);
                    break;

                case 3:
                    if (AccessControl.requireAdmin())
                        UpdateMachine.updateMachine(sc);
                    break;

                case 4:
                    if (AccessControl.requireAdmin())
                        DeleteMachine.deleteMachine(sc);
                    break;

                case 5:
                    if (AccessControl.requireAdmin())
                        SearchBooking.searchBooking(sc);
                    break;

                case 6:
                    if (AccessControl.requireAdmin())
                        ViewMaintenance.viewReports();
                    break;

                case 7:
                    if (AccessControl.requireAdmin())
                        UpdateMaintenance.updateStatus(sc);
                    break;

                case 8:
                    if (AccessControl.requireAdmin())
                        ViewWaitingQueue.viewQueue();
                    break;

                case 9:
                    if (AccessControl.requireAdmin())
                        ManageQueue.manageQueue(sc);
                    break;

                case 10:
                    Logout.logout();
                    System.out.println("Returning to Main Menu...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 10 && UserSession.isLoggedIn());
    }
}