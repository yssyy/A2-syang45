package src;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Main driver class for PROG2004 Assessment 2 (Theme Park Management System).
 * Demonstrates Parts 1 to 8 independently through console output.
 *
 * @author Shiyuan Yang
 */
public class AssignmentTwo {

    public static void main(String[] args) {
        demoPart1();
        demoPart2();
        demoPart3();
        demoPart4();
        demoPart5();
        demoPart6();
        demoPart7();
        demoPart8();
    }

    // =========================================================================
    // Part 1 - Modelling the park's people
    // =========================================================================
    private static void demoPart1() {
        System.out.println("\n================ PART 1: PEOPLE ================");

        Staff s1 = new Staff(101, "Liam Chen", 30, "Ride Operator");
        Staff s2 = new Staff(102, "Emma Wilson", 26); // uses overloaded constructor

        Visitor v1 = new Visitor(201, "Alice Wang", 24, "VIP");
        Visitor v2 = new Visitor(202, "Ben Taylor", 19); // default Standard ticket
        Visitor v3 = new Visitor(203, "Chloe Brown", 35, "VIP");
        Visitor v4 = new Visitor(204, "David Kim", 16, "Standard");

        System.out.println(s1);
        System.out.println(s2);
        System.out.println(v1);
        System.out.println(v2);

        // Demonstrate ordering visitors naturally by age (Comparable)
        ArrayList<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(v1);
        visitors.add(v2);
        visitors.add(v3);
        visitors.add(v4);

        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        for (int i = 0; i < visitors.size(); i++) {
            System.out.println("  " + visitors.get(i));
        }

        // Demonstrate equality by ID
        Visitor v1Copy = new Visitor(201, "Alice Wang", 24, "VIP");
        System.out.println("Does v1 equal another Visitor object with same ID 201? " + v1.equals(v1Copy));
    }

    // =========================================================================
    // Part 2 - Modelling the park's attractions and inspections
    // =========================================================================
    private static void demoPart2() {
        System.out.println("\n================ PART 2: ATTRACTIONS & INSPECTIONS ================");

        Staff operator = new Staff(103, "Noah Patel", 32, "Senior Inspector");
        Ride coaster = new Ride("R01", "Dragon Coaster", 4, 120);
        Show stuntShow = new Show("S01", "Pirate Stunt Show", 5, "Harbour Stage");
        Toilet northToilet = new Toilet("North Gate");

        System.out.println(coaster);
        System.out.println(stuntShow);
        System.out.println(northToilet);

        // Assign and remove an operator
        coaster.assignOperator(operator);
        coaster.removeOperator();
        coaster.assignOperator(operator);

        // Staff inspects both a Ride and a Toilet using the Inspectable interface
        operator.performInspection(coaster, "Passed - brakes and tracks checked");
        operator.performInspection(northToilet, "Passed - clean and stocked");
    }

    // =========================================================================
    // Part 3 - The waiting line
    // =========================================================================
    private static void demoPart3() {
        System.out.println("\n================ PART 3: WAITING LINE ================");

        Ride ferris = new Ride("R02", "Sky Wheel", 3, 90);
        Visitor v1 = new Visitor(301, "Grace Liu", 21, "Standard");
        Visitor v2 = new Visitor(302, "Henry Park", 28, "VIP");
        Visitor v3 = new Visitor(303, "Isla Green", 15, "Standard");
        Visitor v4 = new Visitor(304, "Jack White", 33, "VIP");

        ferris.addVisitorToQueue(v1);
        ferris.addVisitorToQueue(v2);
        ferris.addVisitorToQueue(v3);
        ferris.addVisitorToQueue(v4);

        ferris.printQueue();
        ferris.removeVisitorFromQueue();
        ferris.printQueue();
    }

    // =========================================================================
    // Part 4 - The visit history
    // =========================================================================
    private static void demoPart4() {
        System.out.println("\n================ PART 4: VISIT HISTORY ================");

        Show magicShow = new Show("S02", "Magic Theatre", 4, "Grand Hall");
        Visitor v1 = new Visitor(401, "Mia Zhang", 27, "VIP");
        Visitor v2 = new Visitor(402, "Lucas Reed", 18, "Standard");
        Visitor v3 = new Visitor(403, "Mia Zhang", 31, "Standard"); // same name, different ticket
        Visitor v4 = new Visitor(404, "Owen Ross", 22, "VIP");

        magicShow.addVisitorToHistory(v1);
        magicShow.addVisitorToHistory(v2);
        magicShow.addVisitorToHistory(v3);
        magicShow.addVisitorToHistory(v4);

        // Check membership using a new Visitor object with the same ID
        Visitor searchVisitor = new Visitor(402, "Lucas Reed", 18, "Standard");
        Visitor missingVisitor = new Visitor(499, "Nobody", 20, "Standard");
        magicShow.checkVisitorInHistory(searchVisitor);
        magicShow.checkVisitorInHistory(missingVisitor);

        magicShow.numberOfVisitors();
        magicShow.printHistory();
        magicShow.printHistoryByAge();
        magicShow.printHistoryByNameAndTicket();
    }

