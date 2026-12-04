# Design decisions

This document explains the decisions that were made while building the theme park
system, part by part. It follows the "Design considerations" of the assessment
brief, so it can also be used to prepare for the video and for any interview about
the code.

The project uses only the Java concepts that the unit covers: encapsulation,
inheritance, polymorphism, abstract classes, interfaces, `Comparable` and
`Comparator`, the collection framework (`ArrayDeque`, `ArrayList`, `HashSet`,
`LinkedHashMap`), exceptions, `try-with-resources` and file input and output, and
threads through `ExecutorService` together with `AtomicInteger`.

---

## Part 1 - Modelling the park's people

### How is the data protected from invalid states?

`Person` stores its three fields as `private final` values and checks every one of
them once, in its constructor:

- the identifier must exist and must contain digits only,
- the name must exist and is stored without spaces around it,
- the age must be between 0 and 120.

There are no setters, so once an object exists it cannot be moved into a different
state. Outside code reads the values through getters only. A caller that supplies
an invalid identifier, such as `"12a3"`, receives an `IllegalArgumentException`
with a clear message instead of an object that is broken. The demonstration shows
this rejection in Part 1.

### How does printing an object show all of its details?

Every class overrides `toString()`. `Person` builds the shared part, and each
subclass adds its own part to the end of it:

- `Visitor` adds the ticket type,
- `Staff` adds the role.

`System.out.println(visitor)` therefore prints something like
`Visitor: Mia Chen (ID 1001, age 22), ticket type: Day Pass` instead of a class
name and a hash code. `Attraction` does the same for the shared attraction state,
and `Ride` and `Show` add their own lines.

### Is a second constructor worthwhile?

For `Visitor` it is. Most visitors hold a day pass, so
`new Visitor("1003", "Ava Nguyen", 19)` fills in `"Day Pass"` through the second
constructor, which delegates to the main constructor. The default is a real value
that is checked like any other, not a null or a magic empty string.

`Staff` does not have a second constructor, because the role is essential
information: a default role such as "Staff" would hide the fact that the caller
forgot to say what the person actually does.

### What makes two visitors the same person?

The identifier decides. `Visitor.equals` compares the identifiers and
`Visitor.hashCode` hashes the identifier, so two different objects that describe
person 1001 are equal and hash to the same value. The name and the age are not
used, because two people can share a name and a returning visitor's recorded age
may differ from the age on a new object.

This choice is what makes `HashSet` and `HashMap` work in Part 6: a visitor who
attended two attractions is recognised as the same person when the park unites the
histories into one set.

### How are visitors ordered by age?

`Visitor` implements `Comparable<Visitor>` and compares the ages. When two visitors
have the same age, the identifier breaks the tie. The tie-break matters:

- a sorted list is always in exactly the same order, which keeps the demonstration
  repeatable,
- a sorted collection such as `TreeSet` does not treat two different visitors of
  the same age as duplicates.

The tie-break also keeps `compareTo` consistent with `equals`: it returns 0 only
when the identifiers are equal too.

---

## Part 2 - Modelling the park's attractions and their capabilities

### Where does the shared state and behaviour live?

In the abstract class `Attraction`. It owns the identifier, the name, the waiting
line, the visit history, the operator, the batch size and the cycle count, and it
implements the whole cycle once in `runCycle()`. A ride and a show add only what is
specific to them: a ride can be inspected, a show has a duration and a different
rule for running.

### How is a "generic attraction" prevented?

`Attraction` is abstract and its constructor is `protected`, so no code can write
`new Attraction(...)`. Only `Ride` and `Show` can be created, and each of them must
supply the two abstract methods (`checkCycleAllowed` and `getAttractionType`).

### What form does the identifier take, and where does it live?

The identifier is a `String` of digits, checked in the `Attraction` constructor. A
`String` is used rather than an `int` because it is the key of the park's map, it
prints without conversion, and it could later hold identifiers with leading zeros
without losing them. Uniqueness is enforced where it matters, in
`ThemePark.registerAttraction`, which refuses a second attraction with the same
identifier; the class does not use a global counter or a static set.

### How do a ride and a show share the machinery but not the rule?

With a template method. `Attraction.runCycle()` is `final` and performs the steps
that are always the same:

1. refuse when no operator is assigned,
2. ask `checkCycleAllowed()` whether this kind may run now, and refuse with the
   reason when it says no,
