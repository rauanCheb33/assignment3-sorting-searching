# Assignment 3 — Sorting and Searching Algorithm Analysis System

## A. Project Overview

This project implements and empirically compares three classical algorithms in Java:

| Category | Algorithm | Purpose |
|---|---|---|
| **A. Basic Sorting** | **Bubble Sort** | Simple in-place sort, used as the *baseline* |
| **B. Advanced Sorting** | **Quick Sort** (randomised pivot) | Fast divide-and-conquer sort |
| **C. Searching** | **Binary Search** (iterative) | Efficient lookup in a sorted array |

The goal of the experiment is to:

1. Verify that all three algorithms work correctly on arrays of various sizes and shapes.
2. Measure their wall-clock execution time with `System.nanoTime()`.
3. Compare the empirical timings against the theoretical Big-O complexity bounds.

The system is organised into four classes following clean OOP design — `Sorter`, `Searcher`, `Experiment`, `Main` — each with a single, well-defined responsibility.

---

## B. Algorithm Descriptions

### 1. Bubble Sort (Basic)

**How it works.** Bubble Sort repeatedly walks through the array, comparing each pair of adjacent elements and swapping them if they are in the wrong order. After the *k*-th pass, the *k* largest elements have "bubbled" to the end of the array. An early-exit flag is used: if a full pass produces no swaps, the array is already sorted and we stop.

**Time complexity**

| Case | Complexity | When it occurs |
|---|---|---|
| Best | **O(n)** | Already sorted (early exit kicks in) |
| Average | **O(n²)** | Random input |
| Worst | **O(n²)** | Reverse-sorted input |

**Space complexity:** O(1) — purely in-place.

---

### 2. Quick Sort (Advanced)

**How it works.** Quick Sort is a divide-and-conquer algorithm:

1. Pick a **pivot** element. *In this implementation the pivot is chosen **randomly** to defend against the worst-case behaviour on already-sorted input.*
2. **Partition** the array (Lomuto scheme): rearrange so that all elements less than or equal to the pivot are on the left, all greater are on the right.
3. **Recursively** sort the two sub-arrays.

**Time complexity**

| Case | Complexity | When it occurs |
|---|---|---|
| Best | **O(n log n)** | Pivot splits the array roughly in half each time |
| Average | **O(n log n)** | Random input with a randomised pivot |
| Worst | **O(n²)** | Pivot is always the smallest/largest element — extremely rare with a randomised pivot |

**Space complexity:** O(log n) on average for the recursion stack.

---

### 3. Binary Search

**How it works.** Binary Search works only on a **sorted** array. It maintains a search window `[low, high]` and on each step inspects the middle element:

- if it equals the target → done;
- if the middle element is greater than the target → discard the right half;
- if it is smaller → discard the left half.

Each step halves the size of the search window, which gives the logarithmic running time.

**Time complexity**

| Case | Complexity |
|---|---|
| Best | O(1) |
| Average / Worst | **O(log n)** |

**Space complexity:** O(1) (iterative version).

---

## C. Experimental Results

All times are reported in **nanoseconds** (1 ms = 1 000 000 ns) and were measured with `System.nanoTime()` on a fresh JVM. *Numbers in your run will differ slightly because of JIT warm-up, OS scheduling, and CPU frequency scaling — but the orders of magnitude and ratios are consistent.*

### Sorting — random vs already-sorted input

| Size (n) | Bubble — random | Bubble — sorted | Quick — random | Quick — sorted |
|---:|---:|---:|---:|---:|
| 10        | 13 848         | 979            | 3 346          | 1 502         |
| 100       | 46 095         | 1 332          | 38 302         | 5 117         |
| 1 000     | 3 962 548      | 14 887         | 90 245         | 260 057       |
| 10 000    | **268 064 643** | 31 993        | 888 456        | 361 003       |

### Binary Search

| Size (n) | Hit (target present) | Miss (target absent) |
|---:|---:|---:|
| 10     | 1 201 | 325 |
| 100    | 1 172 | 383 |
| 1 000  | 2 278 | 748 |
| 10 000 | 1 690 | 573 |

### Key observations