    // =========================================================================
    // Part 5 - Operating an attraction
    // =========================================================================
    private static void demoPart5() {
        System.out.println("\n================ PART 5: OPERATING AN ATTRACTION ================");

        Staff op1 = new Staff(104, "Sophia Martin", 29, "Ride Operator");
        Staff op2 = new Staff(105, "Ethan Brooks", 34, "Show Manager");

        Ride splash = new Ride("R03", "River Splash", 2, 110);
        Show dolphinShow = new Show("S03", "Dolphin Live", 3, "Ocean Arena");

        // Ride refuses when there is no operator
        splash.runOneCycle();

        splash.assignOperator(op1);
        // Ride refuses when queue is empty
        splash.runOneCycle();

        // Add 3 visitors to Ride queue
        splash.addVisitorToQueue(new Visitor(501, "Ava Scott", 20, "Standard"));
        splash.addVisitorToQueue(new Visitor(502, "Leo Hill", 25, "VIP"));
        splash.addVisitorToQueue(new Visitor(503, "Zoe Adams", 19, "Standard"));

        // Ride refuses while closed for inspection
        splash.startInspection();
        splash.runOneCycle();
        splash.completeInspection("Passed");

        System.out.println("Before running Ride cycle -> Cycles: " + splash.getNumOfCycles());
        splash.printQueue();
        splash.runOneCycle();
        System.out.println("After running Ride cycle -> Cycles: " + splash.getNumOfCycles());
        splash.printQueue();
        splash.printHistory();

        // Show runs even when queue is empty
        dolphinShow.assignOperator(op2);
        System.out.println("Before empty Show cycle -> Cycles: " + dolphinShow.getNumOfCycles());
        dolphinShow.runOneCycle();
        System.out.println("After empty Show cycle -> Cycles: " + dolphinShow.getNumOfCycles());
    }

    // =========================================================================
    // Part 6 - Managing the park
    // =========================================================================
    private static void demoPart6() {
        System.out.println("\n================ PART 6: MANAGING THE PARK ================");

        ThemePark park = new ThemePark("Sunny Coast Adventure Park");
        Staff op = new Staff(106, "Chloe Evans", 27, "Operator");

        Ride r1 = new Ride("R10", "Thunder Drop", 3, 130);
        Show s1 = new Show("S10", "Fireworks Parade", 4, "Central Plaza");
        r1.assignOperator(op);
        s1.assignOperator(op);

        park.addAttraction(r1);
        park.addAttraction(s1);

        // Direct lookup by ID
        park.getAttraction("R10");
        park.getAttraction("X99");

        // Shared visitors attend multiple attractions (and one rides twice)
        Visitor v1 = new Visitor(601, "Ryan Bell", 23, "VIP");
        Visitor v2 = new Visitor(602, "Hannah Cook", 29, "Standard");
        Visitor v3 = new Visitor(603, "Sam Ward", 17, "Standard");

        r1.addVisitorToQueue(v1);
        r1.addVisitorToQueue(v2);
        r1.runOneCycle();

        // v1 rides a second time
        r1.addVisitorToQueue(v1);
        r1.runOneCycle();

        // v1 and v3 attend the show
        s1.addVisitorToQueue(v1);
        s1.addVisitorToQueue(v3);
        s1.runOneCycle();

        // Total seats = 5 (3 on Ride + 2 on Show), distinct visitors = 3
        park.printAttractionSeatCounts();
        park.countDistinctVisitors();
    }

