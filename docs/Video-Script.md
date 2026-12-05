# Video plan (maximum five minutes)

A Chinese spoken script for the same recording is in `视频文案.md`; use that one if
you present in Chinese. This file is the short English plan.

This plan lists what to show and in which order. It is a rehearsal guide, not a
script to read out, and the video must be recorded by the student. The brief asks
for two things: each of the four pillars of object-oriented programming with a
place in the code and a reason for using it there, and the collections that were
used and why.

Keep the code open in VS Code, have a terminal ready with the program already
compiled, and rehearse the run once so the console output is familiar.

| Time | Show | Say |
| --- | --- | --- |
| 0:00 - 0:25 | `README.md` and the project tree | What the system is: a theme park backbone with staff, visitors, rides, shows, a waiting line, a history, a backup and concurrent running. Run `java -cp bin AssignmentTwo` and let the Part 1 heading appear. |
| 0:25 - 1:10 | `Person.java` constructor and `Visitor.java` | **Encapsulation.** The fields are `private final`, every value is checked once in the constructor, there are no setters, so an object can never be put into an invalid state. Point at `checkIdentifier`, `checkName` and `checkAge`. Then point at the Part 1 console line that rejects the identifier `12a3`. |
| 1:10 - 1:55 | `Attraction.java` class declaration, then `Ride.java` and `Show.java` | **Inheritance.** `Attraction` holds the identifier, name, waiting line, history, operator, batch size and cycle count once; `Ride` and `Show` extend it. `Person` is the same idea for staff and visitors. Show that `Show` adds only a duration and its own run rule. |
| 1:55 - 2:45 | `Attraction.runCycle()`, `Ride.checkCycleAllowed()`, `Show.checkCycleAllowed()` | **Polymorphism.** `runCycle` is `final` and calls `checkCycleAllowed`, so the same call behaves differently for a ride and a show. Show the console: the ride refuses when the line is empty, the show performs to an empty house. Then show `Staff.performInspection(Inspectable)` and the `Inspectable[]` loop in Part 2, where one call inspects a ride and a toilet. |
| 2:45 - 3:20 | `Inspectable.java` and `abstract class Attraction` | **Abstraction.** `Attraction` is abstract, so there is no "generic attraction"; `Inspectable` hides the difference between a ride and a toilet behind five methods. Explain that a show is not inspectable, which is why it does not implement the interface. |
| 3:20 - 4:20 | `Attraction` fields, `ThemePark` fields, `VisitorNameComparator` | **Collections.** `ArrayDeque` for the waiting line because it is first in, first out and the line has no limit; `ArrayList` for the history because the same visitor may appear again and order matters; `HashSet` for distinct visitors because equality is the identifier; `LinkedHashMap` for a one-step lookup by identifier; `Comparable` for age and `Comparator` for name then identifier. Point at each declaration and at `Collections.sort`. |
| 4:20 - 4:55 | `AssignmentTwo.AttractionCycleTask` and the Part 8 output | **Concurrency.** Three attractions run on a fixed pool of three threads; each task adds its served visitors to the park-wide `AtomicInteger`; the main thread waits with `awaitTermination` and then reports the total. Point at the interleaved output and at "the park-wide tally and the task total match: true". |
| 4:55 - 5:00 | The terminal | Close with one sentence: the design keeps the shared state in one place, the differences in the subclasses, and the park-wide total safe across threads. |

## Practical advice

- The limit is five minutes. If a section runs long, shorten the inheritance
  section, not the collections or the concurrency section, because the brief names
  those explicitly.
- Do not read this document aloud. Point at the code and explain it in your own
  words, because the assessor may ask follow-up questions about anything that is
  said.
- Record in one take if possible. The console output is deterministic, so a second
  take looks the same.
- Upload to OneDrive and create a shareable link, then paste that link into the
  submission comments.
- Keep the recording under five minutes; a longer video is a marking risk even when
  the content is good.
