# How to Run Competitive Light Up (Akari)

## Prerequisites
- **Java Development Kit (JDK)**: You must have Java installed (version 8 or higher recommended).
- Ensure `javac` and `java` are in your system PATH.

## Running the Game

### Option 1: Use the Script (Windows)
1.  Navigate to the project folder: `C:\Users\Tejas Shrivastava\.gemini\antigravity\scratch\light_up_game`
2.  Double-click `run_game.bat`.

### Option 2: Command Line
Open a terminal in the project folder and run:

```bash
# Create bin directory
mkdir bin

# Compile
javac -d bin src/lightup/*.java

# Run
java -cp bin lightup.Main
```

## Structure
- `src/lightup/`: Source code.
- `bin/`: Compiled classes (created after compilation).
