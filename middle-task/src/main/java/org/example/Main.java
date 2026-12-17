package org.example;

import java.util.Random;
import java.util.concurrent.ForkJoinPool;

public class Main {

    private static final int SIZE = 1_000_000;

    public static void main(String[] args) {
        int[] array = new int[SIZE];
        Random random = new Random();
        for (int i = 0; i < SIZE; i++) {
            array[i] = random.nextInt(101); // від 0 до 100 включно
        }

        ForkJoinPool pool = ForkJoinPool.commonPool();

        long start = System.nanoTime();
        long forkJoinSum = pool.invoke(new ArraySumTask(array, 0, array.length));
        double forkJoinTime = (System.nanoTime() - start) / 1_000_000.0;

        // перевірка: та сама сума звичайним циклом
        start = System.nanoTime();
        long loopSum = 0;
        for (int value : array) {
            loopSum += value;
        }
        double loopTime = (System.nanoTime() - start) / 1_000_000.0;

        System.out.println("Розмір масиву: " + SIZE);
        System.out.println("Потоків у ForkJoinPool: " + pool.getParallelism());
        System.out.println("Поріг поділу: менше " + ArraySumTask.THRESHOLD + " елементів");
        System.out.printf("Сума (ForkJoin): %d, час: %.2f мс%n", forkJoinSum, forkJoinTime);
        System.out.printf("Сума (цикл):     %d, час: %.2f мс%n", loopSum, loopTime);
        System.out.println("Суми збігаються: " + (forkJoinSum == loopSum ? "так" : "ні"));
        System.out.printf("Середнє значення елемента: %.3f%n", (double) forkJoinSum / SIZE);
    }
}