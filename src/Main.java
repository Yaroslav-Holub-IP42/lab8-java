import java.util.Random;
import java.util.concurrent.ForkJoinPool;

/** Сума елементів масиву з 1 000 000 випадкових чисел за допомогою ForkJoin. */
public class Main {
    private static final int SIZE = 1_000_000;
    private static final int MAX_VALUE = 100;

    public static void main(String[] args) {
        int[] array = new int[SIZE];
        Random random = new Random();
        for (int i = 0; i < array.length; i++) {
            array[i] = random.nextInt(MAX_VALUE + 1);   // від 0 до 100 включно
        }

        long sum = ForkJoinPool.commonPool().invoke(new SumTask(array, 0, array.length));

        System.out.println("Кількість елементів: " + array.length);
        System.out.println("Сума елементів: " + sum);
    }
}
