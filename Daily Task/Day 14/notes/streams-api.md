# Java Streams API – Day 14 Notes

## 1. What is a Stream?
A Stream is a sequence of elements that supports functional-style operations to process data from collections and other sources.

Streams do not store data. They process data from a source.

## 2. Creating Streams

```java
List<String> names = List.of("Arun", "Priya", "Meena");

Stream<String> stream1 = names.stream();
Stream<String> stream2 = Stream.of("A", "B", "C");
Stream<Integer> stream3 = Stream.iterate(1, n -> n + 1).limit(5);
```

## 3. Intermediate Operations

Intermediate operations return another Stream and are lazy.

- `filter()` – selects elements based on a condition.
- `map()` – transforms each element.
- `flatMap()` – converts nested streams into one stream.
- `sorted()` – sorts elements.
- `distinct()` – removes duplicates.
- `limit()` – limits the number of elements.

Example:

```java
List<String> result = names.stream()
    .filter(name -> name.length() > 4)
    .map(String::toUpperCase)
    .sorted()
    .toList();
```

## 4. Terminal Operations

Terminal operations produce a result or side effect and trigger stream processing.

- `collect()` – collects elements into a collection or another result.
- `reduce()` – combines elements into one result.
- `count()` – counts elements.
- `anyMatch()` – checks whether any element matches a condition.
- `forEach()` – performs an action for each element.

Example:

```java
int total = List.of(10, 20, 30)
    .stream()
    .reduce(0, Integer::sum);
```

## 5. Collectors API

Collectors provide reusable ways to accumulate stream elements.

| Collector | Purpose |
|---|---|
| `groupingBy()` | Groups elements by a property |
| `partitioningBy()` | Divides elements into true/false groups |
| `toMap()` | Converts