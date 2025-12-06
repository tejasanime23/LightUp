package lightup;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class LightUpGui extends JFrame {
    private static final int BOARD_SIZE = 8;
    private final JPanel boardPanel;
    private final JButton[][] gridButtons;
    private final JLabel statusLabel;
    private LightUpGame game;
    private final JButton newGameButton;
    private final JButton aiMoveButton;

    public LightUpGui() {
        super("Light Up (Akari)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 850);
        setLayout(new BorderLayout());

        // Top Control Panel
        JPanel controlsPanel = new JPanel();
        newGameButton = new JButton("New Game");
        aiMoveButton = new JButton("AI Move (Player 2)");
        statusLabel = new JLabel("Welcome! Player 1's Turn.");
        
        newGameButton.addActionListener(e -> startNewGame());
        aiMoveButton.addActionListener(e -> performAiMove());
        
        controlsPanel.add(newGameButton);
        controlsPanel.add(aiMoveButton);
        controlsPanel.add(statusLabel);
        add(controlsPanel, BorderLayout.NORTH);

        // Center Grid Panel
        boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(BOARD_SIZE, BOARD_SIZE));
        gridButtons = new JButton[BOARD_SIZE][BOARD_SIZE];
        
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                JButton btn = new JButton();
                gridButtons[r][c] = btn;
                final int fr = r;
                final int fc = c;
                btn.addActionListener(e -> handleCellClick(fr, fc));
                btn.setFont(new Font("Arial", Font.BOLD, 24));
                btn.setFocusPainted(false);
                boardPanel.add(btn);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Initialize First Game
        startNewGame();
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startNewGame() {
        // 1. Generate new Random Schema
        String[][] schematic = PuzzleGenerator.generateRandomSchematic(BOARD_SIZE);
        
        // 2. Initialize Logic
        GameGraph graph = new GameGraph(schematic);
        game = new LightUpGame(graph);
        
        statusLabel.setText("New Game Started. Player 1 (You) vs AI.");
        statusLabel.setForeground(Color.BLACK);
        updateBoardUi();
    }

    private void handleCellClick(int r, int c) {
        // Player Attempt
        LightUpGame.MoveResult result = game.placeBulb(r, c, 1);
        
        if (result == LightUpGame.MoveResult.SUCCESSFUL_MOVE) {
            statusLabel.setText("Bulb placed at (" + r + ", " + c + "). AI's turn next?");
            updateBoardUi();
        } else if (result == LightUpGame.MoveResult.WIN_FOR_CURRENT_PLAYER) {
            updateBoardUi();
            statusLabel.setText("YOU WIN! Congratulations!");
            statusLabel.setForeground(new Color(0, 150, 0));
            JOptionPane.showMessageDialog(this, "You Win!");
        } else {
            statusLabel.setText("Invalid Move! Check rules (Lit? Seen? Block constraint?)");
            statusLabel.setForeground(Color.RED);
            // Flash effect?
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void performAiMove() {
        if (statusLabel.getText().contains("WIN")) return;

        statusLabel.setText("Computer Thinking...");
        // Use SwingWorker to not freeze UI if AI were slow (it's fast here, but good practice)
        Timer t = new Timer(100, e -> {
            LightUpGame.MoveResult result = game.computerAiMove();
            updateBoardUi();
            
            if (result == LightUpGame.MoveResult.WIN_FOR_CURRENT_PLAYER) {
                statusLabel.setText("Computer WINS! Better luck next time.");
                statusLabel.setForeground(Color.RED);
                JOptionPane.showMessageDialog(this, "Computer Wins!");
            } else if (result == LightUpGame.MoveResult.INVALID_MOVE) {
                 statusLabel.setText("Computer cannot move! Stalemate?");
            } else {
                statusLabel.setText("Computer placed a bulb. Your turn.");
                statusLabel.setForeground(Color.BLACK);
            }
        });
        t.setRepeats(false);
        t.start();
    }

    private void updateBoardUi() {
        GameGraph graph = game.getGraph();
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Cell cell = graph.getCell(r, c);
                JButton btn = gridButtons[r][c];
                
                // Reset Style
                btn.setText("");
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLACK);
                btn.setEnabled(true);
                
                if (cell.type == Cell.Type.BLOCK) {
                    btn.setBackground(Color.BLACK);
                    btn.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                } else if (cell.type == Cell.Type.NUMBERED_BLOCK) {
                    btn.setBackground(Color.BLACK);
                    btn.setForeground(Color.WHITE);
                    btn.setText(String.valueOf(cell.blockNumber));
                } else {
                    // White Cell logic
                    if (cell.hasBulb()) {
                        btn.setBackground(Color.YELLOW);
                        btn.setText("💡"); // Emoji Bulb or "@"
                        btn.setForeground(Color.BLACK);
                    } else if (cell.isLit()) {
                        btn.setBackground(new Color(255, 255, 200)); // Light Yellow
                    } else {
                        btn.setBackground(Color.WHITE);
                    }
                }
            }
        }
    }
}
