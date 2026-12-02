
package view;

import model.AutomatedPlayer;
import model.Board;
import model.BoardType;
import model.GameMode;
import model.GameRecorder;
import model.GameReplay;
import model.Move;
import model.Position;
import model.SolitaireGame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class SolitaireGUI extends JFrame {

    private SolitaireGame game;
    private GameMode gameMode = GameMode.MANUAL;

    private final AutomatedPlayer automatedPlayer =
            new AutomatedPlayer();

    private GameRecorder recorder;
    private GameReplay replay;

    private BoardType selectedBoardType = BoardType.ENGLISH;
    private int selectedSize = 7;
    private Position selectedPosition;

    private final Path recordingFile = Path.of(
            System.getProperty("user.home"),
            "solitaire-recording.txt"
    );

    // Dark theme colors
    private static final Color BACKGROUND =
            new Color(28, 30, 38);
    private static final Color PANEL_BACKGROUND =
            new Color(38, 41, 52);
    private static final Color CELL_BACKGROUND =
            new Color(55, 59, 73);
    private static final Color BUTTON_BACKGROUND =
            new Color(82, 92, 180);
    private static final Color BUTTON_HOVER =
            new Color(105, 115, 210);
    private static final Color TEXT_COLOR =
            new Color(240, 240, 245);

    // Peg highlighting colors
    private static final Color SELECTED_COLOR =
            new Color(45, 115, 225);  // Blue
    private static final Color JUMPED_COLOR =
            new Color(235, 135, 45);  // Orange

    private static final Color WIN_COLOR =
            new Color(65, 145, 95);
    private static final Color LOST_COLOR =
            new Color(165, 70, 75);

    private final JPanel boardPanel = new JPanel();
    private final JPanel controlPanel = new JPanel();

    private final JLabel statusLabel =
            new JLabel("Ready to play!");

    private final JComboBox<BoardType> boardSelector =
            new JComboBox<>(new BoardType[]{
                    BoardType.ENGLISH,
                    BoardType.HEXAGON,
                    BoardType.DIAMOND
            });

    private final JComboBox<Integer> sizeSelector =
            new JComboBox<>(new Integer[]{5, 7, 9, 11});

    private final JCheckBox recordCheckBox =
            new JCheckBox("Record game", true);

    private final JButton newGameButton =
            new JButton("New Game");
    private final JButton replayButton =
            new JButton("Replay");
    private final JButton randomizeButton =
            new JButton("Randomize");
    private final JButton autoplayButton =
            new JButton("Autoplay");
    private final JButton saveButton =
            new JButton("Save Recording");
    private final JButton stepReplayButton =
            new JButton("Step Replay");

    private final Timer autoplayTimer;
    private final Timer replayTimer;

    private static final int REPLAY_DELAY = 1000;

    public SolitaireGUI() {

        setTitle("Solitaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BACKGROUND);

        createControls();
        createBoardPanel();

        game = new SolitaireGame(
                selectedBoardType,
                selectedSize
        );

        game.getBoard().randomize(new Random());

        if (recordCheckBox.isSelected()) {
            recorder = new GameRecorder(game, gameMode);
        }

        autoplayTimer = new Timer(
                500,
                event -> performAutomatedMove()
        );

        replayTimer = new Timer(
                REPLAY_DELAY,
                event -> replayNextEvent()
        );

        updateBoard();
        updateStatus();

        setSize(850, 650);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null);
    }

    private void createControls() {

        controlPanel.setLayout(
                new BoxLayout(controlPanel, BoxLayout.Y_AXIS)
        );
        controlPanel.setBackground(PANEL_BACKGROUND);
        controlPanel.setBorder(
                new EmptyBorder(20, 15, 20, 15)
        );
        controlPanel.setPreferredSize(
                new Dimension(200, 500)
        );

        JLabel settingsLabel = new JLabel("Game Settings");
        settingsLabel.setFont(
                new Font("Arial", Font.BOLD, 19)
        );
        settingsLabel.setForeground(TEXT_COLOR);

        controlPanel.add(settingsLabel);
        controlPanel.add(Box.createVerticalStrut(25));

        addControlLabel("Board Type:");
        styleComboBox(boardSelector);
        controlPanel.add(boardSelector);

        controlPanel.add(Box.createVerticalStrut(15));

        addControlLabel("Board Size:");
        styleComboBox(sizeSelector);
        controlPanel.add(sizeSelector);

        controlPanel.add(Box.createVerticalStrut(20));

        recordCheckBox.setForeground(TEXT_COLOR);
        recordCheckBox.setBackground(PANEL_BACKGROUND);
        recordCheckBox.setFocusPainted(false);
        controlPanel.add(recordCheckBox);

        controlPanel.add(Box.createVerticalStrut(25));

        configureButton(newGameButton);
        configureButton(replayButton);
        configureButton(randomizeButton);
        configureButton(autoplayButton);
        configureButton(saveButton);
        configureButton(stepReplayButton);

        controlPanel.add(newGameButton);
        addButtonSpacing();
        controlPanel.add(replayButton);
        addButtonSpacing();
        controlPanel.add(randomizeButton);
        addButtonSpacing();
        controlPanel.add(autoplayButton);
        addButtonSpacing();
        controlPanel.add(saveButton);
        addButtonSpacing();
        controlPanel.add(stepReplayButton);

        add(controlPanel, BorderLayout.EAST);

        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(PANEL_BACKGROUND);
        statusPanel.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        statusLabel.setForeground(TEXT_COLOR);
        statusLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        newGameButton.addActionListener(
                event -> startNewGame()
        );
        replayButton.addActionListener(
                event -> loadReplay()
        );
        randomizeButton.addActionListener(
                event -> randomizeBoard()
        );
        autoplayButton.addActionListener(
                event -> startAutomatedGame()
        );
        saveButton.addActionListener(
                event -> saveRecording()
        );
        stepReplayButton.addActionListener(
                event -> stepReplay()
        );

        recordCheckBox.addActionListener(event -> {
            if (recordCheckBox.isSelected()) {
                recorder = new GameRecorder(game, gameMode);
            } else {
                recorder = null;
            }

            saveButton.setEnabled(recorder != null);
            updateStatus();
        });

        saveButton.setEnabled(recordCheckBox.isSelected());
    }

    private void addControlLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        controlPanel.add(label);
        controlPanel.add(Box.createVerticalStrut(5));
    }

    private void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setBackground(CELL_BACKGROUND);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setMaximumSize(
                new Dimension(170, 32)
        );
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void configureButton(JButton button) {

        button.setMaximumSize(
                new Dimension(170, 38)
        );
        button.setPreferredSize(
                new Dimension(170, 38)
        );
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(BUTTON_BACKGROUND);
        button.setForeground(TEXT_COLOR);
        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent event
                    ) {
                        button.setBackground(BUTTON_HOVER);
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent event
                    ) {
                        button.setBackground(BUTTON_BACKGROUND);
                    }
                }
        );
    }

    private void addButtonSpacing() {
        controlPanel.add(Box.createVerticalStrut(10));
    }

    private void createBoardPanel() {

        boardPanel.setBackground(BACKGROUND);
        boardPanel.setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        add(boardPanel, BorderLayout.CENTER);
    }

    private void stopReplay() {
        if (replayTimer != null) {
            replayTimer.stop();
        }
    }

    private void startNewGame() {

        stopAutomatedPlay();
        stopReplay();

        selectedBoardType =
                (BoardType) boardSelector.getSelectedItem();
        selectedSize =
                (Integer) sizeSelector.getSelectedItem();

        gameMode = GameMode.MANUAL;

        game = new SolitaireGame(
                selectedBoardType,
                selectedSize
        );

        game.getBoard().randomize(new Random());

        selectedPosition = null;
        replay = null;

        if (recordCheckBox.isSelected()) {
            recorder = new GameRecorder(game, gameMode);
        } else {
            recorder = null;
        }

        saveButton.setEnabled(recorder != null);
        autoplayButton.setEnabled(true);

        updateBoard();
        updateStatus();
    }

    private void randomizeBoard() {

        stopAutomatedPlay();
        stopReplay();

        game.getBoard().randomize(new Random());

        selectedPosition = null;
        replay = null;

        if (recorder != null) {
            recorder.recordRandomization(
                    game.getBoard().getPegs()
            );
        }

        updateBoard();
        updateStatus();
    }

    private void startAutomatedGame() {

        stopReplay();

        if (autoplayTimer.isRunning()) {
            return;
        }

        gameMode = GameMode.AUTOMATED;
        selectedPosition = null;

        if (game.isGameOver()) {
            updateStatus();
            showGameOver();
            return;
        }

        if (recorder != null) {
            recorder = new GameRecorder(
                    game,
                    GameMode.AUTOMATED
            );
        }

        autoplayButton.setEnabled(false);

        updateBoard();
        updateStatus();

        autoplayTimer.start();
    }

    private void performAutomatedMove() {

        if (game.isGameOver()) {
            stopAutomatedPlay();
            showGameOver();
            return;
        }

        Move move = automatedPlayer.chooseMove(game);

        if (move == null) {
            stopAutomatedPlay();
            updateStatus();
            showGameOver();
            return;
        }

        boolean successfulMove = game.makeMove(
                move.from(),
                move.to()
        );

        if (!successfulMove) {
            stopAutomatedPlay();
            statusLabel.setText(
                    "Automated player attempted an invalid move."
            );
            return;
        }

        if (recorder != null) {
            recorder.recordMove(move);
        }

        updateBoard();
        updateStatus();

        if (game.isGameOver()) {
            stopAutomatedPlay();
            showGameOver();
        }
    }

    private void stopAutomatedPlay() {

        if (autoplayTimer != null) {
            autoplayTimer.stop();
        }

        autoplayButton.setEnabled(true);
    }

    private void handlePositionClick(Position position) {

        if (replayTimer.isRunning()
                || gameMode == GameMode.AUTOMATED
                || game.isGameOver()) {
            return;
        }

        if (selectedPosition == null) {
            if (game.getBoard().hasPeg(position)) {
                selectedPosition = position;
                updateBoard();
            }
            return;
        }

        if (selectedPosition.equals(position)) {
            selectedPosition = null;
            updateBoard();
            return;
        }

        boolean successfulMove = game.makeMove(
                selectedPosition,
                position
        );

        if (successfulMove && recorder != null) {
            Move move = new Move(
                    selectedPosition,
                    position
            );
            recorder.recordMove(move);
        }

        selectedPosition = null;

        updateBoard();
        updateStatus();

        if (game.isGameOver()) {
            showGameOver();
        }
    }

    // Determines whether a peg is the middle peg in
    // any legal jump from the currently selected peg.
    private boolean isPegToBeJumped(
            Position position,
            Board board
    ) {

        if (selectedPosition == null) {
            return false;
        }

        int size = board.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                Position destination =
                        new Position(row, col);

                if (!board.isValidPosition(destination)) {
                    continue;
                }

                if (board.isValidMove(
                        selectedPosition,
                        destination
                )) {

                    int middleRow =
                            (selectedPosition.row() + destination.row()) / 2;

                    int middleCol =
                            (selectedPosition.col() + destination.col()) / 2;

                    Position jumpedPosition =
                            new Position(middleRow, middleCol);

                    if (jumpedPosition.equals(position)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void updateBoard() {

        boardPanel.removeAll();

        Board board = game.getBoard();
        int size = board.getSize();

        boardPanel.setLayout(
                new GridLayout(size, size, 5, 5)
        );

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                Position position = new Position(row, col);
                JButton cell = new JButton();

                if (!board.isValidPosition(position)) {
                    cell.setVisible(false);
                } else {

                    cell.setPreferredSize(
                            new Dimension(55, 55)
                    );
                    cell.setBackground(CELL_BACKGROUND);
                    cell.setForeground(TEXT_COLOR);

                    if (board.hasPeg(position)) {
                        cell.setText("●");
                        cell.setFont(
                                new Font(
                                        "Arial",
                                        Font.BOLD,
                                        27
                                )
                        );
                    } else {
                        cell.setText("○");
                        cell.setFont(
                                new Font(
                                        "Arial",
                                        Font.PLAIN,
                                        27
                                )
                        );
                    }

                    // Blue: selected peg.
                    // Orange: peg that will be jumped.
                    if (position.equals(selectedPosition)) {
                        cell.setBackground(SELECTED_COLOR);
                    } else if (board.hasPeg(position)
                            && isPegToBeJumped(position, board)) {
                        cell.setBackground(JUMPED_COLOR);
                    } else if (game.isGameWon()) {
                        cell.setBackground(WIN_COLOR);
                    } else if (game.isGameLost()) {
                        cell.setBackground(LOST_COLOR);
                    }

                    cell.setOpaque(true);
                    cell.setFocusPainted(false);
                    cell.setBorderPainted(false);

                    cell.addActionListener(
                            event -> handlePositionClick(position)
                    );
                }

                boardPanel.add(cell);
            }
        }

        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void updateStatus() {

        String message =
                "Pegs remaining: " + game.getPegCount();

        if (game.isGameWon()) {
            message += " | You won!";
        } else if (game.isGameLost()) {
            message += " | No more legal moves. Game over.";
        } else {
            message += " | " + gameMode + " mode";
        }

        if (recorder == null) {
            message += " | Recording disabled";
        } else {
            message += " | Recording enabled";
        }

        statusLabel.setText(message);
    }

    private void showGameOver() {

        updateBoard();
        updateStatus();

        if (game.isGameWon()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Congratulations! You won!\n"
                            + "Rating: " + game.getRating(),
                    "Game Won",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Game over! No more legal moves.\n"
                            + "Rating: " + game.getRating(),
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void saveRecording() {

        if (recorder == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Recording is disabled. Check Record Game first."
            );
            return;
        }

        try {
            recorder.save(recordingFile);

            JOptionPane.showMessageDialog(
                    this,
                    "Recording saved successfully!\n\n"
                            + recordingFile
            );

        } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save recording: "
                            + exception.getMessage()
            );
        }
    }

    private void loadReplay() {

        stopAutomatedPlay();
        stopReplay();

        try {
            if (!Files.exists(recordingFile)) {
                JOptionPane.showMessageDialog(
                        this,
                        "No saved recording was found.\n"
                                + "Save a recording first."
                );
                return;
            }

            replay = GameReplay.load(recordingFile);
            game = replay.getGame();

            selectedPosition = null;
            gameMode = GameMode.MANUAL;

            updateBoard();

            if (!replay.hasMoreEvents()) {
                statusLabel.setText("Replay has no moves to play.");
                return;
            }

            statusLabel.setText("Replay starting...");
            replayTimer.start();

        } catch (Exception exception) {
            replay = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load recording: "
                            + exception.getMessage()
            );
        }
    }

    private void replayNextEvent() {

        if (replay == null) {
            stopReplay();
            return;
        }

        try {
            if (!replay.hasMoreEvents()) {
                stopReplay();
                statusLabel.setText("Replay finished.");
                return;
            }

            boolean advanced = replay.step();

            game = replay.getGame();

            updateBoard();

            if (!advanced || !replay.hasMoreEvents()) {
                stopReplay();
                statusLabel.setText("Replay finished. Pegs remaining: "
                        + game.getPegCount());
            } else {
                statusLabel.setText(
                        "Replaying... Pegs remaining: "
                                + game.getPegCount()
                );
            }

        } catch (Exception exception) {
            stopReplay();

            statusLabel.setText("Replay failed.");

            JOptionPane.showMessageDialog(
                    this,
                    "Could not continue replay: "
                            + exception.getMessage()
            );
        }
    }

    private void stepReplay() {

        if (replay == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Press Replay to load a recording first."
            );
            return;
        }

        stopReplay();
        replayNextEvent();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            SolitaireGUI gui = new SolitaireGUI();
            gui.setVisible(true);
        });
    }
}
