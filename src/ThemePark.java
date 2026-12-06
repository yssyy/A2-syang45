package src;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Manages all attractions in the theme park, tracks park-wide statistics,
 * and runs multiple attractions concurrently using a thread pool.
 *
 * @author Shiyuan Yang
 */
public class ThemePark {
    private String parkName;
    private HashMap<String, Attraction> attractions;
    private int totalVisitorsServed;

    /**
     * Creates a ThemePark with the given name.
     *
     * @param parkName name of the theme park
     */
    public ThemePark(String parkName) {
        if (parkName == null || parkName.trim().isEmpty()) {
            throw new IllegalArgumentException("Park name cannot be empty.");
        }
        this.parkName = parkName.trim();
        this.attractions = new HashMap<String, Attraction>();
        this.totalVisitorsServed = 0;
    }

    public String getParkName() {
        return parkName;
    }

    /**
     * Registers an attraction in the park map using its unique ID.
     */
    public void addAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("Cannot register a null attraction.");
            return;
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            System.out.println("Attraction ID " + id + " already exists in " + parkName + ".");
            return;
        }
        attractions.put(id, attraction);
        System.out.println("Registered attraction: " + attraction.getName() + " (ID: " + id + ").");
    }

    // Quiet helper used by ParkIO when restoring from a backup file
    public void restoreAttraction(Attraction attraction) {
        if (attraction != null) {
            attractions.put(attraction.getAttractionId(), attraction);
        }
    }

    /**
     * Looks up an attraction directly by its ID.
     */
    public Attraction getAttraction(String attractionId) {
        if (attractionId == null) {
            System.out.println("Lookup failed: attraction ID is null.");
            return null;
        }
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("No attraction found with ID: " + attractionId);
        } else {
            System.out.println("Found attraction by ID " + attractionId + ": " + found);
        }
        return found;
    }

    /**
     * Returns all registered attractions as a list.
     */
    public ArrayList<Attraction> getAllAttractions() {
        ArrayList<Attraction> list = new ArrayList<Attraction>();
        Iterator<String> keyIt = attractions.keySet().iterator();
        while (keyIt.hasNext()) {
            String id = keyIt.next();
            list.add(attractions.get(id));
        }
        return list;
    }

    /**
     * Prints how many total seats (visits) each attraction has served.
     */
    public void printAttractionSeatCounts() {
        System.out.println("Seats served per attraction in " + parkName + ":");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        Iterator<String> keyIt = attractions.keySet().iterator();
        while (keyIt.hasNext()) {
            String id = keyIt.next();
            Attraction a = attractions.get(id);
            int seats = a.getVisitHistoryCopy().size();
            System.out.println("  - " + a.getName() + " (ID: " + id + "): " + seats + " seat(s) served");
        }
    }

    /**
     * Counts how many distinct visitors have been served across the whole park.
     * Uses a HashSet so visitors who attended multiple attractions are counted once.
     */
    public int countDistinctVisitors() {
        HashSet<Visitor> uniqueVisitors = new HashSet<Visitor>();
        Iterator<String> keyIt = attractions.keySet().iterator();
        while (keyIt.hasNext()) {
            String id = keyIt.next();
            Attraction a = attractions.get(id);
            Iterator<Visitor> visIt = a.getVisitHistoryCopy().iterator();
            while (visIt.hasNext()) {
                uniqueVisitors.add(visIt.next());
            }
        }
        System.out.println("Total distinct visitors across " + parkName + ": " + uniqueVisitors.size());
        return uniqueVisitors.size();
    }

    /**
     * Safely adds to the park-wide served total from multiple concurrent threads.
     */
    public synchronized void recordServedVisitors(int count) {
        if (count <= 0) {
            return;
        }
        int current = this.totalVisitorsServed;
        this.totalVisitorsServed = current + count;
    }

    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }

    public synchronized void resetTotalVisitorsServed() {
        this.totalVisitorsServed = 0;
    }

    /**
     * Runs the given attractions at the same time using a fixed thread pool
     * and waits until all of them have finished.
     */
    public void runAttractionsConcurrently(ArrayList<Attraction> list, int cyclesPerAttraction) {
        if (list == null || list.isEmpty()) {
            System.out.println("No attractions provided to run concurrently.");
            return;
        }
        resetTotalVisitorsServed();

        int poolSize = list.size();
        System.out.println("Starting concurrent run with " + poolSize + " attraction(s)...");
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);

        for (int i = 0; i < list.size(); i++) {
            Attraction a = list.get(i);
            pool.submit(new AttractionTask(a, this, cyclesPerAttraction));
        }

        pool.shutdown();
        try {
            boolean finished = pool.awaitTermination(30, TimeUnit.SECONDS);
            if (!finished) {
                System.out.println("Warning: some attractions did not finish in time.");
            }
        } catch (InterruptedException e) {
            System.out.println("Main thread was interrupted while waiting for attractions.");
            Thread.currentThread().interrupt();
        }

        System.out.println("All concurrent attractions finished. Park-wide total served: " + getTotalVisitorsServed());
    }
}