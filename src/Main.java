import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

public class Main {

    private static final AtomicReference<int[]> globalMin =
            new AtomicReference<>(new int[]{Integer.MAX_VALUE, -1});

    static class MinThread extends Thread {
        private final int[] array;
        private final int start;
        private final int end;

        MinThread(int[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            int localMin = Integer.MAX_VALUE;
            int localIndex = -1;

            for (int i = start; i < end; i++) {
                if (array[i] < localMin) {
                    localMin = array[i];
                    localIndex = i;
                }
            }

            updateGlobalMin(localMin, localIndex);
        }
    }

    private static synchronized void updateGlobalMin(int value, int index) {
        int[] current = globalMin.get();
        if (value < current[0]) {
            globalMin.set(new int[]{value, index});
        }
    }

    private static int[] generateArray(int size) {
        Random rnd = new Random();
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = rnd.nextInt(1_000_000) + 1_000_000;
        }
        int randomIndex = rnd.nextInt(size);
        arr[randomIndex] = -(rnd.nextInt(1_000_000) + 1);
        return arr;
    }

    public static void main(String[] args) throws InterruptedException {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Введіть кількість потоків: ");
        int parts = scanner.nextInt();

        int[] array = generateArray(100_000_000);

        Thread[] threads = new Thread[parts];
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < parts; i++) {
            int start = (i * array.length) / parts;
            int end = ((i + 1) * array.length) / parts;
            threads[i] = new MinThread(array, start, end);
            threads[i].start();
        }

        for (int i = 0; i < parts; i++) {
            threads[i].join();
        }

        long elapsed = System.currentTimeMillis() - startTime;

        int[] result = globalMin.get();
        System.out.printf("Потоків: %d, час виконання: %d мс%n", parts, elapsed);
        System.out.printf("Мінімальне значення: %d, Індекс: %d%n", result[0], result[1]);
    }
}