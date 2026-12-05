import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {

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
}
