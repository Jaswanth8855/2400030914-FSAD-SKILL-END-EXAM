package com.inventory;

import com.inventory.entity.Inventory;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Inventory.class)
                .buildSessionFactory();

        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        try {
            while (!exit) {
                System.out.println("\n=== Inventory Management System ===");
                System.out.println("1. Add Inventory (Create)");
                System.out.println("2. View All Inventory (Read)");
                System.out.println("3. Update Inventory (Update)");
                System.out.println("4. Delete Inventory (Delete)");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume the newline character

                switch (choice) {
                    case 1:
                        insertRecord(factory, scanner);
                        break;
                    case 2:
                        readRecords(factory);
                        break;
                    case 3:
                        updateRecord(factory, scanner);
                        break;
                    case 4:
                        deleteRecord(factory, scanner);
                        break;
                    case 5:
                        exit = true;
                        System.out.println("Exiting application...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } finally {
            factory.close();
            scanner.close();
        }
    }

    public static void insertRecord(SessionFactory factory, Scanner scanner) {
        Session session = factory.getCurrentSession();
        try {
            System.out.println("\n--- Add New Inventory ---");
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Description: ");
            String description = scanner.nextLine();
            System.out.print("Enter Status (e.g., In Stock, Out of Stock): ");
            String status = scanner.nextLine();

            Inventory newInventory = new Inventory(name, description, new Date(), status);

            session.beginTransaction();
            session.save(newInventory);
            session.getTransaction().commit();

            System.out.println("Insert complete! Generated ID: " + newInventory.getId());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void readRecords(SessionFactory factory) {
        Session session = factory.getCurrentSession();
        try {
            session.beginTransaction();
            
            List<Inventory> inventories = session.createQuery("from Inventory", Inventory.class).getResultList();
            
            System.out.println("\n--- All Inventory Records ---");
            if (inventories.isEmpty()) {
                System.out.println("No records found.");
            } else {
                for (Inventory inv : inventories) {
                    System.out.println(inv);
                }
            }
            
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void updateRecord(SessionFactory factory, Scanner scanner) {
        Session session = factory.getCurrentSession();
        try {
            System.out.println("\n--- Update Inventory ---");
            System.out.print("Enter Inventory ID to update: ");
            int id = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            session.beginTransaction();
            Inventory inventory = session.get(Inventory.class, id);

            if (inventory != null) {
                System.out.print("Enter new Name (Leave blank to keep '" + inventory.getName() + "'): ");
                String name = scanner.nextLine();
                if (!name.trim().isEmpty()) inventory.setName(name);

                System.out.print("Enter new Description (Leave blank to keep '" + inventory.getDescription() + "'): ");
                String description = scanner.nextLine();
                if (!description.trim().isEmpty()) inventory.setDescription(description);

                System.out.print("Enter new Status (Leave blank to keep '" + inventory.getStatus() + "'): ");
                String status = scanner.nextLine();
                if (!status.trim().isEmpty()) inventory.setStatus(status);
                
                inventory.setDate(new Date()); // Update the modification date

                session.getTransaction().commit();
                System.out.println("Update complete!");
            } else {
                System.out.println("Inventory with ID " + id + " not found.");
                session.getTransaction().commit();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void deleteRecord(SessionFactory factory, Scanner scanner) {
        Session session = factory.getCurrentSession();
        try {
            System.out.println("\n--- Delete Inventory ---");
            System.out.print("Enter Inventory ID to delete: ");
            int id = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            session.beginTransaction();
            Inventory inventory = session.get(Inventory.class, id);

            if (inventory != null) {
                session.delete(inventory);
                System.out.println("Delete complete!");
            } else {
                System.out.println("Inventory with ID " + id + " not found.");
            }

            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
