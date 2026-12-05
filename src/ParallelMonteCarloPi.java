import java.util.Locale;
import java.util.SplittableRandom;

/** Наближене значення числа Пі методом Монте-Карло. Аргумент програми: кількість потоків. */
public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000;
    private static final long SEED = 42;

    public static void main(String[] args) throws InterruptedException {
        int threads = readThreads(args);
        if (threads < 1) {
            System.out.println("Вкажіть один аргумент: кількість потоків (ціле додатне число).");
            return;
        }

        long startTime = System.nanoTime();
        double pi = calculatePi(threads, ITERATIONS);
        double time = (System.nanoTime() - startTime) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.println("THREADS " + threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", time);
    }

    /** Кількість потоків з аргументів програми; 0, якщо аргумент некоректний. */
    private static int readThreads(String[] args) {
        try {
            return args.length == 1 ? Integer.parseInt(args[0]) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Ділить точки порівну між потоками та обчислює Пі за часткою точок, які потрапили в коло. */
    public static double calculatePi(int threadCount, long iterations) throws InterruptedException {
        Thread[] threads = new Thread[threadCount];
        long[] hits = new long[threadCount];   // кожен потік записує лише у свою комірку
        SplittableRandom random = new SplittableRandom(SEED);

        for (int i = 0; i < threadCount; i++) {
            int index = i;
            long points = iterations / threadCount + (i < iterations % threadCount ? 1 : 0);
            SplittableRandom threadRandom = random.split();   // окремий генератор для потоку
            threads[i] = new Thread(() -> hits[index] = countHits(points, threadRandom));
            threads[i].start();
        }

        long total = 0;
        for (int i = 0; i < threadCount; i++) {
            threads[i].join();
            total += hits[i];
        }
        return 4.0 * total / iterations;
    }

    /** Кількість випадкових точок одиничного квадрата, відстань від яких до (0, 0) не більша за 1. */
    private static long countHits(long points, SplittableRandom random) {
        long count = 0;
        for (long i = 0; i < points; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1) {
                count++;
            }
        }
        return count;
    }
}