3. take up to `visitorsPerCycle` visitors from the front of the line,
4. move them into the history,
5. add one to the cycle count and print what happened.

`Ride.checkCycleAllowed()` refuses when the ride is closed or the line is empty.
`Show.checkCycleAllowed()` returns `null`, which means "always allowed", so a show
performs to an empty house and that performance still counts as a cycle. The shared
steps are written once and the difference is a single overridden method.

### How is the link to a staff member modelled?

`Attraction` has a `Staff` field that starts as `null` and can be changed with
`assignOperator(Staff)` and `removeOperator()`. An operator is not required in the
constructor because a new attraction may be built before it is staffed, and because
the park must be able to remove and replace an operator. `runCycle()` refuses to
run while the field is `null`, which is the rule that "an attraction cannot serve a
cycle without an operator".

### What provides the reusable inspection contract?

An interface, `Inspectable`. A ride already extends `Attraction`, so it cannot also
extend a second superclass, and a toilet is not an attraction at all. The two
classes share no ancestor except `Object`, so an interface is the only mechanism
that lets one `Staff` method accept both:

```java
staff.performInspection(someRide, "Passed");
staff.performInspection(someToilet, "Clean");
```

The contract contains only what every inspectable thing must be able to do: start
an inspection, record its result, finish and reopen, report whether it is open, and
report its status. It deliberately contains nothing about waiting lines, serving
visitors or cycles, because a toilet must honour the same contract as a ride and
has no such behaviour. `Ride` implements the interface, `Toilet` implements the
interface, and `Show` does not implement it at all, which is why
`starlightCircus instanceof Inspectable` is `false` in the demonstration.

### How is the object closed during an inspection?

Each inspectable class keeps an "open" flag and an "inspection in progress" flag.
Starting an inspection closes the object and remembers the inspector; the status
text changes to "Inspection in progress by ..."; the ride's running rule then
refuses a cycle. `recordInspectionResult` stores the result, and
`finishInspection` reopens the object and keeps the result for the status text. A
second inspection cannot start while one is underway.

The state changes are printed, so the console shows the ride open, then closed, then
open again, which is what the brief asks the demonstration to show.

### Why is the contract implemented twice instead of shared?

`Ride` and `Toilet` each keep their own small amount of state: a ride has a waiting
line, a history and a run rule, a toilet has a location. A shared helper class could
hold the inspection fields, but it would add a level of indirection for about thirty
lines of code, and Java's single inheritance means it could not be a superclass of
`Ride` anyway. The duplicated part is the contract implementation, not the contract
itself, and the interface is what keeps the two implementations interchangeable.

---

## Part 3 - The waiting line

### Which data structure models "first in, first served"?

A `Deque<Visitor>` built on an `ArrayDeque`. Visitors are added at the back with
`addLast` and removed from the front with `removeFirst`, which is exactly the
behaviour of a queue and runs in constant time. The line has no fixed limit, which
matches the brief's "no fixed cap on how many can wait".

The alternatives were considered and rejected:

| Alternative | Why it is not the right fit |
| --- | --- |
| `ArrayList` | Removing the first element moves every other element, so serving is O(n). It also has no queue vocabulary. |
| `LinkedList` | It can act as a queue, but every element carries extra node overhead and it offers no advantage here. |
| `PriorityQueue` | It removes the highest priority element, not the earliest arrival, so it does not model a queue. |
| `Stack` | It is last in, first out, which is the opposite of the rule. |

### How is the whole line displayed in order?

The `ArrayDeque` iterator walks from the head to the tail, which is exactly the
order in which the visitors joined. `displayWaitingLine` uses an enhanced `for`
loop and numbers the visitors from the front, so the next visitor to be served is
always printed first.

### What feedback does each operation give?

- Joining prints the visitor's name and identifier and the position at the back of
  the line.
- Removing prints who was at the front and has been taken out to be served.
- An empty line prints that nobody is waiting, so the caller can see why nothing
  was returned.

These messages are the only way to follow the system, so every one of them names
the attraction as well as the visitor.

---

## Part 4 - The visit history

### Which collection stores the history?

An `ArrayList<Visitor>`. The history grows without a fixed size, keeps the order in
which visitors were served, and must allow the same visitor to appear more than
once, because a visitor may come back and be served on another cycle. A `Set` would
silently remove the second visit, which would lose real information.

