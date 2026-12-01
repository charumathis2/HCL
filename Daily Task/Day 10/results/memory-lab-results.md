
# Day 10 - Memory Management Lab Results

## Experiment 1: StackOverflowError

| Stack Size | Recursion Depth |
|---|---|
| -Xss256k | Enter your output |
| -Xss512k | Enter your output |

Observation:
A larger stack size generally allows deeper recursion.

## Experiment 2: OutOfMemoryError

| Configuration | Result |
|---|---|
| -Xmx64m | Enter allocated MB from output |

Observation:
The application runs out of heap memory because the
list retains references to allocated byte arrays.

## Experiment 3: String vs StringBuilder

| Operation | Execution Time |
|---|---|
| String += | Enter your output |
| StringBuilder | Enter your output |

Observation:
StringBuilder generally performs better for repeated
string concatenation.

## Experiment 4: Garbage Collection

Command: java -Xlog:gc -cp out GCDemo

Result: GC experiment completed.

Observation:
The JVM provides garbage collection logs when GC
events occur.

## Experiment 5: Integer Cache

| Comparison | Result |
|---|---|
| Integer 127 using == | true |
| Integer 127 using equals() | true |
| Integer 128 using == | false |
| Integer 128 using equals() | true |

Observation:
== compares references, whereas equals() compares values.
