package lightup;

import java.util.ArrayList;
import java.util.List;

public class GameGraph {
    public static final int SIZE = 8;
    private Cell[][] grid;
    private List<Cell> whiteCells;
    private List<Cell> numberedBlocks;

    public GameGraph() {
        grid = new Cell[SIZE][SIZE];
        whiteCells = new ArrayList<>();
        numberedBlocks = new ArrayList<>();
        // Note: Schematic initialization would go here. For now, initializing empty board with some blocks.
        initializeEmptyBoard(); 
    }

    public GameGraph(String[][] schematic) {
        grid = new Cell[SIZE][SIZE];
        whiteCells = new ArrayList<>();
        numberedBlocks = new ArrayList<>();
        initializeFromSchematic(schematic);
    }

    private void initializeEmptyBoard() {
        // Simple initialization for demo purposes
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                createCell(r, c, Cell.Type.WHITE, -1);
            }
        }
        buildGraphConnections();
    }
    
    private void initializeFromSchematic(String[][] schematic) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                String code = schematic[r][c];
                Cell.Type type = Cell.Type.WHITE;
                int num = -1;
                
                if (code.equals("B")) {
                    type = Cell.Type.BLOCK;
                } else if (code.matches("\\d")) {
                    type = Cell.Type.NUMBERED_BLOCK;
                    num = Integer.parseInt(code);
                }
                
                createCell(r, c, type, num);
            }
        }
        buildGraphConnections();
    }

    private void createCell(int r, int c, Cell.Type type, int num) {
        Cell cell = new Cell(r, c, type, num);
        grid[r][c] = cell;
        if (type == Cell.Type.WHITE) {
            whiteCells.add(cell);
        } else if (type == Cell.Type.NUMBERED_BLOCK) {
            numberedBlocks.add(cell);
        }
    }

    public Cell getCell(int r, int c) {
        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) {
            return null;
        }
        return grid[r][c];
    }
    
    public List<Cell> getWhiteCells() {
        return whiteCells;
    }
    
    public List<Cell> getNumberedBlocks() {
        return numberedBlocks;
    }

    /**
     * Builds the "Line of Sight" graph edges.
     * Connects white cells that can see each other.
     */
    private void buildGraphConnections() {
        // Clear existing
        for (Cell cell : whiteCells) {
            cell.getVisibleNeighbors().clear();
            cell.getPhysicalNeighbors().clear(); // Reset 
        }

        // 1. Physical Neighbors (Adjacency) for Blocks & Logic
        // This is strictly N, S, E, W
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};
        
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Cell current = grid[r][c];
                for (int i = 0; i < 4; i++) {
                    Cell neighbor = getCell(r + dr[i], c + dc[i]);
                    if (neighbor != null) {
                        current.addPhysicalNeighbor(neighbor);
                    }
                }
            }
        }

        // 2. Visible Neighbors (Graph Edges for White Cells)
        // Two white cells are connected if they are in same row/col with no blocks between.
        // We can iterate every white cell and cast rays, or iterate lines.
        // Iterating lines is more efficient.
        
        // Rows
        for (int r = 0; r < SIZE; r++) {
            List<Cell> segment = new ArrayList<>();
            for (int c = 0; c < SIZE; c++) {
                Cell cell = grid[r][c];
                if (cell.type == Cell.Type.WHITE) {
                    segment.add(cell);
                } else {
                    // Block hit: connect all in segment
                    connectClique(segment);
                    segment.clear();
                }
            }
            connectClique(segment); // End of row
        }

        // Columns
        for (int c = 0; c < SIZE; c++) {
            List<Cell> segment = new ArrayList<>();
            for (int r = 0; r < SIZE; r++) {
                Cell cell = grid[r][c];
                if (cell.type == Cell.Type.WHITE) {
                    segment.add(cell);
                } else {
                    connectClique(segment);
                    segment.clear();
                }
            }
            connectClique(segment); // End of col
        }
    }

    /**
     * Helper to connect all cells in a list to each other (Clique).
     * Since graph is unweighted and we just need "Visible from X", 
     * adding everyone in the segment to everyone else's neighbor list works.
     * Note: A cell is visible to itself in this logic for lighting purposes (placing a bulb lights itself),
     * OR we can handle self-lighting separately.
     * The prompt says "Edges... if placing a bulb at A lights B".
     * Usually A lights A. Let's include A in A's visible list or handle it explicitly. 
     * Let's include self for easier "update all affected" logic.
     */
    private void connectClique(List<Cell> segment) {
        if (segment.isEmpty()) return;
        for (int i = 0; i < segment.size(); i++) {
            for (int j = 0; j < segment.size(); j++) {
                // If we want reflexive edges (A lights A):
                 Cell u = segment.get(i);
                 Cell v = segment.get(j);
                 // Avoid duplicates if we process rows then cols (intersection is self)
                 // But rows and cols are orthogonal, so duplicates only happen for self.
                 if (!u.getVisibleNeighbors().contains(v)) {
                     u.addVisibleNeighbor(v);
                 }
            }
        }
    }
}
