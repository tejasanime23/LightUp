package lightup;

import java.util.ArrayList;
import java.util.List;

public class Cell {
    public enum Type {
        WHITE,
        BLOCK,
        NUMBERED_BLOCK
    }

    public final int row;
    public final int col;
    public final Type type;
    public final int blockNumber; // -1 if not numbered

    // State
    private boolean hasBulb;
    private boolean isLit;
    private int lightIntensity; // Number of bulbs currently lighting this cell

    // Graph Edges: Cells visible from this cell (Constraint 2 & Lighting)
    // We store this as a direct adjacency list for the graph model.
    private List<Cell> visibleNeighbors;
    
    // For Blocks: Adjacent neighbors (N, S, E, W) regardless of visibility
    private List<Cell> physicalNeighbors;

    public Cell(int row, int col, Type type, int blockNumber) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.blockNumber = blockNumber;
        this.visibleNeighbors = new ArrayList<>();
        this.physicalNeighbors = new ArrayList<>();
        this.hasBulb = false;
        this.isLit = false;
        this.lightIntensity = 0;
    }

    public boolean hasBulb() {
        return hasBulb;
    }

    public void setHasBulb(boolean hasBulb) {
        this.hasBulb = hasBulb;
    }

    public boolean isLit() {
        return isLit;
    }

    public void setLit(boolean lit) {
        isLit = lit;
    }

    public int getLightIntensity() {
        return lightIntensity;
    }

    public void addLightIntensity(int delta) {
        this.lightIntensity += delta;
        // If intensity > 0, it is lit. If 0, not lit.
        this.isLit = (this.lightIntensity > 0);
    }

    public List<Cell> getVisibleNeighbors() {
        return visibleNeighbors;
    }

    public void addVisibleNeighbor(Cell neighbor) {
        this.visibleNeighbors.add(neighbor);
    }
    
    public List<Cell> getPhysicalNeighbors() {
        return physicalNeighbors;
    }

    public void addPhysicalNeighbor(Cell neighbor) {
        this.physicalNeighbors.add(neighbor);
    }

    @Override
    public String toString() {
        return String.format("Cell(%d,%d)[%s]", row, col, type);
    }
}
