# Day 16 – Concurrency Essentials

## Objective
To understand Java concurrency and asynchronous programming using Threads, ExecutorService, Callable, Future and CompletableFuture.

## Concepts Covered
- Threads vs ExecutorService
- Runnable vs Callable
- Future and blocking get()
- CompletableFuture and supplyAsync()
- thenApply() and thenCombine()
- allOf() and exceptionally()
- Asynchronous execution and exception handling

## Mini Project – Price Aggregator

Implemented a price comparison application that simulates fetching prices from three suppliers.

### Implementation Stages
1. Sequential execution – fetches supplier prices one after another.
2. ExecutorService + Callable – executes supplier requests concurrently and retrieves results using Future.
3. CompletableFuture – fetches prices asynchronously, waits for all tasks, and handles supplier failure using exceptionally().

### Additional Features
- GST calculation using thenApply()
- Delivery charge combination using thenCombine()
- Multiple task coordination using allOf()
- Failure recovery with a fallback price

## Technologies Used
- Java 17
- ExecutorService
- Callable and Future
- CompletableFuture

## Learning Outcome
Understood how concurrent and asynchronous execution can reduce waiting time for independent I/O operations and how to handle failures without interrupting the entire workflow.