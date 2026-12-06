import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {

    private static final long ITERATIONS = 1_000_000_000L;
    private static final long SEED = 42L;
    private static final long BLOCK_SIZE = 100_000L;

    static long countInside(long iterations, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        long inside = 0;

        for (long i = 0; i < iterations; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();

            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }

        return inside;
    }

    static double estimatePi(long inside, long iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException(
                    "Iterations must be positive"
            );
        }

        return 4.0 * inside / iterations;
    }

    static long countInsideParallel(
            long iterations, int threads, long seed
    ) throws InterruptedException, ExecutionException {

        if (iterations <= 0) {
            throw new IllegalArgumentException(
                    "Iterations must be positive"
            );
        }

        if (threads <= 0) {
            throw new IllegalArgumentException(
                    "Number of threads must be positive"
            );
        }

        long blockCount = (iterations - 1) / BLOCK_SIZE + 1;

        ExecutorService executor =
                Executors.newFixedThreadPool(threads);

        List<Future<Long>> results = new ArrayList<>();

        try {
            for (int t = 0; t < threads; t++) {
                final int worker = t;

                results.add(executor.submit(() -> {
                    long inside = 0;

                    for (long block = worker;
                         block < blockCount;
                         block += threads) {

                        long start = block * BLOCK_SIZE;
                        long size = Math.min(
                                BLOCK_SIZE, iterations - start
                        );

                        long blockSeed =
                                new SplittableRandom(seed + block)
                                        .nextLong();

                        inside += countInside(size, blockSeed);
                    }

                    return inside;
                }));
            }

            long totalInside = 0;

            for (Future<Long> result : results) {
                totalInside += result.get();
            }

            return totalInside;
        } finally {
            executor.shutdownNow();
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println(
                    "Usage: java ParallelMonteCarloPi <threads>"
            );
            System.exit(1);
            return;
        }

        int threads;

        try {
            threads = Integer.parseInt(args[0]);

            if (threads <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println(
                    "Number of threads must be a positive integer"
            );
            System.exit(1);
            return;
        }

        try {
            long startTime = System.nanoTime();

            long inside = countInsideParallel(
                    ITERATIONS, threads, SEED
            );

            double pi = estimatePi(inside, ITERATIONS);

            double time =
                    (System.nanoTime() - startTime) / 1_000_000.0;

            System.out.printf(Locale.US, "PI is %.5f%n", pi);
            System.out.printf(Locale.US, "THREADS %d%n", threads);
            System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
            System.out.printf(Locale.US, "TIME %.2fms%n", time);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Calculation interrupted");
            System.exit(1);
        } catch (ExecutionException e) {
            System.err.println("Calculation failed: " + e.getCause());
            System.exit(1);
        }
    }
}
