
package test;

import model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SolitaireAcceptanceCriteriaTest {

    @TempDir
    Path temporaryDirectory;

    // ==========================================
    // BOARD CREATION TESTS
    // ==========================================

    @Test
    void englishBoardCanBeCreated() {

        Board board = new EnglishBoard(7);

        assertEquals(BoardType.ENGLISH, board.getType());
        assertEquals(7, board.getSize());
        assertFalse(board.getValidPositions().isEmpty());
    }

    @Test
    void hexagonBoardCanBeCreated() {

        Board board = new HexagonBoard(7);

        assertEquals(BoardType.HEXAGON, board.getType());
        assertEquals(7, board.getSize());
        assertFalse(board.getValidPositions().isEmpty());
    }

    @Test
    void diamondBoardCanBeCreated() {

        Board board = new DiamondBoard(7);

        assertEquals(BoardType.DIAMOND, board.getType());
        assertEquals(7, board.getSize());
        assertFalse(board.getValidPositions().isEmpty());
    }

    @Test
    void boardTypesHaveDifferentShapes() {

        Board english = new EnglishBoard(7);
        Board hexagon = new HexagonBoard(7);
        Board diamond = new DiamondBoard(7);

        assertNotEquals(
                english.getValidPositions(),
                hexagon.getValidPositions()
        );

        assertNotEquals(
                english.getValidPositions(),
                diamond.getValidPositions()
        );

        assertNotEquals(
                hexagon.getValidPositions(),
                diamond.getValidPositions()
        );
    }

    @Test
    void boardStartsWithEmptyCenter() {

        Board board = new EnglishBoard(7);

        Position center = new Position(3, 3);

        assertFalse(board.hasPeg(center));

        assertEquals(
                board.getValidPositions().size() - 1,
                board.getPegCount()
        );
    }

    @Test
    void invalidBoardSizeIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new EnglishBoard(4)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new EnglishBoard(2)
        );
    }

    // ==========================================
    // MOVE TESTS
    // ==========================================

    @Test
    void validOrthogonalMoveWorks() {

        Board board = new EnglishBoard(7);

        Position from = new Position(1, 3);
        Position to = new Position(3, 3);

        int originalCount = board.getPegCount();

        assertTrue(board.isValidMove(from, to));
        assertTrue(board.makeMove(from, to));

        assertEquals(
                originalCount - 1,
                board.getPegCount()
        );

        assertFalse(board.hasPeg(from));
        assertFalse(board.hasPeg(new Position(2, 3)));
        assertTrue(board.hasPeg(to));
    }

    @Test
    void validDiagonalMoveWorks() {

        Board board = new EnglishBoard(7);

        Set<Position> pegs = new HashSet<>();

        pegs.add(new Position(2, 2));
        pegs.add(new Position(3, 3));

        board.setPegs(pegs);

        Position from = new Position(2, 2);
        Position to = new Position(4, 4);

        assertTrue(board.isValidMove(from, to));
        assertTrue(board.makeMove(from, to));

        assertEquals(1, board.getPegCount());
        assertTrue(board.hasPeg(to));
        assertFalse(board.hasPeg(from));
        assertFalse(board.hasPeg(new Position(3, 3)));
    }

    @Test
    void invalidMoveDoesNotChangeBoard() {

        Board board = new EnglishBoard(7);

        int originalCount = board.getPegCount();

        Position from = new Position(0, 0);
        Position to = new Position(0, 2);

        assertFalse(board.makeMove(from, to));

        assertEquals(
                originalCount,
                board.getPegCount()
        );
    }

    @Test
    void moveRequiresPegAtStartingPosition() {

        Board board = new EnglishBoard(7);

        Position from = new Position(3, 3);
        Position to = new Position(3, 5);

        assertFalse(board.isValidMove(from, to));
    }

  

    // ==========================================
    // GAME TESTS
    // ==========================================

    @Test
    void newGameResetsBoard() {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        int originalCount = game.getPegCount();

        assertTrue(
                game.makeMove(
                        new Position(1, 3),
                        new Position(3, 3)
                )
        );

        assertEquals(
                originalCount - 1,
                game.getPegCount()
        );

        game.newGame(BoardType.ENGLISH, 7);

        assertEquals(
                originalCount,
                game.getPegCount()
        );
    }


    @Test
    void gameDetectsLoss() {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        game.getBoard().setPegs(new HashSet<>());

        assertTrue(game.isGameLost());
        assertTrue(game.isGameOver());
    }

    // ==========================================
    // RANDOMIZATION TESTS
    // ==========================================

    @Test
    void randomizationPreservesPegCount() {

        Board board = new EnglishBoard(7);

        int originalCount = board.getPegCount();

        board.randomize(new Random(42));

        assertEquals(
                originalCount,
                board.getPegCount()
        );

        assertTrue(
                board.getValidPositions()
                        .containsAll(board.getPegs())
        );
    }

    @Test
    void randomizationDoesNotCreateInvalidPositions() {

        Board board = new HexagonBoard(7);

        board.randomize(new Random(42));

        for (Position position : board.getPegs()) {
            assertTrue(board.isValidPosition(position));
        }
    }

    @Test
    void randomizationCanSetSpecificPegCount() {

        Board board = new EnglishBoard(7);

        board.randomizePegs(new Random(42), 10);

        assertEquals(10, board.getPegCount());
    }

    // ==========================================
    // AUTOMATED PLAYER TESTS
    // ==========================================

    @Test
    void automatedPlayerChoosesLegalMove() {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        AutomatedPlayer player = new AutomatedPlayer();

        Move move = player.chooseMove(game);

        assertNotNull(move);

        assertTrue(
                game.getBoard().isValidMove(
                        move.from(),
                        move.to()
                )
        );
    }

    @Test
    void automatedPlayerPlaysUntilGameOver() {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        // Use the no-argument constructor.
        AutomatedPlayer player = new AutomatedPlayer();

        int counter = 0;

        while (!game.isGameOver() && counter < 1000) {

            assertTrue(player.makeNextMove(game));

            counter++;
        }

        assertTrue(game.isGameOver());
        assertTrue(counter < 1000);
    }

    @Test
    void automatedPlayerDoesNotMoveAfterGameOver() {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        game.getBoard().setPegs(new HashSet<>());

        AutomatedPlayer player = new AutomatedPlayer();

        assertTrue(game.isGameOver());
        assertNull(player.chooseMove(game));
        assertFalse(player.makeNextMove(game));
    }

    // ==========================================
    // RECORDING TESTS
    // ==========================================

    @Test
    void recordingCanBeSavedAndLoaded() throws Exception {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        GameRecorder recorder =
                new GameRecorder(game, GameMode.MANUAL);

        Move move = new Move(
                new Position(1, 3),
                new Position(3, 3)
        );

        assertTrue(
                game.makeMove(move.from(), move.to())
        );

        recorder.recordMove(move);

        Path file = temporaryDirectory.resolve(
                "recording.txt"
        );

        recorder.save(file);

        assertTrue(Files.exists(file));

        GameReplay replay = GameReplay.load(file);

        assertNotNull(replay);
        assertNotNull(replay.getGame());
    }

    @Test
    void replayReproducesRecordedMoves() throws Exception {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        GameRecorder recorder =
                new GameRecorder(game, GameMode.MANUAL);

        Move move = new Move(
                new Position(1, 3),
                new Position(3, 3)
        );

        assertTrue(
                game.makeMove(move.from(), move.to())
        );

        recorder.recordMove(move);

        Path file = temporaryDirectory.resolve(
                "replay.txt"
        );

        recorder.save(file);

        GameReplay replay = GameReplay.load(file);

        assertTrue(replay.step());

        assertEquals(
                game.getBoard().getPegs(),
                replay.getGame().getBoard().getPegs()
        );

        assertFalse(replay.step());
    }

    @Test
    void replayCanRestoreRandomizedBoard() throws Exception {

        SolitaireGame game =
                new SolitaireGame(BoardType.ENGLISH, 7);

        GameRecorder recorder =
                new GameRecorder(game, GameMode.MANUAL);

        game.getBoard().randomize(new Random(42));

        recorder.recordRandomization(
                game.getBoard().getPegs()
        );

        Path file = temporaryDirectory.resolve(
                "randomized-replay.txt"
        );

        recorder.save(file);

        GameReplay replay = GameReplay.load(file);

        assertTrue(replay.step());

        assertEquals(
                game.getBoard().getPegs(),
                replay.getGame().getBoard().getPegs()
        );
    }
}
