# Assessment checklist

This table maps every requirement of the assessment brief to the code and the
demonstration output that shows it. The output can be checked in
`docs/demonstration-output.txt`.

| Requirement | Where it is implemented | Evidence in the demonstration |
| --- | --- | --- |
| Part 1: staff class and visitor class, each with a digits-only identifier, a name, an age and extra information for its role | `Person`, `Staff` (role), `Visitor` (ticket type) | Part 1 prints three staff members and four visitors with every detail |
| Part 1: visitors can be ordered by age | `Visitor implements Comparable<Visitor>` | Part 1 prints the four visitors from youngest to oldest |
| Part 1: external code can read but never put an object into an invalid state | private final fields, validation in the `Person` constructor, no setters | Part 1 shows `new Visitor("12a3", ...)` being rejected |
| Part 1: printing an object shows all of its details | `toString` in `Person`, `Staff`, `Visitor` | Every printed person shows the identifier, name, age and role or ticket |
| Part 1: a second constructor with a sensible default | `Visitor(String, String, int)` uses `DEFAULT_TICKET_TYPE` | Part 1 creates Ava Nguyen without a ticket type and prints "Day Pass" |
| Part 1: two visitor objects can be recognised as the same person | `Visitor.equals` and `Visitor.hashCode` use the identifier | Part 1 prints `equals: true` and equal hash codes for two objects with identifier 1001 |
| Part 2: an attraction family with shared state and behaviour | `Attraction` (abstract) with the line, history, operator, batch size, cycle count | Parts 2, 3, 4, 5 use the shared members through `Ride` and `Show` |
| Part 2: no "generic attraction" can be created | `Attraction` is abstract and its constructor is protected | Only `Ride` and `Show` objects exist in the demonstration |
| Part 2: a ride and a show run by different rules | `Ride.checkCycleAllowed` and `Show.checkCycleAllowed` | Part 5 shows the ride refusing an empty line and the show performing to an empty house |
| Part 2: an operator can be assigned and removed | `Attraction.assignOperator` and `removeOperator` | Part 2 assigns an operator, removes one, and assigns one again |
| Part 2: one shared contract for unrelated inspectable types | `Inspectable`; implemented by `Ride` and `Toilet`, not by `Show` | Part 2 inspects a ride and a toilet through the same `Staff` method and prints `false` for "is the show inspectable?" |
| Part 2: the object is closed while the inspection runs and reopened afterwards | `startInspection` and `finishInspection` in `Ride` and `Toilet` | Part 2 prints open, closed, open for both the ride and the toilet |
| Part 2: the result of an inspection is recorded | `recordInspectionResult` and `getInspectionStatus` | Part 2 prints the recorded result and the status text |
| Part 3: visitors are served first in, first out, with no fixed limit | `Deque<Visitor>` built on `ArrayDeque` | Part 3 adds three visitors, displays the line, and removes the first one |
| Part 3: the whole line is displayed in order | `displayWaitingLine` walks the deque from head to tail | Part 3 prints the numbered line before and after the removal |
| Part 3: each operation reports what happened | messages in `addVisitorToLine`, `removeNextVisitor` and the empty case | Part 3 prints the join position, the visitor taken out and the empty-line message |
| Part 4: the history stores served visitors, including repeats | `ArrayList<Visitor> visitHistory` | Part 4 records Mia twice and the history count reaches 5 |
| Part 4: check whether a visitor is already in the history | `hasVisited` uses `contains`, which uses `equals` | Part 4 finds Mia through a different object with the same identifier |
| Part 4: report how many visitors are in the history | `getVisitorsServedCount` | Part 4 prints the count of 5 |
| Part 4: display the history in two different orders | `displayVisitHistoryByAge` (Comparable) and `displayVisitHistoryByName` (Comparator) | Part 4 prints both orders and then reprints the service order |
| Part 5: one cycle takes visitors from the front of the line into the history and counts the cycle | `Attraction.runCycle` | Parts 5 and 8 print served visitors and the cycle count after every cycle |
| Part 5: a ride refuses without an operator, with an empty line, or while closed | `runCycle` operator check and `Ride.checkCycleAllowed` | Part 5 shows all three refusals with their reasons |
| Part 5: a show runs even when nobody is waiting, and still counts the cycle | `Show.checkCycleAllowed` returns null | Part 5 prints "cycle 1 ran to an empty house" and the final cycle count of 2 |
| Part 5: the number of visitors per cycle differs per attraction | `visitorsPerCycle` field set by each constructor | Part 5 uses a ride with 2 per cycle; Part 8 uses rides with 2 and 1 and a show with 3 |
| Part 6: the park holds many attractions and finds one by its identifier | `LinkedHashMap<String, Attraction>` in `ThemePark` | Part 6 registers three attractions, finds 206 and reports 999 as missing |
| Part 6: duplicate identifiers are refused | `registerAttraction` | Part 6 tries to register 206 twice and the park refuses |
| Part 6: report each attraction's seats | `printAttractionReport` sums each history | Part 6 reports 4, 2 and 1 seats |
| Part 6: count distinct visitors across the park | `HashSet<Visitor>` in `countDistinctVisitors` | Part 6 reports 6 distinct visitors against 7 seats, because Mia visited two attractions |
| Part 7: save attractions, operators, waiting visitors and histories | `ParkFileStore.savePark` writes `ATTRACTION`, `QUEUE` and `HISTORY` records | Part 7 saves 2 attractions and 7 queue or history visitors |
| Part 7: read the file back into a working park | `ParkFileStore.loadPark` rebuilds the objects | Part 7 prints 2 attractions and 7 visitors restored with 0 lines skipped |
| Part 7: the restored park matches the saved park | rebuild through the public methods and `restoreCycleCount` | Part 7 prints `MATCH` for the names, capacity, cycles, operators, queue identifiers and history identifiers |
| Part 7: a missing file is handled gracefully | `Files.exists` check returns an empty park with a message | Part 7 prints that the file does not exist and reports 0 attractions |
| Part 7: a malformed line is skipped without losing the rest | per-line `try` around parsing, `ParkRestoreResult` counts | Part 7 restores one good attraction and skips four bad lines |
| Part 7: resources are always closed | `try-with-resources` in both methods | Compiles and runs; no file left open |
| Part 8: several attractions run at the same time | `ExecutorService` with three worker threads, `AttractionCycleTask` | Part 8 output interleaves the three attractions |
| Part 8: one park-wide total is updated by every attraction | `AtomicInteger` in `ThemePark` and `recordVisitorsServed` | Part 8 prints 12, equal to the sum of the three task results |
| Part 8: the main thread waits for all of the work | `shutdown()` and `awaitTermination` | Part 8 prints "all tasks finished within ten seconds: true" and only then reports the total |
| The main method is divided into eight commented parts | the eight `// ===== Part ... =====` comments in `AssignmentTwo.main` | The console prints the eight part headings in order |
| Code style: Javadoc and inline comments | every source file | Each public class and method has Javadoc; non-obvious decisions have inline comments |
| The code can also be used interactively (added in class) | `InteractiveConsole`, opened with the `interactive` argument or the second launch configuration | Menu adds a visitor, runs a cycle, inspects a ride, saves and restores; invalid input is reported and the menu continues |
| WakaTime, GitHub, video and GenAI declaration | project files and external sites | `.wakatime-project`, the Git repository, the OneDrive video and `docs/Submission-Comments.md` |