### How is the history traversed?

With an enhanced `for` loop. It is the idiomatic way to walk a collection one
element at a time and it does not depend on the collection being indexable.

### How is "has this visitor already been served" answered?

With `visitHistory.contains(visitor)`, which relies on `Visitor.equals`. Because
equality is based on the identifier, a newly created visitor object with the same
identifier is recognised as a person who is already in the history. This is why
`equals` and `hashCode` had to be written together in Part 1.

### How is the history presented in two orders?

- By age: the natural ordering from `Comparable<Visitor>`, applied to a copy of
  the history with `Collections.sort`.
- By name and then identifier: `VisitorNameComparator`, a separate `Comparator`
  implementation.

Both methods sort a copy, never the history itself, so the service order is not
destroyed by asking for a different view. A comparator is used for the second order
instead of putting both orders into `compareTo`, because a class can have only one
natural ordering and the park may later want more. The comparator also makes the
"two pieces of information" requirement explicit: the name decides first and the
identifier decides when two visitors share a name.

---

## Part 5 - Operating an attraction

### How does "run a cycle" differ between a ride and a show?

Only in the answer to one question: may a cycle run right now?

- A ride may run when it is open and at least one visitor is waiting.
- A show may always run when an operator is assigned, even with an empty line.

`Attraction.runCycle()` performs all of the shared steps and calls the abstract
`checkCycleAllowed()` for the difference. The method is `final`, so no subclass can
accidentally skip the operator check or forget to move visitors into the history.

### Where does the number of visitors per cycle live?

In the `Attraction` field `visitorsPerCycle`, supplied by each concrete constructor.
It belongs to the attraction, not to the cycle, because it is a property of the
ride or the show and does not change from cycle to cycle. The cycle count is also a
field of the attraction, because the park wants to know how many cycles each one
has run during the day.

### How do the waiting line and the visit history work together?

One cycle takes visitors from the front of the `ArrayDeque` and adds the same
objects to the `ArrayList` history, in the same order. The visitor leaves the line
and is recorded as served in one action. `runCycle()` returns the number of
visitors it served, which is 0 when it refused or when a show performed to an empty
house; the caller can still see whether a cycle ran by reading the cycle count.

### Does the demonstration cover success and refusal?

Yes. Part 5 shows:

- a ride refusing because no operator is assigned,
- a ride refusing because nobody is waiting,
- a ride refusing because it is closed for inspection,
- a ride running a successful cycle and moving visitors into the history,
- a show refusing because no operator is assigned,
- a show performing to an empty house and counting the cycle,
- a show serving a waiting visitor on its next cycle.

The line, the history and the cycle count are printed before and after, so the
change is visible rather than only described.

---

## Part 6 - Managing the park

### How does the park find an attraction by its identifier?

With a `LinkedHashMap<String, Attraction>`. A map associates each identifier with
its attraction and answers a lookup in a single step, instead of searching through
a list. The linked version is used because it also keeps the attractions in the
order in which they were registered, so the report prints in a stable order; a
plain `HashMap` would give the same lookup speed but no guaranteed order. A `List`
was rejected because every lookup would be a linear search.

### How are distinct visitors counted?

By adding every history of every attraction to one `HashSet<Visitor>` and reading
its size. The set keeps each person only once, because it uses the identifier-based
`equals` and `hashCode`. This is deliberately different from an attraction's own
history, where the same visitor may appear several times: seats count services,
the set counts people. Part 6 prints both numbers (6 distinct visitors and 7 seats)
so the difference is visible.

### What happens with a duplicate identifier or a missing one?

`registerAttraction` refuses a second attraction with an identifier that is already
used and prints why. `lookUpAttraction` returns `null` and prints that no
attraction has that identifier, instead of throwing an exception for an ordinary
"not found" answer.

---

## Part 7 - Backing up and restoring the park

### One file or one file per attraction?

One file. The park is a single day's state, so one file is a single snapshot that is
easy to copy, email or attach to a submission. It also avoids a directory of files
whose names would have to be discovered before reading. The cost is that the whole
park is written at once, which is acceptable for a day's data; a per-attraction
design would be better for a very large park, where one broken file should not
affect the others.

### What is the file format?

One record per line, values separated by commas, and the first value says what kind
of record it is:

