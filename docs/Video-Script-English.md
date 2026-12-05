# Video narration script (English, five minutes)

Read this in your own words; do not read it mechanically. The text in brackets is a
screen direction, not something to say. Target length: about 4 minutes 50 seconds.

---

## 0:00–0:20 — Opening

[Screen: `AssignmentTwo.java`, then the terminal while you press F5.]

"Hi, I'm Ruizhe Huang, and this is my PROG2004 Assessment 2 project: a theme park
attraction and visitor management system written in Java. There is no user
interface. The `main` method runs a scripted demonstration in eight parts, and every
action is printed to the console. Let me run it once, and then I'll explain the four
object-oriented pillars and the collections I used."

## 0:20–1:00 — Encapsulation

[Screen: `Person.java`, pointing at the private fields and the constructor. Then the
Part 1 line that rejects the identifier `12a3`.]

"Encapsulation is in `Person`. The identifier, name and age are private and final,
and they are validated once in the constructor: the identifier must contain digits
only, and the age must be between 0 and 120. There are no setters, so once an object
exists it cannot be moved into an invalid state. Here, the identifier `12a3` is
rejected with a clear message instead of creating a broken object. `Visitor` also
overrides `equals` and `hashCode` using the identifier, so two objects that describe
the same person are recognised later by the `HashSet`."

## 1:00–1:40 — Inheritance

[Screen: `Attraction.java` fields, then `Ride` and `Show` extending it.]

"Inheritance works on two levels. `Person` is the parent of `Staff` and `Visitor`.
`Attraction` is the parent of `Ride` and `Show`: the identifier, name, waiting line,
visit history, operator, batch size and cycle count are written once in `Attraction`
and inherited by both. `Attraction` is abstract and its constructor is protected, so
nobody can create a generic attraction. `Show` only adds a duration, and `Ride` only
adds its inspection state."

## 1:40–2:30 — Polymorphism

[Screen: `Attraction.runCycle()` with `final`, then the two `checkCycleAllowed`
methods. Then the Part 5 output: refused cycles and the empty performance.]

"Polymorphism is centred on `runCycle`. It is a final template method: it checks the
operator, asks `checkCycleAllowed` whether a cycle may run, takes visitors from the
front of the line, records them in the history and increments the cycle count. `Ride`
refuses when it is closed or the line is empty; `Show` returns null, so it performs
even to an empty house. The same `runCycle` call produces completely different
behaviour. The console shows the three refusals for the ride and an empty performance
for the show. A second example is `Staff.performInspection`: it takes the
`Inspectable` interface, so one method inspects a ride and a toilet."

## 2:30–3:05 — Abstraction

[Screen: `Inspectable.java`, `Toilet` implementing it, and `Show` without it.]

"Abstraction has two parts. The abstract class `Attraction` fixes the shared state
and flow. The interface `Inspectable` defines only what an inspectable thing must do:
start an inspection, record a result, finish, report whether it is open, and report
its status. `Ride` already extends `Attraction`, and Java has no multiple
inheritance; `Toilet` is not an attraction at all. They share no parent, so an
interface is the only way to treat them the same. `Show` does not implement it,
because a show does not need an inspection."

## 3:05–4:05 — Collections

[Screen: the `waitingLine` and `visitHistory` fields, then `ThemePark`, then
`Visitor.compareTo` and `VisitorNameComparator`.]

"The collections were chosen by behaviour. The waiting line is a `Deque` backed by
`ArrayDeque`: first in, first out, no fixed limit, constant time at both ends. I did
not use `ArrayList`, because removing the first element shifts everything. The visit
history is an `ArrayList`, because order matters and the same visitor may appear more
than once; a `Set` would silently drop the second visit. `ThemePark` stores
attractions in a `LinkedHashMap`, so an identifier is found in one step and the
report keeps registration order. Distinct visitors across the park use a `HashSet`,
which relies on the identifier-based `equals` and `hashCode`, so seven seats become
six people. For ordering, `Comparable` sorts by age with the identifier as a
tie-breaker, while a separate `Comparator` sorts by name and then identifier. Sorting
is done on a copy, so the service order is never changed."

## 4:05–4:45 — Concurrency

[Screen: `AttractionCycleTask`, the `AtomicInteger` in `ThemePark`, and the Part 8
output with the total of twelve.]

"For concurrency, each attraction is submitted as a task to a fixed pool of three
threads. Each task runs several cycles of its own attraction and adds the visitors it
served to a park-wide `AtomicInteger`. A plain int would not be safe: read, increment
and write are three steps, and two threads can lose an update. The main thread calls
`shutdown` and then `awaitTermination`, so it only reads the total after every task
has finished. The final total is twelve, exactly the sum reported by the three tasks."

## 4:45–5:00 — Closing

[Screen: the project tree, or `README.md`.]

"There is also an optional interactive console, available from the second run
configuration, where you can add visitors, run cycles, inspect and save the park. The
code, design notes and backup tests are in the repository. Thank you for watching."

---

## Before recording

- Run `F5` once: the eight parts end automatically, with no input.
- Keep the terminal visible and the font large.
- Show the code you mention, not only the slides.
- Stay under five minutes; cut the last sentence of the collections section first if
  you run long.
- Upload to OneDrive and put the shareable link in the submission comments.
