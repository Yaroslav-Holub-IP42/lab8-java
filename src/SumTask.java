import java.util.concurrent.RecursiveTask;

/** Рекурсивна задача: сума елементів масиву від start (включно) до end (не включно). */
public class SumTask extends RecursiveTask<Long> {
    private static final int THRESHOLD = 20;

    private final int[] array;
    private final int start;
    private final int end;

    public SumTask(int[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        // Менше 20 елементів: рахуємо суму без подальшого поділу
        if (end - start < THRESHOLD) {
            long sum = 0;
            for (int i = start; i < end; i++) {
                sum += array[i];
            }
            return sum;
        }

        int middle = (start + end) / 2;
        SumTask left = new SumTask(array, start, middle);
        SumTask right = new SumTask(array, middle, end);
        left.fork();                       // ліва половина виконується паралельно
        long rightSum = right.compute();   // права половина в поточному потоці
        return left.join() + rightSum;
    }
}
