import java.util.SplittableRandom;

public class ParallelMonteCarloPi {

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
}
