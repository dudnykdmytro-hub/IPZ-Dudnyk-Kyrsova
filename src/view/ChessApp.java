package view;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Board;
import model.Position;
import model.Piece;
import model.ChessColor;

public class ChessApp extends Application {
    private final Board board = new Board();
    private final GridPane boardGrid = new GridPane();
    private final Label statusLabel = new Label("Хід Білих");
    private Position selectedPosition = null;
    private boolean isGameOver = false; // Змінна для зупинки гри при маті

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        statusLabel.setFont(new Font("Arial", 20));
        statusLabel.setStyle("-fx-padding: 10px; -fx-font-weight: bold;");
        BorderPane.setAlignment(statusLabel, Pos.CENTER);
        root.setTop(statusLabel);

        renderBoard();
        root.setCenter(boardGrid);

        Button restartButton = new Button("🔄 Почати нову гру");
        restartButton.setFont(new Font(14));
        restartButton.setStyle("-fx-padding: 8px 20px;");
        restartButton.setOnAction(e -> {
            board.setupBoard();
            selectedPosition = null;
            isGameOver = false; // Розблоковуємо гру для нової партії
            renderBoard();
            updateStatusText();
        });

        StackPane bottomPane = new StackPane(restartButton);
        bottomPane.setStyle("-fx-padding: 15px;");
        root.setBottom(bottomPane);

        Scene scene = new Scene(root, 570, 670);
        primaryStage.setTitle("Локальні Шахи (Варіант 18)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void renderBoard() {
        boardGrid.getChildren().clear();
        Piece[][] grid = board.getGrid();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                final int r = row;
                final int c = col;

                StackPane cellPane = new StackPane();
                Rectangle square = new Rectangle(70, 70);

                if ((row + col) % 2 == 0) {
                    square.setFill(Color.web("#EEEED2"));
                } else {
                    square.setFill(Color.web("#769656"));
                }

                if (selectedPosition != null && selectedPosition.getRow() == row && selectedPosition.getCol() == col) {
                    square.setStroke(Color.RED);
                    square.setStrokeWidth(3);
                }

                cellPane.getChildren().add(square);

                Piece piece = grid[row][col];
                if (piece != null) {
                    Label pieceLabel = new Label(piece.getSymbol());
                    pieceLabel.setFont(new Font("Segoe UI Symbol", 45));

                    if (piece.getColor() == ChessColor.WHITE) {
                        pieceLabel.setTextFill(Color.WHITE);
                        pieceLabel.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.6), 3, 0, 0, 0);");
                    } else {
                        pieceLabel.setTextFill(Color.BLACK);
                    }
                    cellPane.getChildren().add(pieceLabel);
                }

                cellPane.setOnMouseClicked(event -> handleCellClick(new Position(r, c)));
                boardGrid.add(cellPane, col, row);
            }
        }
    }

    private void handleCellClick(Position clickedPos) {
        if (isGameOver) return; // Якщо МАТ — кліки по дошці не працюють

        if (selectedPosition == null) {
            Piece piece = board.getGrid()[clickedPos.getRow()][clickedPos.getCol()];
            if (piece != null && piece.getColor() == board.getCurrentTurn()) {
                selectedPosition = clickedPos;
                renderBoard();
            }
        } else {
            boolean success = board.makeMove(selectedPosition, clickedPos);
            selectedPosition = null;
            renderBoard();

            if (success) {
                updateStatusText();
            }
        }
    }

    private void updateStatusText() {
        ChessColor turn = board.getCurrentTurn();
        String turnColor = (turn == ChessColor.WHITE) ? "Білих" : "Чорних";
        String winnerColor = (turn == ChessColor.WHITE) ? "ЧОРНІ" : "БІЛІ";

        // 1. ПЕРЕВІРКА НА МАТ
        if (board.isCheckmate(turn)) {
            statusLabel.setText("🎉 МАТ! Гра закінчена. Перемогли " + winnerColor + "!");
            statusLabel.setTextFill(Color.DARKRED);
            isGameOver = true; // Блокуємо гру
        }
        // 2. ПЕРЕВІРКА НА ПАТ
        else if (board.isStalemate(turn)) {
            statusLabel.setText("🤝 ПАТ! Нічия. У гравця немає легальних ходів.");
            statusLabel.setTextFill(Color.GRAY);
            isGameOver = true;
        }
        // 3. ПЕРЕВІРКА НА ШАХ
        else if (board.isInCheck(turn)) {
            statusLabel.setText("⚠️ ШАХ " + turnColor.toUpperCase() + "! Захищайте Короля!");
            statusLabel.setTextFill(Color.RED);
        }
        // 4. ЗВИЧАЙНИЙ ХІД
        else {
            statusLabel.setText("Хід " + turnColor);
            statusLabel.setTextFill(Color.BLACK);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}