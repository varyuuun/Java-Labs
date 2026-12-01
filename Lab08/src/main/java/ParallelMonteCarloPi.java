
import java.util.Locale;
import java.util.SplittableRandom;

public class ParallelMonteCarloPi {

    private static final long ITERATIONS = 1_000_000_000L;
    private static final long RANDOM_SEED = 123456789L;

    private static boolean isPositiveInteger(String value) {

        if (value == null || value.isEmpty()) {
            return false;
        } else if (value.charAt(0) == '0') {
            return false;
        }

        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return false;
            }
        }

        if (value.length() > 10) {
            return false;
        } else if (value.length() == 10
                && value.compareTo("2147483647") > 0) {
            return false;
        }

        return true;
    }

    private static long countPointsInsideCircle(
            long iterations, long seed) {

        SplittableRandom random = new SplittableRandom(seed);
        long pointsInside = 0;

        for (long i = 0; i < iterations; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();

            if (x * x + y * y <= 1.0) {
                pointsInside++;
            }
        }

        return pointsInside;
    }

    public static void main(String[] args) throws InterruptedException {

        if (args.length != 1) {
            System.out.println(
                    "Usage: ParallelMonteCarloPi <number of threads>"
            );
            return;
        } else if (!isPositiveInteger(args[0])) {
            System.out.println(
                    "Number of threads must be a positive integer."
            );
            return;
        }

        int threadCount = Integer.parseInt(args[0]);

        long[] results = new long[threadCount];
        Thread[] threads = new Thread[threadCount];

        long iterationsPerThread = ITERATIONS / threadCount;
        long remainder = ITERATIONS % threadCount;

        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;

            final long threadIterations = iterationsPerThread + (i < remainder ? 1 : 0);
            final long seed = RANDOM_SEED + i * 1_000_003L;

            threads[i] = new Thread(() -> {
                results[threadIndex] = countPointsInsideCircle(threadIterations, seed);
            });
        }

        long startTime = System.nanoTime();

        for (int i = 0; i < threadCount; i++) {
            threads[i].start();
        }

        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
        }

        long endTime = System.nanoTime();

        long totalPointsInside = 0;

        for (int i = 0; i < threadCount; i++) {
            totalPointsInside += results[i];
        }

        double pi = 4.0 * totalPointsInside / ITERATIONS;
        double timeMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.println("THREADS " + threadCount);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", timeMs);
    }
}
