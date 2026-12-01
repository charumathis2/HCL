
# Day 10 - Project Memory Review

## 1. Growing Static Collections

Problem:
Static collections can retain objects throughout
the lifetime of the class loader.

Memory Risk:
Continuous addition of objects can increase memory usage.

Solution:
Remove unused objects and apply suitable size limits.

## 2. Unclosed Resources

Problem:
File readers and other resources may remain open.

Memory Risk:
Resource leaks and resource exhaustion.

Solution:
Use try-with-resources and AutoCloseable.

## 3. String Concatenation in Loops

Problem:
Repeated String += operations create temporary strings.

Memory Risk:
Unnecessary object allocation and increased memory usage.

Solution:
Use StringBuilder for repeated concatenation.

## 4. Integer Cache and ==

Problem:
The == operator compares object references.

Memory Risk:
Incorrect comparison results when comparing Integer objects.

Solution:
Use equals() to compare Integer values.

## 5. Unnecessary Object Retention

Problem:
Collections may retain references to objects
that are no longer required.

Memory Risk:
Objects remain reachable and cannot be garbage-collected.

Solution:
Remove unnecessary objects from collections.

## Review of Day 9 Code

1. ProductCsvReader uses try-with-resources.
2. InMemoryRepository uses an instance-level LinkedHashMap.
3. findAll() returns a new ArrayList instead of exposing
   the internal collection.
4. Stored objects remain reachable while referenced
   by the repository.
5. The repository can be cleared or discarded when
   its stored data is no longer required.

## Stack and Heap Diagram

Example: Product processing method

STACK
--------------------------------
main() stack frame
    repository reference

processProduct() stack frame
    product reference
    productId = 103
--------------------------------

HEAP
--------------------------------
InMemoryRepository object
    storage Map
        |
        103 --> Product object
                id = 103
                name = Monitor
                price = 8999
--------------------------------

## Conclusion

This task helped me understand Java memory management,
stack and heap allocation, garbage collection,
memory errors and common memory-related pitfalls.
