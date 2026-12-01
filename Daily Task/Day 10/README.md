
# Day 10 - Memory Management

## Objective
Understand Java memory management and demonstrate
common memory errors and memory-related pitfalls.

## Concepts Covered
- Stack vs Heap
- Stack frames and heap objects
- Garbage collection
- Object reachability
- Young and old generation
- Minor and major GC
- StackOverflowError
- OutOfMemoryError
- String vs StringBuilder
- Integer cache
- JVM GC logging

## Experiments
1. StackOverflowError using different -Xss values
2. OutOfMemoryError using -Xmx64m
3. String concatenation benchmark
4. Garbage collection logging using -Xlog:gc
5. Integer cache and == comparison

## Project Files
- StackOverflowDemo.java
- OutOfMemoryDemo.java
- StringBenchmark.java
- GCDemo.java
- IntegerCacheDemo.java

## Results
See results/memory-lab-results.md

## Project Review
See review/project-review.md
