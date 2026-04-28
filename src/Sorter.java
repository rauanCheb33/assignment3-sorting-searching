import java.util.Random;

public class Sorter {

    private final Random random = new Random();


    public void basicSort(int[] arr) {
        if (arr == null || arr.length < 2) return;

        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;


            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                    swapped = true;
                }
            }

            if (!swapped) break;
        }
    }

    public void advancedSort(int[] arr) {
        if (arr == null || arr.length < 2) return;
        quickSort(arr, 0, arr.length - 1);
    }

    private void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSort(arr, low, pivotIndex - 1);
            quickSort(arr, pivotIndex + 1, high);
        }
    }

    private int partition(int[] arr, int low, int high) {
        // Randomise pivot to defend against adversarial / sorted input.
        int randomIdx = low + random.nextInt(high - low + 1);
        swap(arr, randomIdx, high);

        int pivot = arr[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private void swap(int[] arr, int i, int j) {
        if (i == j) return;
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    public void printArray(int[] arr) {
        if (arr == null) {
            System.out.println("null");
            return;
        }

        StringBuilder sb = new StringBuilder("[");
        int limit = Math.min(arr.length, 30);
        for (int i = 0; i < limit; i++) {
            sb.append(arr[i]);
            if (i < limit - 1) sb.append(", ");
        }
        if (arr.length > limit) {
            sb.append(", ... (").append(arr.length - limit).append(" more)");
        }
        sb.append("]");
        System.out.println(sb.toString());
    }


    public int[] generateRandomArray(int size) {
        if (size < 0) throw new IllegalArgumentException("size must be >= 0");
        int[] arr = new int[size];
        int bound = Math.max(10, size * 10);
        for (int i = 0; i < size; i++) {
            arr[i] = random.nextInt(bound);
        }
        return arr;
    }

    public int[] generateSortedArray(int size) {
        if (size < 0) throw new IllegalArgumentException("size must be >= 0");
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) arr[i] = i;
        return arr;
    }
}
