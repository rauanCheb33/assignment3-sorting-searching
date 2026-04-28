
public class Main {

    public static void main(String[] args) {
        Sorter      sorter      = new Sorter();
        Searcher    searcher    = new Searcher();
        Experiment  experiment  = new Experiment();

        System.out.println("========== DEMO: small array (size = 10) ==========");
        int[] demo = sorter.generateRandomArray(10);

        System.out.print("Original array:        ");
        sorter.printArray(demo);

        // Bubble sort on a copy
        int[] demoBubble = demo.clone();
        sorter.basicSort(demoBubble);
        System.out.print("After Bubble Sort:     ");
        sorter.printArray(demoBubble);

        // Quick sort on a copy
        int[] demoQuick = demo.clone();
        sorter.advancedSort(demoQuick);
        System.out.print("After Quick  Sort:     ");
        sorter.printArray(demoQuick);

        // Binary search on the sorted array
        int target = demoQuick[demoQuick.length / 2];
        int idx = searcher.search(demoQuick, target);
        System.out.println("Binary Search target = " + target + " -> index " + idx);

        int missing = -42;
        int idxMissing = searcher.search(demoQuick, missing);
        System.out.println("Binary Search target = " + missing + " -> index " + idxMissing
                + "  (-1 means not found)");
        System.out.println();


        System.out.println("========== Individual timings ==========");
        runOneShot(sorter, experiment,   10, "Small  ");
        runOneShot(sorter, experiment,  100, "Medium ");
        runOneShot(sorter, experiment, 1000, "Large  ");
        System.out.println();


        experiment.runAllExperiments();
    }


    private static void runOneShot(Sorter sorter, Experiment experiment,
                                   int size, String label) {
        int[] arr = sorter.generateRandomArray(size);

        long bubble = experiment.measureSortTime(arr, "basic");
        long quick  = experiment.measureSortTime(arr, "advanced");

        // Prepare a sorted copy for binary search.
        int[] sorted = arr.clone();
        sorter.advancedSort(sorted);
        int target = sorted[size / 2];
        long binary = experiment.measureSearchTime(sorted, target);

        System.out.printf("%s (n=%5d) | Bubble: %10d ns | Quick: %10d ns | Binary: %8d ns%n",
                label, size, bubble, quick, binary);
    }
}
