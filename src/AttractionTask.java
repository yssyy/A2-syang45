package src;

/**
 * Runnable task that runs an attraction for a set number of cycles
 * and reports served visitors back to the ThemePark.
 *
 * @author Shiyuan Yang
 */
public class AttractionTask implements Runnable {
    private Attraction attraction;
    private ThemePark park;
    private int cyclesToRun;

    /**
     * Creates a concurrent task for one attraction.
     *
     * @param attraction  the attraction to run
     * @param park        the theme park tracking the shared total
     * @param cyclesToRun how many cycles to execute
     */
    public AttractionTask(Attraction attraction, ThemePark park, int cyclesToRun) {
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction cannot be null.");
        }
        if (park == null) {
            throw new IllegalArgumentException("ThemePark cannot be null.");
        }
        if (cyclesToRun <= 0) {
            throw new IllegalArgumentException("Cycles to run must be positive.");
        }
        this.attraction = attraction;
        this.park = park;
        this.cyclesToRun = cyclesToRun;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[" + threadName + "] Starting " + attraction.getName() + " for " + cyclesToRun + " cycle(s).");

        for (int i = 0; i < cyclesToRun; i++) {
            int served = attraction.runOneCycle();
            if (served > 0) {
                park.recordServedVisitors(served);
            }
            // Short pause so concurrent threads clearly overlap
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                System.out.println("[" + threadName + "] Interrupted while running " + attraction.getName());
                Thread.currentThread().interrupt();
                return;
            }
        }

        System.out.println("[" + threadName + "] Finished running " + attraction.getName() + ".");
    }
}