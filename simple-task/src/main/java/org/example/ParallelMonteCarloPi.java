package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {

    public static final long ITERATIONS = 1_000_000_000L;
    public static final long SEED = 42;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Використання: java ParallelMonteCarloPi <кількість потоків>");
            return;
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Кількість потоків має бути цілим числом");
            return;
        }
        if (threads < 1) {
            System.out.println("Кількість потоків має бути більшою за 0");
            return;
        }

        long start = System.nanoTime();
        double pi = computePi(threads, ITERATIONS);
        double timeMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.printf(Locale.US, "THREADS %d%n", threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", timeMs);
    }

    public static double computePi(int threads, long iterations) throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Long>> results = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                // ділимо точки порівну, остача дістається першим потокам
                long points = iterations / threads + (i < iterations % threads ? 1 : 0);
                long seed = SEED + i;
                results.add(executor.submit(() -> countPointsInCircle(points, seed)));
            }

            long inside = 0;
            for (Future<Long> result : results) {
                inside += result.get();
            }
            return 4.0 * inside / iterations;
        } finally {
            executor.shutdown();
        }
    }

    private static long countPointsInCircle(long points, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        long inside = 0;
        for (long i = 0; i < points; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }
        return inside;
    }
}