- **Bubble Sort vs Quick Sort on random data, n = 10 000:** Bubble Sort takes ~268 ms, Quick Sort ~0.9 ms. **Quick Sort is roughly 300× faster.**
- **Bubble Sort, sorted vs random, n = 10 000:** ~32 µs vs ~268 ms — about **8 000× faster** on already-sorted input thanks to the early-exit optimisation. This empirically confirms the O(n) best case.
- **Bubble Sort, n × 10:** going from n = 1 000 to n = 10 000, the time on random input grows roughly **70×** (3.96 ms → 268 ms). The theoretical ratio for O(n²) is 100×; the somewhat smaller observed ratio is normal — JIT compilation amortises across calls and cache effects favour larger contiguous arrays.
- **Quick Sort, n × 10:** times grow roughly **10×** (90 µs → 888 µs), matching the n log n / n log n ≈ 13 ratio expected for O(n log n).
- **Binary Search:** stays in the 0.5–3 µs range across **all** sizes from 10 to 10 000. n grew 1 000×, time barely moved — exactly what O(log n) predicts.

---

## D. Screenshots

- Screenshots are in docs/screenshots

A textual reference of one run is saved in `docs/sample_output.txt`.

---

## E. Reflection

### Analysis questions (required by the assignment)

**1. Which sorting algorithm performed faster? Why?**
Quick Sort was dramatically faster on every random input and at every size. The reason is purely complexity-driven: Bubble Sort makes ~n²/2 comparisons regardless of cleverness, while Quick Sort makes ~n log n by halving the problem at each recursive step. At n = 10 000 this is the difference between ~50 million and ~130 thousand comparisons — about 300× in practice on this run.

**2. How does performance change with input size?**
Bubble Sort exhibits clear quadratic growth: increasing n by 10× makes it about 100× slower on random input. Quick Sort grows almost linearly in n, with a small extra log-factor visible only over very large size jumps. Binary Search is essentially flat — going from n = 10 to n = 10 000 added only a fraction of a microsecond.

**3. How does sorted vs unsorted data affect performance?**
This is where the algorithms differ most. Bubble Sort with the early-exit flag becomes O(n) on already-sorted input — at n = 10 000 it was ~32 µs vs 268 ms on random data, an 8 000× speed-up. Quick Sort with a *randomised* pivot is unaffected: O(n log n) regardless of the input order. (A naive Quick Sort that always picks the first or last element as the pivot would degrade to O(n²) on a sorted array — randomisation is what protects us.) Binary Search **requires** a sorted array, so the question only makes sense for the sorting algorithms.

**4. Do the results match the expected Big-O complexity?**
Yes, very closely. Bubble Sort scales quadratically (~70–100× per 10× growth in n), Quick Sort scales near-linearly with a small log factor, and Binary Search is essentially constant on this range. The small noise in absolute numbers comes from JIT warm-up and OS scheduling, but the *trends* match theory.

**5. Which searching algorithm is more efficient? Why?**
Binary Search at O(log n) is asymptotically far better than Linear Search at O(n). For an array of one million elements, Binary Search needs at most 20 comparisons; Linear Search may need a million. The trade-off is that Binary Search requires the array to be sorted first.

**6. Why does Binary Search require a sorted array?**
The whole algorithm depends on being able to discard half of the search window after a single comparison. That is only safe if the array is monotonic: when we see that the middle element is larger than the target, we can confidently say the target is not in the right half. On an unsorted array this guarantee does not hold — the target could be anywhere, and discarding any half would be incorrect.

### What I learned and challenges faced

The empirical numbers made the asymptotic analysis very tangible. On paper "n² vs n log n" is just notation, but seeing Bubble Sort spend 268 milliseconds on the same 10 000-element array that Quick Sort handles in 0.9 milliseconds makes the difference impossible to forget. The most surprising result was how dramatic the early-exit optimisation is: a single boolean flag turns Bubble Sort from a quadratic algorithm into a linear one on already-sorted input.

The main pitfalls I had to watch out for:

- **Worst-case Quick Sort on sorted input.** A first/last-element pivot makes Quick Sort O(n²) on already-sorted data. Switching to a *randomised* pivot fixed this and is now the version in the project.
- **Mutating shared arrays.** The first version of `measureSortTime` was running the second algorithm on an array that had already been sorted by the first. I now make a defensive `clone()` inside the experiment harness so every measurement starts from the same input.
- **JIT warm-up.** The very first measurement is always slower because the JVM has not compiled the hot methods yet. The ratios across sizes are still informative, but absolute single-shot numbers are noisy — a more rigorous benchmark would average many runs and discard the first few.

---

## Project structure

```
assignment3-sorting-searching/
├── src/
│   ├── Sorter.java       // Bubble Sort + Quick Sort + array utilities
│   ├── Searcher.java     // Binary Search
│   ├── Experiment.java   // Performance measurement harness
│   └── Main.java         // Entry point — demo + experiments
├── docs/
│   ├── screenshots/      // Screenshots
│   └── sample_output.txt // Reference console output from one run
├── README.md
└── .gitignore
```

## How to run

```bash
cd src
javac *.java
java Main
```

Requires JDK 8 or newer.
