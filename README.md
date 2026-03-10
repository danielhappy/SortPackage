# SortPackage

Robotic arm package dispatcher for Smarter Technology’s automation factory. Sorts packages by **volume** and **mass** into three stacks: **STANDARD**, **SPECIAL**, and **REJECTED**.

## Rules

- **Bulky**: volume (Width × Height × Length) ≥ 1,000,000 cm³ **or** any dimension ≥ 150 cm  
- **Heavy**: mass ≥ 20 kg  

| Stack      | Condition                          |
|-----------|-------------------------------------|
| STANDARD  | Not bulky and not heavy             |
| SPECIAL   | Bulky or heavy (but not both)       |
| REJECTED  | Both bulky and heavy                |

## API

```java
String stack = PackageSorter.sort(width, height, length, mass);
```

- **Parameters**: `width`, `height`, `length` in **centimeters** (int); `mass` in **kilograms** (double).  
- **Returns**: `"STANDARD"`, `"SPECIAL"`, or `"REJECTED"`.  
- **Throws**: `IllegalArgumentException` if any dimension or mass is negative.

## Build & Test

```bash
mvn clean test
```

Requires Java 17+ and Maven.

## Project layout

```
src/main/java/com/smartertech/PackageSorter.java   # sort(width, height, length, mass)
src/test/java/com/smartertech/PackageSorterTest.java
```

Tests cover all three stacks, boundary values (e.g. volume = 1,000,000, mass = 20, dimension = 150), invalid inputs, and large dimensions (no integer overflow).
