# Airport Chaos — CP3

CSC310 – Algorithms and Data Structures | Dr. Mohamed Watfa

Airport Chaos is a Java console program that manages flight schedules and simulates runway disruptions. We use a hash table to find flights by ID and a separate binary search tree for each runway to manage its schedule. The program also includes sorting, disruption analysis, matrix multiplication and static perfect hashing.

## Requirements and setup

- Java JDK (tested with Java 21); no external libraries are required.
- Eclipse or a terminal with `javac` and `java` available.
- Keep the original `airport_flights.csv` in the working directory.

All Java classes belong to the `interview` package. In Eclipse, place them under `src/interview`, keep the CSV in the project root and run `Main.java` as a Java Application. The numbered menu appears automatically. Commands can also be typed directly at the menu prompt.

From the project root, assuming the source folder is `src`:

```sh
javac -d bin src/interview/*.java
java -cp bin interview.Main
```

For batch mode, create a text file with one command per line, then run:

```sh
java -cp bin interview.Main scenarios.txt
```

In Eclipse, set the command filename under Run Configurations > Arguments > Program arguments. Blank lines and lines beginning with `#` are ignored. Use the project root as the working directory.

## Commands

Timestamps use `YYYY-MM-DD HH:MM` and must be enclosed in double quotes in typed commands. Priority 1 is the highest. Runways are R1–R5. IDs are case-sensitive.

| Command | Description |
|---|---|
| `LOAD airport_flights.csv` | Reset the current state and load the CSV. |
| `STATS` | Show runway sizes/heights, registry size, capacity, load factor and last probe/collision counts. |
| `LIST_RUNWAY R1` | List active flights in chronological order. |
| `FIND B610505` | Find a flight by ID, including cancelled records. |
| `ADD NEW1 AA JFK BOS R2 "2026-11-27 23:50" "2026-11-27 23:55" 2` | Add a flight if its ID and slot are valid. |
| `CANCEL B610505` | Remove a flight from its BST but retain its record. |
| `RESCHEDULE B610505 "2026-11-27 23:50"` | Move a flight on the same runway, preserving duration. |
| `CHECK_CONFLICT R1 "2026-11-27 09:00" "2026-11-27 09:05"` | List overlapping flights. |
| `RUNWAY_CLOSURE R1 "2026-11-27 09:00" "2026-11-27 11:00"` | Run closure recovery. |
| `EMERGENCY_INSERT EM90001 EM JFK BOS R1 "2026-11-27 09:00" "2026-11-27 09:05" 1` | Check emergency slot and offer a later slot if needed. |
| `MASS_CANCEL "2026-11-27 14:00" "2026-11-27 15:00"` | Cancel active flights starting in the interval. |
| `SORT_PRIORITY [ALL]` | Sort registry records by priority, with ID order as tie order. |
| `SORT_ID [ALL]` | Sort registry records lexicographically by ID. |
| `ANALYZE` | Find maximum disruption-load interval on the official simulation date. |
| `BENCHMARK` | Run the performance experiments (menu option 15). |
| `TRACE ON` / `TRACE OFF` | Enable or disable algorithm traces. |
| `MATRIX` | Compare classical and Strassen multiplication; load data first. |
| `PERFECT_HASH` | Demonstrate the fixed rule-ID table and storage. |
| `STABILITY` | Demonstrate sorting order and stability. |
| `HELP` | Show command syntax. |
| `EXIT` | Exit. |

`ALL` is optional for sorting; otherwise the first 20 records are printed. The menu also has option 20 for running a command file. In interactive emergency insertion, answer `y` to accept the suggested slot; in batch mode append `ACCEPT` to the command. Without acceptance, a conflicting emergency request is not inserted.

## Official scenarios

Run each scenario after a fresh LOAD. The following can be saved as `scenarios.txt`:

```text
LOAD airport_flights.csv
RUNWAY_CLOSURE R1 "2026-11-27 09:00" "2026-11-27 11:00"
STATS
ANALYZE
LOAD airport_flights.csv
EMERGENCY_INSERT EM90001 EM JFK BOS R1 "2026-11-27 09:00" "2026-11-27 09:05" 1 ACCEPT
STATS
LOAD airport_flights.csv
MASS_CANCEL "2026-11-27 14:00" "2026-11-27 15:00"
STATS
ANALYZE
EXIT
```

With the official dataset, closure recovery affects 18 flights (1 delayed, 17 cancelled, 114 delay minutes). The emergency request conflicts with F910078; the suggested slot is 23:20. Mass cancellation cancels 45 flights and leaves 955 active. Cancelled records remain in the registry.

## Tests and benchmarks

Run `Tests.java` in Eclipse or `java -cp bin interview.Tests` in the terminal. The runner creates synthetic inputs and also tests the official scenarios when the CSV is in the working directory. Our documentation verification run produced 48 passed checks and 0 failures.

Run `BENCHMARK` from the menu or save `BENCHMARK` and `EXIT` on separate lines in `benchmark.txt` and run `java -cp bin interview.Main benchmark.txt`. The benchmark uses synthetic inputs and reports timings, tree heights and hash probe counts. Results vary by machine, JVM and randomly selected hash parameters. The original CSV is not modified.

## Source files

| Files | Role |
|---|---|
| Main, CLI, CsvLoader | Entry point, menu/batch commands, CSV loading |
| Flight, FlightRegistry | Flight records and custom hash table |
| BSTNode, RunwayBST, RunwayScheduler | Runway schedules, conflict detection and coordinated updates |
| CrisisRecovery | Closure, emergency and mass cancellation |
| Sorting | Stable counting and character-based LSD radix sorting |
| MaxSubarray | Divide-and-conquer disruption analysis and reference check |
| MatrixOps | Flight-count matrix, classical and Strassen multiplication |
| FksRuleTable | Two-level static perfect hashing |
| Trace, Benchmark, Tests | Tracing, experiments and correctness checks |

## Notes

Runway intervals are half-open: a flight may start exactly when another ends. Recovery is a greedy heuristic, not an optimal scheduling policy. The analysis uses November 27, 2026, as its simulation date. The matrix represents flight counts, not passenger counts. This is an educational simulation, not aviation dispatch software.

See the final report for complexity analysis, limitations, contributions and AI/tool-use disclosure. Interview version: verify the actual commit/tag `interview-2026-11-28` in the repository before submission.
