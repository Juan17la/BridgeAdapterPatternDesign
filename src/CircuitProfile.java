

public class CircuitProfile {

    private static final int[][] SEGMENTS = {
        { 85,  2200 },
        { 175, 900  },
        { 295, 2500 },
        { 110, 1600 },
        { 305, 2800 },
        { 100, 1700 },
        { 275, 2100 },
        {  92, 1500 },
        { 315, 3200 },
        {  88, 2400 },
        { 338, 5000 }
    };

    private static final int LAP_MS;

    static {
        int total = 0;
        for (int[] seg : SEGMENTS) total += seg[1];
        LAP_MS = total;
    }

    private final long startTime;

    public CircuitProfile() {
        startTime = System.currentTimeMillis();
    }

    public double getTargetSpeed() {
        long elapsed   = (System.currentTimeMillis() - startTime) % LAP_MS;
        long cumulative = 0;
        for (int i = 0; i < SEGMENTS.length; i++) {
            cumulative += SEGMENTS[i][1];
            if (elapsed < cumulative) {
                long segStart    = cumulative - SEGMENTS[i][1];
                double progress  = (double)(elapsed - segStart) / SEGMENTS[i][1];
                int next         = (i + 1) % SEGMENTS.length;
                double current   = SEGMENTS[i][0];
                double nextSpeed = SEGMENTS[next][0];
                return current + (nextSpeed - current) * smoothStep(progress);
            }
        }
        return 200.0;
    }

    public double getLapProgress() {
        long elapsed = (System.currentTimeMillis() - startTime) % LAP_MS;
        return (double) elapsed / LAP_MS;
    }

    public long getLapCount() {
        return (System.currentTimeMillis() - startTime) / LAP_MS;
    }

    private double smoothStep(double t) {
        return t * t * (3 - 2 * t);
    }
}
