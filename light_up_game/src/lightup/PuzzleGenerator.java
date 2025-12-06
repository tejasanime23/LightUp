package lightup;

import java.util.Random;

public class PuzzleGenerator {
    private static final Random random = new Random();

    /**
     * Generates a random NxN schematic for the Light Up game.
     * Guaranteed to return a valid schematic structure, but not necessarily a solvable puzzle.
     * 
     * @param size The size of the grid (e.g., 8)
     * @return String[][] representing the grid schematic
     */
    public static String[][] generateRandomSchematic(int size) {
        String[][] schematic = new String[size][size];
        
        // Probability of a cell being a block (20% chance)
        double blockProbability = 0.20;
        
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (random.nextDouble() < blockProbability) {
                    // It's a block. Randomly decide if it's numbered or not.
                    // 50% chance of being numbered if it is a block
                    if (random.nextBoolean()) {
                        // Random number 0-4
                        int num = random.nextInt(5); 
                        schematic[r][c] = String.valueOf(num);
                    } else {
                        schematic[r][c] = "B";
                    }
                } else {
                    // It's a white cell
                    schematic[r][c] = ".";
                }
            }
        }
        
        return schematic;
    }
}
