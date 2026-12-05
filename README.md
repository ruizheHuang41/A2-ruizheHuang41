# A2-ruizheHuang41 - Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming, Assessment 2.

This project is the backbone of a theme park attraction and visitor management
system, written in Java. The park employs staff who operate rides and shows,
admits visitors who queue for them, serves those visitors in cycles, records who
has been served, saves the state of the park to a file and reads it back, and runs
several attractions at the same time.

There is no user interface and no real staff or visitors ever interact with it.
The `main` method is a scripted demonstration: it creates the objects, exercises
every part of the system and prints a clear message for every action, so the
console output is the only window into the running system.

## Project structure

```text
A2-ruizheHuang41/
|-- .vscode/                        VS Code settings and the run configuration
|-- docs/
|   |-- Design-Decisions.md         Answers to the design considerations of Parts 1-8
|   |-- 代码设计思路.md              Chinese design notes for the whole code base
|   |-- 代码设计思路.docx            Word version of the same design notes
|   |-- Assessment-Checklist.md     Every brief requirement mapped to its code and output
|   |-- Video-Script.md             A five minute plan for the OOP video
|   |-- Video-Script-English.md     Full English narration script for the video
|   |-- 视频文案.md                  Chinese spoken script for the same video
|   |-- Submission-Comments.md      The text that is pasted into the submission comments
|   `-- demonstration-output.txt    The console output of one complete run
|-- src/
|   |-- AssignmentTwo.java          Starts the program and runs the eight part demonstration
|   |-- Person.java                 The details that staff and visitors share (abstract)
|   |-- Staff.java                  A member of staff, who can operate and inspect
|   |-- Visitor.java                A visitor, ordered by age and equal by identifier
|   |-- Inspectable.java            The contract for anything that staff can inspect
|   |-- Attraction.java             The shared attraction machinery (abstract)
|   |-- Ride.java                   A ride, which runs only when somebody is waiting
|   |-- Show.java                   A show, which performs even to an empty house
|   |-- Toilet.java                 A facility that can be inspected but is not an attraction
|   |-- VisitorNameComparator.java  Orders visitors by name and then by identifier
|   |-- ThemePark.java              Holds every attraction and counts distinct visitors
|   |-- ParkFileStore.java          Saves the park to a text file and reads it back
|   |-- ParkRestoreResult.java      Reports what a restore attempt managed to rebuild
|   `-- InteractiveConsole.java     The optional menu that reads choices from the keyboard
|-- .wakatime-project               The project name that WakaTime records
|-- README.md
`-- A2-ruizheHuang41.zip            The file that is uploaded to MySCU
```

## How to run the program in VS Code

1. Open the folder `A2-ruizheHuang41` in VS Code with `File > Open Folder`.
2. Open `src/AssignmentTwo.java`.
3. Press `F5`, or click the `Run` button above the `main` method.
4. The demonstration runs from Part 1 to Part 8 and then ends.

The `.vscode/launch.json` file already points to the `AssignmentTwo` class, so
`F5` works without any further setup.

## How to run the program in a terminal

```bat
javac --release 17 -encoding UTF-8 -d bin src\*.java
java -cp bin AssignmentTwo
```

To open the optional interactive console directly, run:

```bat
java -cp bin AssignmentTwo interactive
```

The program needs Java 17 or newer. The sources are compiled for Java 17 with JDK
26, so the classes also run on the Java 25 runtime that the VS Code debugger uses.

### If the program does not run

VS Code compiles Java files with its own compiler and can leave a stale class in
`bin` after a source file changes, which shows up as an `Unresolved compilation
problem` at run time. Two files avoid this entirely:

- `build.bat` deletes `bin` and compiles every source file with `javac`;
- `run.bat` calls `build.bat` and then runs `AssignmentTwo`.

Double-click `run.bat` to build and run without VS Code, or run it from a terminal
with `run.bat interactive` to open the menu directly. The two VS Code launch
configurations also run the `javac build` task before they start, so `F5` now
rebuilds cleanly every time.

## How the classes work together

| Class | Responsibility |
| --- | --- |
| `Person` | Abstract parent of every person. Stores a digits-only identifier, a name and an age, checks every value once in the constructor and offers read-only getters. |
| `Visitor` | A person with a ticket type. Equal by identifier, ordered by age, and able to use a default ticket type. |
| `Staff` | A person with a role. Operates attractions and inspects anything that honours the `Inspectable` contract. |
| `Inspectable` | The shared contract: start an inspection, record its result, finish and reopen, report whether the item is open, and report its status. |
| `Attraction` | Abstract parent of every attraction. Owns the waiting line, the visit history, the operator, the batch size and the cycle count, and runs one cycle for every kind in one place. |
| `Ride` | An attraction that runs only when it is open and somebody is waiting, and that can be inspected. |
| `Show` | An attraction that performs even when nobody is waiting, and that is not inspectable. |
| `Toilet` | A facility that is not an attraction but can be inspected through the same contract as a ride. |
| `VisitorNameComparator` | Orders visitors by name and then by identifier, independently of the age ordering in `Visitor`. |
| `ThemePark` | Holds the attractions in a map keyed by identifier, reports how busy each one is, and counts the distinct visitors across the park. |
| `ParkFileStore` | Writes the park to one text file and reads it back, reporting a missing file or a malformed line instead of crashing. |
| `ParkRestoreResult` | Carries the rebuilt park together with the number of attractions, visitors and skipped lines. |
| `InteractiveConsole` | The optional menu-driven console: shows the attractions, adds visitors, runs cycles, assigns operators, inspects rides and toilets, shows statistics, saves and restores. |
| `AssignmentTwo` | Creates the objects and runs the scripted demonstration of all eight parts. |

## The eight part demonstration

The `main` method prints the following sections:

1. **Part 1** - three staff members and four visitors, every detail printed,
   visitors ordered by age, two visitor objects that describe the same person
   compared, and an invalid identifier rejected.
2. **Part 2** - a ride, a show and a toilet; an operator assigned and removed;
   a ride inspected and shown to be closed during the inspection and open again
   afterwards; a toilet inspected through the same contract; a show shown not to
   be inspectable.
3. **Part 3** - three visitors joining a line, the line displayed, the visitor at
   the front removed, the line displayed again, and an empty line refusing to give
   up a visitor.
4. **Part 4** - five visits recorded, including the same visitor twice and two
   different visitors with the same name; the history searched, counted and
   displayed in service order, by age and by name then identifier.
5. **Part 5** - a ride and a show operated cycle by cycle, the line, the history
   and the cycle count shown before and after, the ride refusing to run for all
   three reasons, and the show performing to an empty house.
6. **Part 6** - three attractions registered, a duplicate identifier refused, one
   attraction found by its identifier, each attraction's seats reported, and the
   number of distinct visitors counted across the park.
7. **Part 7** - a park saved to a text file, the file read into a fresh park and
   compared value by value, then a missing file and a corrupted file handled
   without crashing.
8. **Part 8** - three attractions running at the same time on a pool of three
   worker threads, every one updating one park-wide tally, the main thread waiting
   for all of them, and the final total compared with the sum of the task results.

## The optional interactive console

The brief asks for a scripted demonstration with no user interface, and that is
what `AssignmentTwo` runs. Because the unit also asked for an interactive version,
`InteractiveConsole` adds an optional menu on top of the same park. It is opened
only when the program is started with the `interactive` argument, so the normal
run ends by itself and needs no keyboard input at all.

Open it in one of two ways:

- choose the second VS Code configuration, `Run AssignmentTwo (interactive)`, or
- run `java -cp bin AssignmentTwo interactive`.

The default configuration, `Run AssignmentTwo`, runs the eight parts and then ends
without asking for input.

The menu can show every attraction, show one attraction's waiting line and visit
history, add a visitor, run one cycle, assign or remove an operator, inspect a ride
or the toilet, show the park statistics, save the park and restore it. Every number
and every value is checked, so a mistyped value is reported and the menu asks
again. If the input ends, the console closes itself and the program ends normally.

## The collections and why they were chosen

| Job | Collection | Why |
| --- | --- | --- |
| Waiting line | `Deque<Visitor>` built on `ArrayDeque` | Visitors are served first in, first out, and the line has no fixed limit. Adding at the back and removing from the front are both constant time. |
| Visit history | `ArrayList<Visitor>` | The history grows without limit, keeps the order of service, and the same visitor may legitimately appear more than once. |
| Distinct visitors | `HashSet<Visitor>` | A set keeps each person only once, using the identifier-based `equals` and `hashCode` of `Visitor`. |
| Attraction lookup | `LinkedHashMap<String, Attraction>` | A map gives a single-step lookup from an identifier to its attraction, and the linked order keeps reports stable. |
| Ordering by age | `Comparable<Visitor>` | The natural ordering of a visitor is the age, with the identifier breaking ties. |
| Ordering by name | `Comparator<Visitor>` in `VisitorNameComparator` | A second, independent ordering: the name decides first and the identifier decides between visitors with the same name. |

## Saving and restoring the park

The park is saved to one text file. Every line is one record and the values are
separated by commas:

```text
ATTRACTION,RIDE,208,Wild Mouse,2,1,501,Dana Lee,34,Ride Operator,-
QUEUE,208,1009,Hana Sato,52,Annual Pass
HISTORY,208,1001,Mia Chen,22,Day Pass
ATTRACTION,SHOW,304,Fireworks,3,0,502,Omar Haddad,41,Show Host,20
QUEUE,304,1011,Emma Wilson,24,Day Pass
HISTORY,304,1003,Ava Nguyen,19,Day Pass
```

The file is written attraction by attraction, so the `QUEUE` and `HISTORY` lines of
an attraction always follow its `ATTRACTION` line. A ride writes `-` in the extra
value, a show writes the length of its performance.

The reader never lets a storage problem crash the program:

- a missing file is reported and the program carries on with an empty park,
- an unreadable file is reported in the same way,
- a malformed line is reported with its line number and skipped, and the rest of
  the park is still restored,
- every stream is opened in a `try-with-resources` statement, so the file is
  always closed.

## Running the park concurrently

Part 8 hands one task per attraction to a fixed pool of three worker threads. Each
task runs several cycles of its own attraction, adds the visitors that were served
to the park-wide `AtomicInteger`, and pauses briefly between cycles so the work of
the attractions overlaps. The main thread calls `shutdown()` and then
`awaitTermination(...)`, so it only reports the total after every task has
finished. The final total is compared with the sum of the values that the tasks
returned.

## What was tested

- `javac --release 17 -encoding UTF-8 -Xlint:all -d bin src\*.java` compiles with no warnings.
- One complete run is saved in `docs/demonstration-output.txt`.
- All ten round-trip comparisons in Part 7 report `MATCH`.
- The missing file and the corrupted file are both reported; the corrupted file
  keeps its one good attraction and skips the four bad lines.
- The concurrent run serves 12 visitors, and the park-wide tally equals the sum
  reported by the three tasks.
- The interactive console was driven with a scripted sequence: add a visitor, run
  a cycle, inspect a ride, save and restore. Invalid numbers and an invalid
  visitor identifier were reported and the menu continued.

## WakaTime

The WakaTime extension is installed in VS Code and this project has a
`.wakatime-project` file, so every heartbeat is recorded under the project name
`A2-ruizheHuang41`. Keep the folder open in VS Code while reading, editing and
running the code. To create the report that must be submitted, open the WakaTime
dashboard, choose the project `A2-ruizheHuang41`, set the date range to the
assessment period, and export it as `A2-ruizheHuang41-WakaTime.png` (or `.pdf`).

## GitHub

The project is a normal Git repository, and the repository for this assessment is
https://github.com/ruizheHuang41/A2-ruizheHuang41 (public). The usual workflow is:

```bat
git status
git add .
git commit -m "Describe the change in this commit"
git push
```

Write a short and clear message for every commit and commit after each small step,
so the history shows how the project grew. The repository is public, so the tutor
and the unit assessor can read it without an invitation.

## Submission checklist

- `A2-ruizheHuang41.zip` with the whole project (the zip already exists in this
  folder; `bin/` and the generated backup files are left out).
- The GitHub repository link in the submission comments.
- The WakaTime report, `A2-ruizheHuang41-WakaTime.png` or `.pdf`.
- The shareable OneDrive link to the five minute video.
- The declaration about the use of GenAI.
