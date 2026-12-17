package org.example;

import java.util.Locale;

public class PiExperiment {

    public static void main(String[] args) throws Exception {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Логічних процесорів: " + cores);

        // Розігрів JVM, щоб перший замір не був повільнішим через JIT-компіляцію
        ParallelMonteCarloPi.computePi(cores, 50_000_000L);

        System.out.println("\n=== Вплив кількості точок (потоків: " + cores + ") ===");
        System.out.printf(Locale.US, "%15s %12s %12s %10s%n", "ITERATIONS", "PI", "ПОХИБКА", "TIME, ms");
        for (long n = 1_000L; n <= ParallelMonteCarloPi.ITERATIONS; n *= 10) {
            long start = System.nanoTime();
            double pi = ParallelMonteCarloPi.computePi(cores, n);
            double time = (System.nanoTime() - start) / 1_000_000.0;
            System.out.printf(Locale.US, "%,15d %12.7f %12.7f %10.2f%n", n, pi, Math.abs(pi - Math.PI), time);
        }

        System.out.println("\n=== Вплив кількості потоків (ITERATIONS 1,000,000,000) ===");
        System.out.printf(Locale.US, "%8s %12s %10s %10s%n", "THREADS", "PI", "TIME, ms", "ПРИСКОР.");
        double baseTime = 0;
        for (int threads : new int[]{1, 2, 4, 8, 16, 32}) {
            long start = System.nanoTime();
            double pi = ParallelMonteCarloPi.computePi(threads, ParallelMonteCarloPi.ITERATIONS);
            double time = (System.nanoTime() - start) / 1_000_000.0;
            if (threads == 1) {
                baseTime = time;
            }
            System.out.printf(Locale.US, "%8d %12.7f %10.2f %9.2fx%n", threads, pi, time, baseTime / time);
        }
    }
}