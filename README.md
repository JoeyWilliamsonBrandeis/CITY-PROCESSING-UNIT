# City Processing Unit

A Java simulation of CPU scheduling, built as a course assignment on operating systems. Drivers stand in for CPU cores, vehicles for processes, and the dispatcher for the scheduler. The project is in two parts:

- **Part A:** a single driver (one core) and a dispatcher I wrote that decides which vehicle to drive next, with several scheduling policies.
- **Part B:** several drivers, each on its own thread, sharing a clock, a logbook, and tunnels. Everything shared has to be synchronized.

## How the city maps to an OS

| In the city | In an operating system |
|---|---|
| driver | CPU core |
| vehicle and its ID | process and its process ID |
| trip | process control block (PCB) |
| route, made of roads | program, made of CPU bursts |
| stop sign / red light / destination | yield / wait for I/O / exit |
| message to the dispatcher | interrupt |
| dispatcher / policy | scheduler / scheduling algorithm |
| ready line / waiting list | ready queue / wait queue |
| timer and time slice | hardware timer and quantum |
| clock that waits for every driver before the next tick | barrier |
| logbook written by every driver | shared buffer with a blocking `take()` |
| tunnel: up to 3 cars, or 1 truck | critical section guarding a shared resource |
| vehicle refused at a tunnel, then a green light | process blocked on a lock, then woken up |

## What I implemented

**Part A**
- `Dispatcher.java` and the scheduling policies in `dispatcher/policies/`: First In First Out, Round Robin, Shortest Next Stretch First, and VIP First.

**Part B**
- `driver/Clock.java`: a barrier-style clock that keeps every driver in step and runs alarms. [Describe your approach, e.g. `synchronized` with `wait()`/`notifyAll()`, or locks and conditions.]
- `logbook/Logbook.java`: a thread-safe logbook with a blocking `take()`. [Describe your approach.]
- `trip/Tunnel.java`: a shared road that holds one vehicle type at a time, at most 3 cars or 1 truck. A refused vehicle gets a `RED_LIGHT` message, and every waiting vehicle gets a `GREEN_LIGHT` message at the start of the next tick after one leaves. [Describe your approach.]

I used only `synchronized`, `wait()`/`notify()`, and the locks and conditions in `java.util.concurrent.locks`. I did not use thread-safe collections or other `java.util.concurrent` classes.

## Project structure

```
src/main/java
├── dispatcher/      Dispatcher and scheduling policies
├── driver/          Driver, Clock, Message
├── trip/            Trip, Route, Road, Tunnel, Location, Vehicle, stoppoints/
└── logbook/         Logbook, Event, EventType
src/test/java        tests for the clock, logbook, tunnel, dispatcher, policies,
                     drivers, and whole-city scenarios
```

## Building and testing

Requires Java 21 or newer and Maven.

```
mvn test                                                  # all tests
mvn test -Dtest=ClockTest                                 # one test class
mvn test -Dtest='TunnelTests$RaceConditionTests'          # one nested class
mvn test -Dtest='ClockTest$BasicTests#testRemoveWaiter'   # one test
```

Race conditions don't show up on every run, so I ran the full suite several times to check for flaky failures or deadlocks.