```text
ATTRACTION,RIDE,208,Wild Mouse,2,1,501,Dana Lee,34,Ride Operator,-
QUEUE,208,1009,Hana Sato,52,Annual Pass
HISTORY,208,1001,Mia Chen,22,Day Pass
```

An `ATTRACTION` record holds the kind, the identifier, the name, the batch size,
the cycle count, the operator's four details and one extra value: the duration for
a show, or `-` for a ride. The queue and history records hold the identifier of
their attraction followed by the visitor's four details. The file is written
attraction by attraction, so the visitor lines always follow their attraction.

The known limitation is that a value may not contain a comma, because the reader
splits on commas. The demonstration uses names without commas and the limitation is
recorded here instead of being hidden. A quoting rule or a different delimiter would
remove the limitation, but it would add parsing code that the unit does not require.

### How are the failures handled?

Reading is wrapped so that each of the three storage problems is reported instead
of crashing the program:

- **The file does not exist** - `Files.exists` is checked first, the reader prints
  that there is nothing to restore and returns an empty park.
- **The file cannot be read** - the `IOException` from opening or reading is caught
  and reported, and the result says the file was not read.
- **A line is malformed** - the line is parsed inside a `try` that catches
  `IllegalArgumentException` and `IndexOutOfBoundsException`; the reader prints the
  line number, the reason and the line itself, counts the line as skipped, and
  continues with the next line. A wrong number of values, an unknown record type, a
  number that is not a whole number, a duplicate identifier and a visitor line that
  refers to an attraction which has not been read yet are all handled this way.

The method returns a `ParkRestoreResult` that carries the rebuilt park together with
the counts, so the caller can report "2 attractions and 7 visitors restored, 0 lines
skipped" or "1 attraction restored, 4 lines skipped" without any global state.

### How are the file and its resources always closed?

Every writer and reader is opened in a `try-with-resources` statement. The resource
is closed when the block ends, whether it ends normally or with an exception, so
there is no path that leaves a file open.

### What messages confirm a backup or a restore?

Saving prints the number of attractions, waiting visitors and history visitors that
were written and the name of the file. Restoring prints each problem as it is found
and ends with the summary counts. Every message starts with `[Backup]`, so the
backup activity is easy to find in a long console output.

---

## Part 8 - Running the park concurrently

### How do several attractions run at the same time?

Each attraction is handed to a task and the tasks are given to a fixed pool of
three worker threads:

```java
ExecutorService workerPool = Executors.newFixedThreadPool(3);
workerPool.submit(new AttractionCycleTask(comet, 3, park, 40));
```

A task runs several cycles of its own attraction and pauses briefly between them,
so the work of the three attractions overlaps and the console messages interleave.
The task is a `Callable<Integer>` because the number of visitors it served is
useful when the run is checked.

A pool is used instead of creating one `Thread` per attraction by hand because the
pool reuses a small number of threads, gives a clean `shutdown()`, and offers
`awaitTermination` as the ready-made way to wait for all of the work to finish.

### How does the main thread wait for every attraction?

It calls `shutdown()` to stop accepting new tasks and then
`awaitTermination(10, TimeUnit.SECONDS)`, which blocks until every submitted task
has finished or the timeout expires. Only after that does it read the results with
`Future.get()` and report the final total.

### What can go wrong with the shared total, and how is it prevented?

The park-wide total is updated by every attraction at the same time. An ordinary
`int` would be read, increased and written back in three separate steps, so two
threads could both read the same old value and one update would be lost. The total
is therefore an `AtomicInteger` in `ThemePark`, updated with `addAndGet`, which
performs the read and the write as one atomic operation. The completed run serves 12
visitors, and the final tally equals the sum that the three tasks returned, which
shows that no update was lost.

The state inside one attraction does not need a lock in this design, because each
attraction is run by exactly one task. That is a deliberate design decision: the
shared value is the only state that several threads touch, and it is the only state
that needs to be atomic. If two tasks ever shared one attraction, its waiting line
would need synchronisation as well.

---

## Limitations and possible future work

- The backup format does not escape commas inside a value; a quoting rule would be
  the next improvement.
- Inspection results are kept in memory only; a real park would also save them.
- The concurrent demonstration gives each attraction to one task, which keeps the
  attraction state thread-confined; a production system would need a proper
  concurrency policy for booking and serving.
- A show's duration is stored and printed, but the simulation does not model the
  passing of time, because the brief models a single day of cycles rather than a
  clock.
