# Fleet Management

CSC120 project by Cesur Ertekin. Tracks what each boat of the Coconut Grove
Sailing Club cost to buy and to maintain. The club may not spend more on a
boat than it cost to buy.

## Folders

| Folder   | Contents                                              |
|----------|-------------------------------------------------------|
| `design` | Object-oriented analysis and design document          |
| `src`    | `FleetManagement.java` (main class) and `Boat.java`   |
| `doc`    | Javadoc web pages, start at `doc/index.html`          |

## Running

The project opens in IntelliJ with two run configurations:

1. **FleetManagement (initialize from CSV)** has the program argument
   `FleetData.csv`. It loads the fleet from the CSV file, and saves it in
   `FleetData.db` on exit.
2. **FleetManagement (normal)** has no program argument. It loads the fleet
   from `FleetData.db`.

From a terminal in the project folder:

```
javac -d out src/*.java
java -cp out FleetManagement FleetData.csv
java -cp out FleetManagement
```
