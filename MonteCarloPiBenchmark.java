import java.util.Arrays;
import java.util.Locale;

public class MonteCarloPiBenchmark {

    private static final long SEED = 42L;
    private static final long ITERATIONS = 1_000_000_000L;
    private static final int REPEATS = 3;

    private static void testAccuracy() throws Exception {
        long[] iterationCounts = {
                1_000L,
                10_000L,
                100_000L,
                1_000_000L,
                10_000_000L,
                100_000_000L,
                1_000_000_000L
        };

        int threads = 4;

        System.out.println("Experiment 1: Accuracy");
        System.out.println("Seed: " + SEED);
        System.out.println("Threads: " + threads);

        System.out.printf(
                "%-18s %-14s %-14s%n",
                "Iterations", "PI", "Absolute error"
        );

        for (long iterations : iterationCounts) {
            long inside = ParallelMonteCarloPi.countInsideParallel(
                    iterations, threads, SEED
            );

            double pi = ParallelMonteCarloPi.estimatePi(
                    inside, iterations
            );

            double error = Math.abs(pi - Math.PI);

            System.out.printf(
                    Locale.US,
                    "%-18s %-14.9f %-14.9f%n",
                    String.format(Locale.US, "%,d", iterations),
                    pi,
                    error
            );
        }
    }

    private static void testReproducibility() throws Exception {
        int[] threadCounts = {1, 2, 3, 4, 8, 16};

        System.out.println();
        System.out.println("Experiment 2: Reproducibility");
        System.out.println("Seed: " + SEED);
        System.out.printf(Locale.US, "Iterations: %,d%n", ITERATIONS);

        System.out.printf(
                "%-10s %-18s %-14s%n",
                "Threads", "Points inside", "PI"
        );

        for (int threads : threadCounts) {
            long inside = ParallelMonteCarloPi.countInsideParallel(
                    ITERATIONS, threads, SEED
            );

            double pi = ParallelMonteCarloPi.estimatePi(
                    inside, ITERATIONS
            );

            System.out.printf(
                    Locale.US,
                    "%-10d %-18s %-14.9f%n",
                    threads,
                    String.format(Locale.US, "%,d", inside),
                    pi
            );
        }
    }

    private static void testPerformance() throws Exception {
        int[] threadCounts = {1, 2, 4, 8, 16};

        System.out.println();
        System.out.println("Experiment 3: Performance");
        System.out.printf(Locale.US, "Iterations: %,d%n", ITERATIONS);
        System.out.println("Runs per configuration: " + REPEATS);

        for (int threads : threadCounts) {
            ParallelMonteCarloPi.countInsideParallel(
                    50_000_000L, threads, SEED
            );
        }

        System.out.printf(
                "%-9s %11s %11s %11s %11s %10s%n",
                "Threads", "Run 1 (ms)", "Run 2 (ms)",
                "Run 3 (ms)", "Median (ms)", "Speedup"
        );

        double baseline = 0.0;

        for (int threads : threadCounts) {
            double[] times = new double[REPEATS];

            for (int run = 0; run < REPEATS; run++) {
                long start = System.nanoTime();

                ParallelMonteCarloPi.countInsideParallel(
                        ITERATIONS, threads, SEED
                );

                times[run] =
                        (System.nanoTime() - start) / 1_000_000.0;
            }

            double[] sorted = times.clone();
            Arrays.sort(sorted);
            double median = sorted[REPEATS / 2];

            if (threads == 1) {
                baseline = median;
            }

            double speedup = baseline / median;

            System.out.printf(
                    Locale.US,
                    "%-9d %11.2f %11.2f %11.2f %11.2f %9.2fx%n",
                    threads,
                    times[0],
                    times[1],
                    times[2],
                    median,
                    speedup
            );
        }
    }

    public static void main(String[] args) throws Exception {
        testAccuracy();
        testReproducibility();
        testPerformance();
    }
}