    // =========================================================================
    // Part 7 - Backing up and restoring the park
    // =========================================================================
    private static void demoPart7() {
        System.out.println("\n================ PART 7: BACKUP AND RESTORE ================");

        ThemePark originalPark = new ThemePark("Gold Coast World");
        Staff op1 = new Staff(107, "Daniel Wu", 31, "Ride Operator");
        Staff op2 = new Staff(108, "Olivia King", 25, "Stage Host");

        Ride coaster = new Ride("R20", "Jet Coaster", 2, 125);
        Show theatre = new Show("S20", "Laser Show", 3, "Star Dome");
        coaster.assignOperator(op1);
        theatre.assignOperator(op2);

        Visitor v1 = new Visitor(701, "Ella Young", 22, "VIP");
        Visitor v2 = new Visitor(702, "Max Hall", 30, "Standard");
        Visitor v3 = new Visitor(703, "Ruby Allen", 18, "Standard");
        Visitor v4 = new Visitor(704, "Oscar Wright", 26, "VIP");

        // Serve 2 visitors on coaster, leave 1 waiting
        coaster.addVisitorToQueue(v1);
        coaster.addVisitorToQueue(v2);
        coaster.addVisitorToQueue(v3);
        coaster.runOneCycle();

        // Serve 1 on show, leave 1 waiting
        theatre.addVisitorToQueue(v4);
        theatre.runOneCycle();
        theatre.addVisitorToQueue(v1);

        originalPark.addAttraction(coaster);
        originalPark.addAttraction(theatre);

        String backupFile = "park_backup.txt";
        ParkIO.savePark(originalPark, backupFile);

        // Restore into a fresh ThemePark and verify contents
        ThemePark restoredPark = ParkIO.loadPark(backupFile);
        if (restoredPark != null) {
            System.out.println("Verifying restored park: " + restoredPark.getParkName());
            restoredPark.printAttractionSeatCounts();
            restoredPark.countDistinctVisitors();

            Attraction rLoaded = restoredPark.getAttraction("R20");
            if (rLoaded != null) {
                rLoaded.printQueue();
                rLoaded.printHistory();
            }
            Attraction sLoaded = restoredPark.getAttraction("S20");
            if (sLoaded != null) {
                sLoaded.printQueue();
                sLoaded.printHistory();
            }
        }

        // Test 1: Missing file
        System.out.println("--- Testing missing backup file ---");
        ParkIO.loadPark("does_not_exist.txt");

        // Test 2: File containing malformed lines
        System.out.println("--- Testing corrupted backup file ---");
        String corruptFile = "corrupt_backup.txt";
        createCorruptSampleFile(corruptFile);
        ThemePark partialPark = ParkIO.loadPark(corruptFile);
        if (partialPark != null) {
            partialPark.printAttractionSeatCounts();
        }
    }

    /**
     * Writes a small backup file with deliberate bad lines to test error recovery.
     */
    private static void createCorruptSampleFile(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("PARK,Recovery Test Park");
            writer.newLine();
            writer.write("STAFF,109,Tom Lee,29,Operator");
            writer.newLine();
            writer.write("VISITOR,750,Valid Visitor,24,Standard");
            writer.newLine();
            writer.write("VISITOR,not_a_number,Broken Visitor,20,VIP");
            writer.newLine();
            writer.write("BADTAG,123,456");
            writer.newLine();
            writer.write("RIDE,R99,Backup Coaster,2,120,1,109");
            writer.newLine();
            writer.write("HISTORY,R99,750");
            writer.newLine();
            writer.write("QUEUE,R99,9999"); // unknown visitor ID
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Could not create corrupt test file: " + e.getMessage());
        }
    }

    // =========================================================================
    // Part 8 - Running the park concurrently
    // =========================================================================
    private static void demoPart8() {
        System.out.println("\n================ PART 8: CONCURRENT OPERATION ================");

        ThemePark livePark = new ThemePark("Live Action Theme Park");
        Staff op1 = new Staff(110, "Alex Turner", 28, "Operator");
        Staff op2 = new Staff(111, "Bella Clark", 24, "Operator");
        Staff op3 = new Staff(112, "Chris Moore", 35, "Show Host");

        Ride rideA = new Ride("R30", "Hyper Loop", 2, 120);
        Ride rideB = new Ride("R31", "Wild Rapids", 3, 100);
        Show showA = new Show("S30", "Acrobat Arena", 3, "Big Top");

        rideA.assignOperator(op1);
        rideB.assignOperator(op2);
        showA.assignOperator(op3);

        // Queue 6 visitors for rideA (3 cycles x 2 = 6)
        for (int i = 1; i <= 6; i++) {
            rideA.addVisitorToQueue(new Visitor(800 + i, "RiderA-" + i, 20 + i, "Standard"));
        }
        // Queue 6 visitors for rideB (2 cycles x 3 = 6, 3rd cycle empty)
        for (int i = 1; i <= 6; i++) {
            rideB.addVisitorToQueue(new Visitor(820 + i, "RiderB-" + i, 18 + i, "VIP"));
        }
        // Queue 4 visitors for showA (3 cycles: 3 + 1 + 0 = 4)
        for (int i = 1; i <= 4; i++) {
            showA.addVisitorToQueue(new Visitor(840 + i, "Viewer-" + i, 22 + i, "Standard"));
        }

        livePark.addAttraction(rideA);
        livePark.addAttraction(rideB);
        livePark.addAttraction(showA);

        ArrayList<Attraction> activeList = new ArrayList<Attraction>();
        activeList.add(rideA);
        activeList.add(rideB);
        activeList.add(showA);

        // Run all 3 attractions concurrently for 3 cycles each (Expected total served: 6 + 6 + 4 = 16)
        livePark.runAttractionsConcurrently(activeList, 3);
        System.out.println("Expected total served: 16 | Actual synchronized total: " + livePark.getTotalVisitorsServed());
    }
}