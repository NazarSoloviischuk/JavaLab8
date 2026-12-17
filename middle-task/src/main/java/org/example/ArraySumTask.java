package org.example;

import java.util.concurrent.RecursiveTask;

public class ArraySumTask extends RecursiveTask<Long> {

    public static final int THRESHOLD = 20;

    private final int[] array;
    private final int from;
    private final int to;

    public ArraySumTask(int[] array, int from, int to) {
        this.array = array;
        this.from = from;
        this.to = to;
    }

    @Override
    protected Long compute() {
        int length = to - from;

        // якщо в підмасиві менше 20 елементів - рахуємо суму звичайним циклом
        if (length < THRESHOLD) {
            long sum = 0;
            for (int i = from; i < to; i++) {
                sum += array[i];
            }
            return sum;
        }

        // інакше ділимо підмасив на дві половини
        int middle = from + length / 2;
        ArraySumTask left = new ArraySumTask(array, from, middle);
        ArraySumTask right = new ArraySumTask(array, middle, to);

        left.fork();                      // ліва половина виконується в іншому потоці
        long rightSum = right.compute();  // праву рахуємо в поточному потоці
        long leftSum = left.join();       // чекаємо результат лівої половини

        return leftSum + rightSum;
    }
}