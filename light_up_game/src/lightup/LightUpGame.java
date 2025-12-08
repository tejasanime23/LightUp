package lightup;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LightUpGame {
    public enum MoveResult {
        SUCCESSFUL_MOVE,
        INVALID_MOVE,
        WIN_FOR_CURRENT_PLAYER
    }

    private GameGraph graph;
    private int currentPlayer; // 1 = User, 2 = Computer
    private Random random;

    public LightUpGame(GameGraph graph) {
        this.graph = graph;
        this.currentPlayer = 1;
        this.random = new Random();
    }
    
    public GameGraph getGraph() {
        return graph;
    }

    /**
     * Algorithm 3. Core Algorithm Definition
     */
    public MoveResult placeBulb(int row, int col, int player) {
        Cell cell = graph.getCell(row, col);

        // 1. Input Validation
        // "Check if (row, col) is a valid white, unlit cell."
        // Also checking bounds (handled by getCell returning null)
        if (cell == null || cell.type != Cell.Type.WHITE || cell.hasBulb() || cell.isLit()) {
            // Note: Preventing placement on LIT cells is a prompt requirement ("Check if... unlit cell").
            return MoveResult.INVALID_MOVE;
        }

        // 2. Constraint 2 Check (Bulb-Seeing-Bulb)
        // Iterate through visible neighbors ( Graph Edges )
        for (Cell neighbor : cell.getVisibleNeighbors()) {
            if (neighbor.hasBulb() && neighbor != cell) { // Neighbor != cell check distinctness
                // Actually, if we included self in visibleNeighbors, checking self hasBulb is redundant because we checked above.
                // But checking others is critical.
                return MoveResult.INVALID_MOVE;
            }
        }

        // 3. Place Bulb (Tentative)
        cell.setHasBulb(true);

        // 4. Update Lighting (Provisional, needed for Constraint 3 if we count strictly)
        // Wait, step 5 says "revert". Let's apply lighting logically or just count.
        // Prompt Order: 3. Place Bulb, 4. Update Lighting, 5. Constraint 3 Check.
        // If Constraint 3 fails, we must REVERT both bulb and lighting.
        // So let's maintain a list of changes to revert easily.
        List<Cell> affectedCells = cell.getVisibleNeighbors();
        
        // Apply Lighting
        for (Cell affected : affectedCells) {
            affected.addLightIntensity(1);
        }

        // 5. Constraint 3 Check (Numbered Blocks)
        // Identify all numbered blocks adjacent to (row, col)
        boolean constraintViolated = false;
        
        for (Cell neighbor : cell.getPhysicalNeighbors()) {
            if (neighbor.type == Cell.Type.NUMBERED_BLOCK) {
                // Count adjacent bulbs
                int bulbCount = 0;
                for (Cell blockAdj : neighbor.getPhysicalNeighbors()) {
                    if (blockAdj.hasBulb()) {
                        bulbCount++;
                    }
                }
                
                if (bulbCount > neighbor.blockNumber) {
                    constraintViolated = true;
                    break;
                }
            }
        }

        if (constraintViolated) {
            // Revert
            cell.setHasBulb(false);
            for (Cell affected : affectedCells) {
                affected.addLightIntensity(-1);
            }
            return MoveResult.INVALID_MOVE;
        }

        // 6. Win Condition Check
        if (checkWinCondition()) {
            return MoveResult.WIN_FOR_CURRENT_PLAYER;
        }

        // 7. Return
        return MoveResult.SUCCESSFUL_MOVE;
    }

    private boolean checkWinCondition() {
        // Check Constraint 1: Is every white cell lit?
        for (Cell w : graph.getWhiteCells()) {
            if (!w.isLit()) return false;
        }

        // Check Constraint 3: Do ALL numbered blocks satisfy their exact count?
        for (Cell block : graph.getNumberedBlocks()) {
            int bulbCount = 0;
            for (Cell neighbor : block.getPhysicalNeighbors()) {
                if (neighbor.hasBulb()) {
                    bulbCount++;
                }
            }
            if (bulbCount != block.blockNumber) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Algorithm 4. Computer AI Strategy
     */
    public MoveResult computerAiMove() {
        // Priority 1: Forced Moves
        Move forcedMove = findForcedMove();
        if (forcedMove != null) {
            System.out.println("COMPUTER: Executing Forced Move at " + forcedMove.r + "," + forcedMove.c);
            return placeBulb(forcedMove.r, forcedMove.c, 2);
        }

        // Priority 2: Greedy Move
        Move greedyMove = findGreedyMove();
        if (greedyMove != null) {
             System.out.println("COMPUTER: Executing Greedy Move at " + greedyMove.r + "," + greedyMove.c);
            return placeBulb(greedyMove.r, greedyMove.c, 2);
        }

        // Priority 3: Random Move
        return makeRandomMove();
    }
    
    private static class Move {
        int r, c;
        Move(int r, int c) { this.r = r; this.c = c; }
    }

    private Move findForcedMove() {
        // 1. Check Numbered Blocks
        for (Cell block : graph.getNumberedBlocks()) {
            int currentBulbs = 0;
            List<Cell> validEmptyNeighbors = new ArrayList<>();
            
            for (Cell neighbor : block.getPhysicalNeighbors()) {
                if (neighbor.type == Cell.Type.WHITE) {
                    if (neighbor.hasBulb()) {
                        currentBulbs++;
                    } else if (isValidSimple(neighbor)) {
                         // Check valid empty white
                         validEmptyNeighbors.add(neighbor);
                    }
                }
            }
            
            int needed = block.blockNumber - currentBulbs;
            // If needed == valid_neighbors, we MUST place in all of them.
            // Return the first one as a move.
            if (needed > 0 && needed == validEmptyNeighbors.size()) {
                Cell fit = validEmptyNeighbors.get(0);
                return new Move(fit.row, fit.col);
            }
        }

        // 2. Check Unlit Cells (Must Light)
        for (Cell w : graph.getWhiteCells()) {
            if (!w.isLit()) {
                 // Find all valid sources that COULD light this cell
                 List<Cell> possibleSources = new ArrayList<>();
                 
                 // We need to check all cells in its visible line (clique)
                 // that are valid placement spots.
                 for (Cell sourceCandidate : w.getVisibleNeighbors()) {
                     if (!sourceCandidate.hasBulb() && isValidSimple(sourceCandidate)) {
                         // Double check: if we place it there, does it violate anything?
                         // efficient pre-check: isValidSimple only checks immediate bulb conflicts
                         // Full check might be expensive, but let's stick to logic:
                         // "can only be lit by placing a bulb in ONE specific... position"
                         possibleSources.add(sourceCandidate);
                     }
                 }
                 
                 if (possibleSources.size() == 1) {
                     Cell fit = possibleSources.get(0);
                     return new Move(fit.row, fit.col);
                 }
            }
        }
        
        return null;
    }

    private Move findGreedyMove() {
        Move bestMove = null;
        int maxLit = -1;

        // Try all valid moves
        for (Cell w : graph.getWhiteCells()) {
            if (isValidSimple(w)) {
                // Simulate
                int litCount = countLitChange(w);
                if (litCount > maxLit) {
                    maxLit = litCount;
                    bestMove = new Move(w.row, w.col);
                }
            }
        }
        return bestMove;
    }

    private MoveResult makeRandomMove() {
        List<Move> allValid = new ArrayList<>();
        for (Cell w : graph.getWhiteCells()) {
            if (isValidSimple(w)) {
                allValid.add(new Move(w.row, w.col));
            }
        }
        
        if (allValid.isEmpty()) {
            // Pass or resignation? Game rules say alternate. If no moves, stuck.
            // Assuming game over or pass. Returning INVALID to signal no move.
            return MoveResult.INVALID_MOVE; 
        }
        
        Move chosen = allValid.get(random.nextInt(allValid.size()));
        System.out.println("AI: Executing Random Move at " + chosen.r + "," + chosen.c);
        return placeBulb(chosen.r, chosen.c, 2);
    }

    // Helper: Validates if placement is "okay" regarding immediate constraints
    // Does NOT perform full state update/revert like placeBulb, just a check.
    private boolean isValidSimple(Cell target) {
        if (target.type != Cell.Type.WHITE || target.hasBulb() || target.isLit()) return false;
        
        // 1. Bulb-seeing-bulb
        for (Cell n : target.getVisibleNeighbors()) {
            if (n.hasBulb() && n != target) return false;
        }
        
        // 2. Numbered Block Overlap
        for (Cell neighbor : target.getPhysicalNeighbors()) {
            if (neighbor.type == Cell.Type.NUMBERED_BLOCK) {
                int count = 0;
                for (Cell blockAdj : neighbor.getPhysicalNeighbors()) {
                    if (blockAdj.hasBulb()) count++;
                }
                // If we add one, we exceed limit?
                if (count + 1 > neighbor.blockNumber) return false;
            }
        }
        return true;
    }

    // Helper: Count how many CURRENTLY UNLIT cells become lit if we place here
    private int countLitChange(Cell target) {
        // Assumption: target is valid
        int count = 0;
        for (Cell n : target.getVisibleNeighbors()) {
            if (!n.isLit()) {
                count++;
            }
        }
        return count;
    }
}
