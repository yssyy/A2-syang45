package src;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Queue;

/**
 * Handles saving and restoring ThemePark data using a tagged CSV text file.
 * Keeps all file I/O separate from the model classes.
 *
 * @author Shiyuan Yang
 */
public class ParkIO {

    /**
     * Saves the park's attractions, operators, waiting queues, and visit histories to a file.
     *
     * @param park     the ThemePark to back up
     * @param filePath path of the output file
     * @return true if saved successfully, false otherwise
     */
    public static boolean savePark(ThemePark park, String filePath) {
        if (park == null || filePath == null || filePath.trim().isEmpty()) {
            System.out.println("Backup failed: park or file path is invalid.");
            return false;
        }

        ArrayList<Attraction> attractions = park.getAllAttractions();
        HashMap<Integer, Staff> staffMap = new HashMap<Integer, Staff>();
        HashMap<Integer, Visitor> visitorMap = new HashMap<Integer, Visitor>();

        // Collect unique staff and visitors first so each person is stored once by ID
        for (int i = 0; i < attractions.size(); i++) {
            Attraction a = attractions.get(i);
            if (a.getOperator() != null) {
                staffMap.put(a.getOperator().getId(), a.getOperator());
            }

            Queue<Visitor> q = a.getWaitingLineCopy();
            Iterator<Visitor> qIt = q.iterator();
            while (qIt.hasNext()) {
                Visitor v = qIt.next();
                visitorMap.put(v.getId(), v);
            }

            ArrayList<Visitor> hist = a.getVisitHistoryCopy();
            Iterator<Visitor> hIt = hist.iterator();
            while (hIt.hasNext()) {
                Visitor v = hIt.next();
                visitorMap.put(v.getId(), v);
            }
        }

        File file = new File(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // 1. Park name
            writer.write("PARK," + park.getParkName());
            writer.newLine();

            // 2. Staff records
            Iterator<Integer> sIt = staffMap.keySet().iterator();
            while (sIt.hasNext()) {
                Staff s = staffMap.get(sIt.next());
                writer.write("STAFF," + s.getId() + "," + s.getName() + "," + s.getAge() + "," + s.getRole());
                writer.newLine();
            }

            // 3. Visitor records
            Iterator<Integer> vIt = visitorMap.keySet().iterator();
            while (vIt.hasNext()) {
                Visitor v = visitorMap.get(vIt.next());
                writer.write("VISITOR," + v.getId() + "," + v.getName() + "," + v.getAge() + "," + v.getTicketType());
                writer.newLine();
            }

            // 4. Attraction records
            for (int i = 0; i < attractions.size(); i++) {
                Attraction a = attractions.get(i);
                String opId = (a.getOperator() != null) ? String.valueOf(a.getOperator().getId()) : "NONE";
                if (a instanceof Ride) {
                    Ride r = (Ride) a;
                    writer.write("RIDE," + r.getAttractionId() + "," + r.getName() + ","
                            + r.getMaxVisitorsPerCycle() + "," + r.getMinHeightCm() + ","
                            + r.getNumOfCycles() + "," + opId);
                    writer.newLine();
                } else if (a instanceof Show) {
                    Show sh = (Show) a;
                    writer.write("SHOW," + sh.getAttractionId() + "," + sh.getName() + ","
                            + sh.getMaxVisitorsPerCycle() + "," + sh.getVenue() + ","
                            + sh.getNumOfCycles() + "," + opId);
                    writer.newLine();
                }
            }

            // 5. Queue and history links (preserves order and repeat visits)
            for (int i = 0; i < attractions.size(); i++) {
                Attraction a = attractions.get(i);

                Queue<Visitor> q = a.getWaitingLineCopy();
                Iterator<Visitor> qIt = q.iterator();
                while (qIt.hasNext()) {
                    Visitor v = qIt.next();
                    writer.write("QUEUE," + a.getAttractionId() + "," + v.getId());
                    writer.newLine();
                }

                ArrayList<Visitor> hist = a.getVisitHistoryCopy();
                Iterator<Visitor> hIt = hist.iterator();
                while (hIt.hasNext()) {
                    Visitor v = hIt.next();
                    writer.write("HISTORY," + a.getAttractionId() + "," + v.getId());
                    writer.newLine();
                }
            }

            System.out.println("Park backup saved successfully to: " + filePath);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving park backup to " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Restores a ThemePark from a backup file.
     * Skips malformed lines with a warning instead of crashing.
     *
     * @param filePath path of the backup file
     * @return the restored ThemePark, or null if the file cannot be read
     */
    public static ThemePark loadPark(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            System.out.println("Restore failed: file path is empty.");
            return null;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Restore failed: file does not exist (" + filePath + ").");
            return null;
        }

        String parkName = "Restored Theme Park";
        HashMap<Integer, Staff> staffMap = new HashMap<Integer, Staff>();
        HashMap<Integer, Visitor> visitorMap = new HashMap<Integer, Visitor>();
        HashMap<String, Attraction> attractionMap = new HashMap<String, Attraction>();
        ArrayList<Attraction> attractionList = new ArrayList<Attraction>();

        int lineNum = 0;
        int skippedLines = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Catch bad lines individually so one corrupt row does not lose the rest of the park
                try {
                    String[] parts = line.split(",", -1);
                    String tag = parts[0].trim();

                    if (tag.equals("PARK")) {
                        if (parts.length != 2 || parts[1].trim().isEmpty()) {
                            throw new IllegalArgumentException("Invalid PARK record.");
                        }
                        parkName = parts[1].trim();
                    } else if (tag.equals("STAFF")) {
                        if (parts.length != 5) {
                            throw new IllegalArgumentException("STAFF line requires 5 fields.");
                        }
                        int id = Integer.parseInt(parts[1].trim());
                        String name = parts[2].trim();
                        int age = Integer.parseInt(parts[3].trim());
                        String role = parts[4].trim();
                        staffMap.put(id, new Staff(id, name, age, role));
                    } else if (tag.equals("VISITOR")) {
                        if (parts.length != 5) {
                            throw new IllegalArgumentException("VISITOR line requires 5 fields.");
                        }
                        int id = Integer.parseInt(parts[1].trim());
                        String name = parts[2].trim();
                        int age = Integer.parseInt(parts[3].trim());
                        String ticket = parts[4].trim();
                        visitorMap.put(id, new Visitor(id, name, age, ticket));
                    } else if (tag.equals("RIDE")) {
                        if (parts.length != 7) {
                            throw new IllegalArgumentException("RIDE line requires 7 fields.");
                        }
                        String id = parts[1].trim();
                        String name = parts[2].trim();
                        int max = Integer.parseInt(parts[3].trim());
                        int minHeight = Integer.parseInt(parts[4].trim());
                        int cycles = Integer.parseInt(parts[5].trim());
                        String opStr = parts[6].trim();

                        Ride r = new Ride(id, name, max, minHeight);
                        r.restoreCycles(cycles);
                        if (!opStr.equals("NONE")) {
                            int opId = Integer.parseInt(opStr);
                            Staff op = staffMap.get(opId);
                            if (op == null) {
                                throw new IllegalArgumentException("Unknown staff ID: " + opId);
                            }
                            r.restoreOperator(op);
                        }
                        attractionMap.put(id, r);
                        attractionList.add(r);
                    } else if (tag.equals("SHOW")) {
                        if (parts.length != 7) {
                            throw new IllegalArgumentException("SHOW line requires 7 fields.");
                        }
                        String id = parts[1].trim();
                        String name = parts[2].trim();
                        int max = Integer.parseInt(parts[3].trim());
                        String venue = parts[4].trim();
                        int cycles = Integer.parseInt(parts[5].trim());
                        String opStr = parts[6].trim();

                        Show sh = new Show(id, name, max, venue);
                        sh.restoreCycles(cycles);
                        if (!opStr.equals("NONE")) {
                            int opId = Integer.parseInt(opStr);
                            Staff op = staffMap.get(opId);
                            if (op == null) {
                                throw new IllegalArgumentException("Unknown staff ID: " + opId);
                            }
                            sh.restoreOperator(op);
                        }
                        attractionMap.put(id, sh);
                        attractionList.add(sh);
                    } else if (tag.equals("QUEUE")) {
                        if (parts.length != 3) {
                            throw new IllegalArgumentException("QUEUE line requires 3 fields.");
                        }
                        Attraction a = attractionMap.get(parts[1].trim());
                        Visitor v = visitorMap.get(Integer.parseInt(parts[2].trim()));
                        if (a == null || v == null) {
                            throw new IllegalArgumentException("Unknown attraction or visitor ID in QUEUE.");
                        }
                        a.restoreQueueVisitor(v);
                    } else if (tag.equals("HISTORY")) {
                        if (parts.length != 3) {
                            throw new IllegalArgumentException("HISTORY line requires 3 fields.");
                        }
                        Attraction a = attractionMap.get(parts[1].trim());
                        Visitor v = visitorMap.get(Integer.parseInt(parts[2].trim()));
                        if (a == null || v == null) {
                            throw new IllegalArgumentException("Unknown attraction or visitor ID in HISTORY.");
                        }
                        a.restoreHistoryVisitor(v);
                    } else {
                        throw new IllegalArgumentException("Unknown record tag: " + tag);
                    }
                } catch (RuntimeException e) {
                    skippedLines++;
                    System.out.println("Warning: skipped malformed line " + lineNum + " -> " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading backup file " + filePath + ": " + e.getMessage());
            return null;
        }

        ThemePark restored = new ThemePark(parkName);
        for (int i = 0; i < attractionList.size(); i++) {
            restored.restoreAttraction(attractionList.get(i));
        }
        System.out.println("Park restore completed from " + filePath
                + " (" + attractionList.size() + " attraction(s) loaded, "
                + skippedLines + " malformed line(s) skipped).");
        return restored;
    }
}