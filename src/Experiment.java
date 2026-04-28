
public class Experiment {

    private final Sorter sorter = new Sorter();
    private final Searcher searcher = new Searcher();


    private static final int[] SIZES = {10, 100, 1_000, 10_000};


    public long measureSortTime(int[] arr, String type) {
        if (arr == null) throw new IllegalArgumentException("arr must not be null");
        if (type == null) throw new IllegalArgumentException("type must not be null");

        int[] copy = arr.clone();

        long start = System.nanoTime();
        switch (type.toLowerCase()) {
            case "basic":
                sorter.basicSort(copy);
                break;
            case "advanced":
                sorter.advancedSort(copy);
                break;
            default:
                throw new IllegalArgumentException(
                        "Unknown sort type: " + type + " (expected 'basic' or 'advanced')");
        }
        long end = System.nanoTime();
        return end - start;
    }


    public long measureSearchTime(int[] arr, int target) {
        if (arr == null) throw new IllegalArgumentException("arr must not be null");

        long start = System.nanoTime();
        int idx = searcher.search(arr, target);
        long end = System.nanoTime();

        // Touch the result so the JIT cannot eliminate the call entirely.
        if (idx == Integer.MIN_VALUE) System.out.println("unreachable");
        return end - start;
    }


    public void runAllExperiments() {
        System.out.println("=========================================================");
        System.out.println("           ALGORITHM PERFORMANCE EXPERIMENTS             ");
        System.out.println("=========================================================");

        printHeader();

        for (int size : SIZES) {
            int[] randomArr = sorter.generateRandomArray(size);
            int[] sortedArr = sorter.generateSortedArray(size);

            // ----- Bubble Sort -----
            long bubbleRandom = measureSortTime(randomArr, "basic");
            long bubbleSorted = measureSortTime(sortedArr, "basic");

            // ----- Quick Sort -----
            long quickRandom = measureSortTime(randomArr, "advanced");
            long quickSorted = measureSortTime(sortedArr, "advanced");

            // ----- Binary Search -----
            // Always search on a sorted array (binary search precondition).
            int targetExisting = sortedArr[size / 2];        // guaranteed to be present
            int targetMissing  = -1;                         // guaranteed to be missing
            long binaryHit  = measureSearchTime(sortedArr, targetExisting);
            long binaryMiss = measureSearchTime(sortedArr, targetMissing);

            printRow(size, bubbleRandom, bubbleSorted, quickRandom, quickSorted,
                     binaryHit, binaryMiss);
        }

        System.out.println("=========================================================");
        System.out.println("All times are reported in nanoseconds (1 ms = 1 000 000 ns).");
        System.out.println();
    }


    private void printHeader() {
        System.out.printf("%-8s | %-14s | %-14s | %-14s | %-14s | %-12s | %-12s%n",
                "Size", "Bubble(rand)", "Bubble(sort)", "Quick(rand)", "Quick(sort)",
                "Bin(hit)", "Bin(miss)");
        System.out.println("---------+----------------+----------------+----------------"
                + "+----------------+--------------+--------------");
    }

    private void printRow(int size,
                          long bubbleRandom, long bubbleSorted,
                          long quickRandom,  long quickSorted,
                          long binaryHit,    long binaryMiss) {
        System.out.printf("%-8d | %-14d | %-14d | %-14d | %-14d | %-12d | %-12d%n",
                size, bubbleRandom, bubbleSorted, quickRandom, quickSorted,
                binaryHit, binaryMiss);
    }
}
