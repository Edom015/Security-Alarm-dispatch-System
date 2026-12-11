# Security Alarm Dispatch System

A client-server Java application that simulates a security company's alarm
dispatch. A home alarm sends an intruder alert to a control room server, the
operator decides whether to dispatch a guard, and the guard reports each stage
of the response until the house is safe.

Built with Java sockets, multi-threading and Swing. Every event is saved with
a timestamp in a log file.

## The three programs
| Program | Role |
|---|---|
| `server` | Control room. Listens on port 4321, handles many clients at once, asks the operator whether to dispatch a guard, and logs every event |
| `home` | The house alarm. The code 1-3-2 arms and disarms it. Pressing Move while armed sends an alarm with the house address |
| `guard` | The guard's window. Polls the server every 3 seconds, shows the alarm address, and reports On my way, Arrived, Location save, Send backup and House is save |

## How it works
mermaid
sequenceDiagram
    participant H as Home
    participant S as Server
    participant G as Guard
    H->>S: "Home" + address (alarm)
    S->>S: Operator chooses Yes / No / Cancel
    G->>S: "Guard" (every 3 seconds)
    S-->>G: address, or "No alarms"
    G->>S: "Guard on his way"
    G->>S: "Guard arrived"
    G->>S: "Send backup" (optional)
    G->>S: "House is save"
    S->>S: Alarm cleared, ready for the next one


## How to run
Needs Java 8 or newer.

In NetBeans: open the project, then right-click and **Run File** on
`server.java`, then `home.java`, then `guard.java`.

From the command line:

javac -d out src/alarm/*.java
java -cp out alarm.server
java -cp out alarm.home
java -cp out alarm.guard

Run each of the last three in its own terminal.

## Try it
1. Start the server, then Home, then Guard
2. In Home press 1, 3, 2 so the alarm shows "Armed"
3. Press Move. The server asks "Must a guard be dispatched to the client?"
4. Click Yes. The Guard window shows the address within 3 seconds
5. Work through the guard buttons until "House is save"

See `sample_alarm_log.txt` for the log of a full run.

## Screenshots
![Home](screenshot-home.png)
![Operator popup](screenshot-popup.png)
![Guard](screenshot-guard.png)