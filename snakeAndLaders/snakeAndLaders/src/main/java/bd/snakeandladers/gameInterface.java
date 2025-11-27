package bd.snakeandladers;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;
import java.net.URL;

/**
 * Redesigned Snakes and Ladders Game Interface (Modern Dark Theme)
 */
public class gameInterface extends JFrame {

    // --- DESIGN CONSTANTS ---
    private static final Color DARK_BG = new Color(30, 30, 30);
    private static final Color LIGHT_TEXT = new Color(240, 240, 240);
    private static final Color ACCENT_COLOR = new Color(0, 150, 136); // Teal/Cyan accent
    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 18);
    private static final Font LOG_FONT = new Font("Monospaced", Font.PLAIN, 14); 
    private static final Font SQUARE_NUMBER_FONT = new Font("SansSerif", Font.ITALIC, 10); 
    private static final Font DICE_FONT = new Font("SansSerif", Font.BOLD, 48); 

    // --- GAME CONSTANTS ---
    private static final int BOARD_SIZE = 100;
    private static final int GRID_DIM = 10;
    private final Color[] PLAYER_COLORS = {Color.RED, Color.BLUE, new Color(34, 139, 34), Color.ORANGE};

    // --- INPUT CONSTANTS ---
    final int MAX_PLAYER = 4;
    final int QUESTION_MESSAGE = 3;
    final static int ERROR_MESSAGE = 0;

    // --- GAME STATE ---
    int numberOfPlayers;
    private String[] playerNames; 
    private int[] playerPositions;
    private int currentPlayerIndex = 0;
    private final Random random = new Random();

    // --- GAME MAP (Snakes and Ladders) ---
    private final Map<Integer, Integer> jumpMap = new HashMap<>();

    // --- UI COMPONENTS ---
    private Image backgroundImage;
    private JPanel boardPanel;
    private JPanel controlPanel; // Main panel for controls (now WEST)
    private JButton rollButton;
    private JLabel diceDisplayLabel; 
    private JLabel gameLogLabel; 
    private JLabel[] squareLabels;
    private JLabel[] playerTokens;
    private JLabel[] playerStatusIndicators; // Labels for player positions in the status list

    public gameInterface() {
        startGameSetup();
    }

    private void startGameSetup() {
        // 1. Reset frame properties for new games (if looping)
        if (boardPanel != null) {
            getContentPane().removeAll();
            revalidate();
            repaint();
        }

        // Reset player state
        playerNames = null;
        playerPositions = null;
        currentPlayerIndex = 0;

        // --- 1. Load Background Image ---
        try {
            // NOTE: Ensure 'src/snakef.jpeg' is accessible in your file system!
            URL imageURL = new File("src/snakef.jpeg").toURI().toURL();
            if (imageURL != null) {
                backgroundImage = ImageIO.read(imageURL);
            }
        } catch (IOException e) {
            System.err.println("Error loading board image: " + e.getMessage());
            backgroundImage = null;
        }

        // --- 2. Player Count Input (1st Dialog) ---
        String question = JOptionPane.showInputDialog(this, "Enter the number of players (2-4) :", "Start Game", QUESTION_MESSAGE);

        try {
            numberOfPlayers = Integer.parseInt(question);
            if (numberOfPlayers <= 1 || numberOfPlayers > MAX_PLAYER) {
                JOptionPane.showMessageDialog(this, "Invalid number of players. Must be between 2 and 4.", "Error", ERROR_MESSAGE);
                System.exit(0);
            }
        } catch (NumberFormatException | NullPointerException e) {
            System.exit(0); 
            return;
        }

        // --- 3. Player Name Input (2nd Dialog) ---
        if (!getNamesFromUser()) {
            System.exit(0); 
            return;
        }

        // --- 4. Setup Game Map ---
        setupJumpMap();

        // --- 5. Setup Main Frame ---
        setTitle("Snakes & Ladders "); 
        setLayout(new BorderLayout(15, 15)); 
        
        setSize(950, 700); 
        getContentPane().setBackground(DARK_BG); 

        // --- 6. Initialize Game UI and State ---
        initializeGame(numberOfPlayers);

        setLocationRelativeTo(null);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private boolean getNamesFromUser() {
        playerNames = new String[numberOfPlayers];

        JPanel panel = new JPanel(new GridLayout(numberOfPlayers, 2, 5, 5));
        JTextField[] nameFields = new JTextField[numberOfPlayers];

        for (int i = 0; i < numberOfPlayers; i++) {
            nameFields[i] = new JTextField(15);
            panel.add(new JLabel("Player " + (i + 1) + " (Token " + (i + 1) + "):"));
            panel.add(nameFields[i]);
        }

        int option = JOptionPane.showConfirmDialog(this, panel,
                "Enter Player Names", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            for (int i = 0; i < numberOfPlayers; i++) {
                String name = nameFields[i].getText().trim();
                playerNames[i] = name.isEmpty() ? "Player " + (i + 1) : name;
            }
            return true;
        }
        return false; 
    }

    private void setupJumpMap() {
        // Ladders (Climb Up: Start -> End)
        jumpMap.put(21, 58);
        jumpMap.put(63, 82);
        jumpMap.put(7, 36);

        jumpMap.put(54, 89);
        jumpMap.put(31, 51);
        jumpMap.put(34, 84);


        // Snakes (Slide Down: Head -> Tail)
        jumpMap.put(33, 5);
        jumpMap.put(56, 20);
        jumpMap.put(34, 84);
        jumpMap.put(7, 36);
        jumpMap.put(66, 12);
        jumpMap.put(96, 72);
        
    }

    private void initializeGame(int num) {
        playerPositions = new int[num];
        playerTokens = new JLabel[num];
        playerStatusIndicators = new JLabel[num]; 
        currentPlayerIndex = 0;

        for (int i = 0; i < num; i++) {
            playerPositions[i] = 1;
        }

        // --- Board Panel (Center) ---
        boardPanel = new JPanel(new GridLayout(GRID_DIM, GRID_DIM)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(230, 255, 230)); 
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        boardPanel.setBorder(null);
        squareLabels = new JLabel[BOARD_SIZE];
        initializeBoardGUI(); 
        add(boardPanel, BorderLayout.CENTER);

        // --- Control Panel (WEST SIDE) ---
        controlPanel = new JPanel(new BorderLayout(10, 15)); 
        controlPanel.setBackground(DARK_BG);
        controlPanel.setBorder(new EmptyBorder(15, 15, 15, 15)); 
        
        // 1. NORTH SECTION: Player Status List
        JPanel playerListContainer = new JPanel(new BorderLayout());
        playerListContainer.setBackground(DARK_BG);
        playerListContainer.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(ACCENT_COLOR, 1),
            "CURRENT POSITIONS", 
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            LIGHT_TEXT));

        JPanel playerListPanel = new JPanel();
        playerListPanel.setLayout(new BoxLayout(playerListPanel, BoxLayout.Y_AXIS));
        playerListPanel.setBackground(DARK_BG);

        for (int i = 0; i < num; i++) {
            // Status indicator: "1. PlayerName: Pos X"
            JLabel status = new JLabel(String.format("%d. %s: Pos 1", i + 1, playerNames[i]));
            status.setFont(new Font("Arial", Font.PLAIN, 16));
            status.setForeground(PLAYER_COLORS[i]);
            status.setAlignmentX(Component.LEFT_ALIGNMENT);
            playerStatusIndicators[i] = status; 
            playerListPanel.add(status);
            playerListPanel.add(Box.createVerticalStrut(10)); 
        }

        playerListContainer.add(playerListPanel, BorderLayout.NORTH);
        controlPanel.add(playerListContainer, BorderLayout.NORTH); 

        // 2. CENTER SECTION: Roll Control (Dice and Roll Button)
        JPanel controlArea = new JPanel();
        controlArea.setLayout(new BoxLayout(controlArea, BoxLayout.Y_AXIS));
        controlArea.setBackground(DARK_BG);
        controlArea.setBorder(new EmptyBorder(30, 0, 30, 0)); 

        // Dice Display 
        diceDisplayLabel = new JLabel("", SwingConstants.CENTER); 
        diceDisplayLabel.setFont(DICE_FONT); 
        diceDisplayLabel.setForeground(LIGHT_TEXT); 
        diceDisplayLabel.setHorizontalAlignment(SwingConstants.CENTER);
        diceDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        diceDisplayLabel.setPreferredSize(new Dimension(100, 100)); 
        diceDisplayLabel.setMinimumSize(new Dimension(100, 100));
        diceDisplayLabel.setMaximumSize(new Dimension(100, 100));
        diceDisplayLabel.setBackground(new Color(45, 45, 45)); 
        diceDisplayLabel.setOpaque(true);
        diceDisplayLabel.setBorder(new LineBorder(ACCENT_COLOR, 3, true)); 
        
        diceDisplayLabel.setIcon(null); 
        
        controlArea.add(diceDisplayLabel);
        controlArea.add(Box.createVerticalStrut(20));

        // Roll Button (Stylized)
        rollButton = new JButton("ROLL DICE");
        rollButton.setFont(BUTTON_FONT);
        rollButton.setForeground(DARK_BG);
        rollButton.setBackground(ACCENT_COLOR);
        rollButton.setFocusPainted(false);
        rollButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        rollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollButton.addActionListener(this::handleRoll);
        controlArea.add(rollButton);

        controlPanel.add(controlArea, BorderLayout.CENTER); 

        // 3. SOUTH SECTION: Game Log Label (Game Log)
        gameLogLabel = new JLabel(); 
        gameLogLabel.setFont(LOG_FONT); 
        gameLogLabel.setForeground(LIGHT_TEXT);
        gameLogLabel.setBackground(new Color(40, 40, 40));
        gameLogLabel.setOpaque(true);
        gameLogLabel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(Color.GRAY, 1),
                "GAME LOG",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.ITALIC, 12),
                Color.GRAY));
        gameLogLabel.setHorizontalAlignment(SwingConstants.LEFT);
        gameLogLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        controlPanel.add(gameLogLabel, BorderLayout.SOUTH);

        // Add the control panel to the WEST side of the JFrame
        add(controlPanel, BorderLayout.WEST); 

        // Initialize Player Tokens
        for (int i = 0; i < numberOfPlayers; i++) {
            final int tokenSize = 35;
            final int index = i;

            JLabel token = new JLabel(String.valueOf(i + 1)) {
                @Override
                protected void paintComponent(Graphics g) {
                    // Draw the token circle
                    g.setColor(new Color(PLAYER_COLORS[index].getRed(), PLAYER_COLORS[index].getGreen(), PLAYER_COLORS[index].getBlue(), 240));
                    g.fillOval(0, 0, getWidth(), getHeight());

                    // Draw white border
                    g.setColor(Color.WHITE);
                    g.drawOval(0, 0, getWidth() - 1, getHeight() - 1);

                    // Draw the token number (1, 2, 3, etc.)
                    super.paintComponent(g);
                }
            };
            token.setHorizontalAlignment(SwingConstants.CENTER);
            token.setForeground(Color.WHITE);
            token.setFont(new Font("Arial", Font.BOLD, 14));
            token.setPreferredSize(new Dimension(tokenSize, tokenSize));

            playerTokens[i] = token;
        }

        updateBoardGUI();
        updateLog(String.format("Game started! It's %d. %s's turn. Roll to begin!", currentPlayerIndex + 1, playerNames[currentPlayerIndex]));
        
        revalidate();
        repaint();
    }

    private void initializeBoardGUI() {
        for (int visualIndex = 0; visualIndex < BOARD_SIZE; visualIndex++) {

            int gameSquare = getGameSquare(visualIndex);

            JLabel square = new JLabel("", SwingConstants.CENTER);
            square.setOpaque(false);
            square.setBorder(null);

            // Add the square number (subtly)
            JLabel numberLabel = new JLabel(String.valueOf(gameSquare), SwingConstants.CENTER);
            numberLabel.setFont(SQUARE_NUMBER_FONT);
            numberLabel.setForeground(Color.BLACK); 
            numberLabel.setOpaque(false);

            // Use GridBagLayout to position the number in the top-left and tokens in the center
            square.setLayout(new GridBagLayout());

            GridBagConstraints numberConstraints = new GridBagConstraints();
            numberConstraints.anchor = GridBagConstraints.NORTHWEST;
            numberConstraints.weightx = 1.0;
            numberConstraints.weighty = 1.0;
            numberConstraints.insets = new Insets(2, 2, 0, 0); 

            square.add(numberLabel, numberConstraints); 

            squareLabels[visualIndex] = square;
            boardPanel.add(square);
        }
    }

    private void handleRoll(ActionEvent e) {
        if (!rollButton.isEnabled()) return;

        rollButton.setEnabled(false);

        int roll = random.nextInt(6) + 1;

        // Display rolled number as text
        diceDisplayLabel.setIcon(null); 
        diceDisplayLabel.setText(String.valueOf(roll)); 

        // Change border color temporarily for visual feedback
        diceDisplayLabel.setBorder(new LineBorder(Color.WHITE, 3, true));
        
        updateLog(String.format("%d. %s rolled a %d.", currentPlayerIndex + 1, playerNames[currentPlayerIndex], roll)); 

        Timer timer = new Timer(700, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                ((Timer)evt.getSource()).stop();

                // Revert border color after the delay
                diceDisplayLabel.setBorder(new LineBorder(ACCENT_COLOR, 3, true));

                movePlayer(roll);
            }
        });
        timer.start();
    }

    private void movePlayer(int roll) {
        int oldPosition = playerPositions[currentPlayerIndex];
        int newPosition = oldPosition + roll;

        updateLog(String.format("%d. %s moving from %d...", currentPlayerIndex + 1, playerNames[currentPlayerIndex], oldPosition));

        if (newPosition > BOARD_SIZE) {
            updateLog(String.format("%d. %s needs %d or less to win. Stays on %d.",
                    currentPlayerIndex + 1, playerNames[currentPlayerIndex], (BOARD_SIZE - oldPosition), oldPosition));
            endTurn();
            return;
        }

        playerPositions[currentPlayerIndex] = newPosition;
        updateBoardGUI();

        if (jumpMap.containsKey(newPosition)) {
            int finalPosition = jumpMap.get(newPosition);

            Timer jumpTimer = new Timer(700, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent evt) {
                    ((Timer)evt.getSource()).stop();

                    if (finalPosition > newPosition) {
                        updateLog(String.format("<html><font color='lime'>%d. %s found a LADDER! Climbing from %d to %d.</font></html>",
                                currentPlayerIndex + 1, playerNames[currentPlayerIndex], newPosition, finalPosition));
                    } else {
                        updateLog(String.format("<html><font color='red'>%d. %s hit a SNAKE! Sliding from %d down to %d.</font></html>",
                                currentPlayerIndex + 1, playerNames[currentPlayerIndex], newPosition, finalPosition));
                    }

                    playerPositions[currentPlayerIndex] = finalPosition;
                    updateBoardGUI();

                    if (finalPosition == BOARD_SIZE) {
                        handleWin();
                    } else {
                        endTurn();
                    }
                }
            });
            jumpTimer.start();
        } else {
            if (newPosition == BOARD_SIZE) {
                handleWin();
            } else {
                endTurn();
            }
        }
    }

    private void endTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % numberOfPlayers;
        rollButton.setEnabled(true);

        updateLog(String.format("It is now %d. %s's turn. Roll the dice!", currentPlayerIndex + 1, playerNames[currentPlayerIndex]));
        updateBoardGUI();
    }

    private void handleWin() {
        rollButton.setEnabled(false);
        String winnerMessage = String.format("🎉 GAME OVER! %d. %s has won the game! 🎉", currentPlayerIndex + 1, playerNames[currentPlayerIndex]);
        updateLog("<html><center>"+winnerMessage+"</center></html>");

        int playAgain = JOptionPane.showConfirmDialog(this,
                winnerMessage + "\n\nDo you want to play another game?",
                "Game End",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);

        if (playAgain == JOptionPane.YES_OPTION) {
            startGameSetup();
        } else {
            System.exit(0);
        }
    }

    private void updateBoardGUI() {
        // 1. Clear all tokens from the board
        for (JLabel square : squareLabels) {
            // Only remove player tokens, keep the number label (which is the first component)
            if(square.getComponentCount() > 1) {
                square.remove(square.getComponent(1));
            }
            square.revalidate();
            square.repaint();
        }

        // 2. Place tokens on their current squares
        for (int i = 0; i < numberOfPlayers; i++) {
            int position = playerPositions[i];
            int visualIndex = getVisualIndex(position);

            JLabel square = squareLabels[visualIndex];
            JLabel token = playerTokens[i];

            // Add token using GridBagLayout constraints for centering (second component)
            GridBagConstraints tokenConstraints = new GridBagConstraints();
            tokenConstraints.anchor = GridBagConstraints.CENTER;
            square.add(token, tokenConstraints);
            square.revalidate();
            square.repaint();
        }

        // 3. Update Player Status Text and Highlight Current Player
        for (int i = 0; i < numberOfPlayers; i++) {
            // Update the status indicator with current position
            playerStatusIndicators[i].setText(String.format("%d. %s: Pos %d", i + 1, playerNames[i], playerPositions[i])); 

            // Highlight logic
            playerStatusIndicators[i].setFont(new Font("Arial", Font.PLAIN, 16));
            playerStatusIndicators[i].setOpaque(false);

            if (i == currentPlayerIndex && rollButton.isEnabled()) {
                // Highlight the current player dramatically
                playerStatusIndicators[i].setFont(new Font("Arial", Font.BOLD, 18));
                playerStatusIndicators[i].setForeground(ACCENT_COLOR); 
            } else {
                playerStatusIndicators[i].setForeground(PLAYER_COLORS[i]); 
            }
        }
    }

    /**
     * Gets the visual array index (0-99) in the GridLayout for a square number (1-100).
     */
    private int getVisualIndex(int square) {
        int index = square - 1;
        int row = index / GRID_DIM;
        int col = index % GRID_DIM;

        int visualRow = GRID_DIM - 1 - row;

        if (row % 2 != 0) {
            col = GRID_DIM - 1 - col;
        }

        return visualRow * GRID_DIM + col;
    }

    private int getGameSquare(int visualIndex) {
        int visualRow = visualIndex / GRID_DIM;
        int visualCol = visualIndex % GRID_DIM;

        int row = GRID_DIM - 1 - visualRow;
        int col = visualCol;

        if (row % 2 != 0) {
            col = GRID_DIM - 1 - visualCol;
        }

        return (row * GRID_DIM + col) + 1;
    }

    /**
     * Updates the game log label with a new message.
     */
    private void updateLog(String message) { 
        gameLogLabel.setText("<html>" + message + "</html>");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new gameInterface());
    }
}