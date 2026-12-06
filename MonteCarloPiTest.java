import java.util.SplittableRandom;

public class MonteCarloPiTest {

    private static int passed = 0;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) throws Exception {
        long seed = 42L;
        long iterations = 1_000_000L;

        check(
                ParallelMonteCarloPi.estimatePi(785, 1000) == 3.14,
                "PI calculation"
        );

        check(
                ParallelMonteCarloPi.estimatePi(0, 1000) == 0.0,
                "No points inside"
        );

        check(
                ParallelMonteCarloPi.estimatePi(1000, 1000) == 4.0,
                "All points inside"
        );

        long inside = ParallelMonteCarloPi.countInside(
                iterations, seed
        );

        check(
                inside >= 0 && inside <= iterations,
                "Valid point count"
        );

        check(
                inside == ParallelMonteCarloPi.countInside(iterations, seed),
                "Reproducible random sequence"
        );

        double pi = ParallelMonteCarloPi.estimatePi(inside, iterations);

        check(
                Math.abs(pi - Math.PI) < 0.01,
                "PI approximation accuracy"
        );

        long result = ParallelMonteCarloPi.countInsideParallel(
                iterations, 1, seed
        );

        for (int threads : new int[]{2, 3, 4, 8}) {
            check(
                    result == ParallelMonteCarloPi.countInsideParallel(
                            iterations, threads, seed
                    ),
                    "Same result with " + threads + " threads"
            );
        }

        long firstSeed = new SplittableRandom(seed).nextLong();
        long secondSeed = new SplittableRandom(seed + 1).nextLong();

        long expected = ParallelMonteCarloPi.countInside(
                100_000L, firstSeed
        ) + ParallelMonteCarloPi.countInside(123L, secondSeed);

        check(
                expected == ParallelMonteCarloPi.countInsideParallel(
                        100_123L, 3, seed
                ),
                "Incomplete final block"
        );

        try {
            ParallelMonteCarloPi.countInsideParallel(0, 4, seed);
            throw new AssertionError("Zero iterations accepted");
        } catch (IllegalArgumentException e) {
            check(true, "Reject zero iterations");
        }

        try {
            ParallelMonteCarloPi.countInsideParallel(iterations, 0, seed);
            throw new AssertionError("Zero threads accepted");
        } catch (IllegalArgumentException e) {
            check(true, "Reject zero threads");
        }

        System.out.println();
        System.out.println("All " + passed + " tests passed.");
    }
}
