package com.advancedjava;

import com.advancedjava.concurrent.ConcurrentHashMapDemo;
import com.advancedjava.functional.LambdaDemo;
import com.advancedjava.hashmap.HashMapDemo;
import com.advancedjava.iterator.IteratorDemo;
import com.advancedjava.methodreference.MethodReferenceDemo;
import com.advancedjava.parallel.ParallelStreamDemo;
import com.advancedjava.streams.StreamAPIDemo;
import com.advancedjava.weakmap.WeakHashMapDemo;

import java.util.Scanner;

/**
 * ADVANCED JAVA COLLECTIONS & FUNCTIONAL PROGRAMMING MANAGEMENT SYSTEM
 * 
 * Interactive Console Application coordinating Modules 1 to 8:
 * 1. HashMap Internal Working
 * 2. ConcurrentHashMap Demonstration
 * 3. Fail-Fast vs Fail-Safe Iterators
 * 4. WeakHashMap Demonstration
 * 5. Lambda Expressions & Functional Interfaces
 * 6. Stream API & Collectors
 * 7. Method References
 * 8. Parallel Streams
 * 9. Run Complete Demonstration
 * 10. Exit
 */
public class Main {

    public static void main(String[] args) {
        // If passed --all or runNonInteractive, run complete demo and exit
        if (args.length > 0 && ("--all".equalsIgnoreCase(args[0]) || "all".equalsIgnoreCase(args[0]))) {
            runCompleteDemonstration();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.print("Enter Your Choice: ");
            String input = scanner.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\n[ERROR] Invalid input! Please enter a number between 1 and 10.\n");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    HashMapDemo.run();
                    pauseForUser(scanner);
                }
                case 2 -> {
                    ConcurrentHashMapDemo.run();
                    pauseForUser(scanner);
                }
                case 3 -> {
                    IteratorDemo.run();
                    pauseForUser(scanner);
                }
                case 4 -> {
                    WeakHashMapDemo.run();
                    pauseForUser(scanner);
                }
                case 5 -> {
                    LambdaDemo.run();
                    pauseForUser(scanner);
                }
                case 6 -> {
                    StreamAPIDemo.run();
                    pauseForUser(scanner);
                }
                case 7 -> {
                    MethodReferenceDemo.run();
                    pauseForUser(scanner);
                }
                case 8 -> {
                    ParallelStreamDemo.run();
                    pauseForUser(scanner);
                }
                case 9 -> {
                    runCompleteDemonstration();
                    pauseForUser(scanner);
                }
                case 10 -> {
                    System.out.println("\nExiting Advanced Java Collections & Functional Programming System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("\n[ERROR] Invalid choice: " + choice + ". Please select an option from 1 to 10.\n");
            }
        }
    }

    private static void displayMenu() {
        System.out.println("==================================================");
        System.out.println(" ADVANCED JAVA COLLECTIONS & FUNCTIONAL PROGRAMMING");
        System.out.println("==================================================");
        System.out.println();
        System.out.println("1. HashMap Internal Working");
        System.out.println("2. ConcurrentHashMap Demonstration");
        System.out.println("3. Fail-Fast vs Fail-Safe Iterators");
        System.out.println("4. WeakHashMap Demonstration");
        System.out.println("5. Lambda Expressions & Functional Interfaces");
        System.out.println("6. Stream API & Collectors");
        System.out.println("7. Method References");
        System.out.println("8. Parallel Streams");
        System.out.println("9. Run Complete Demonstration");
        System.out.println("10. Exit");
        System.out.println();
    }

    private static void pauseForUser(Scanner scanner) {
        System.out.print("Press [Enter] to return to the main menu...");
        try {
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        } catch (Exception ignored) {
        }
        System.out.println();
    }

    public static void runCompleteDemonstration() {
        System.out.println("\n********************************************************************************");
        System.out.println("           RUNNING COMPLETE SUITE (MODULES 1 TO 8 SEQUENTIALLY)                ");
        System.out.println("********************************************************************************\n");

        HashMapDemo.run();
        ConcurrentHashMapDemo.run();
        IteratorDemo.run();
        WeakHashMapDemo.run();
        LambdaDemo.run();
        StreamAPIDemo.run();
        MethodReferenceDemo.run();
        ParallelStreamDemo.run();

        System.out.println("********************************************************************************");
        System.out.println("           ALL 8 MODULES SUCCESSFULLY EXECUTED AND VERIFIED                     ");
        System.out.println("********************************************************************************\n");
    }
}
