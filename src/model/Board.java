package model;

public class Board {
    private final Piece[][] grid;
    private ChessColor currentTurn;

    public Board() {
        this.grid = new Piece[8][8];
        this.currentTurn = ChessColor.WHITE;
        setupBoard();
    }

    public void setupBoard() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) grid[r][c] = null;
        }
        this.currentTurn = ChessColor.WHITE;

        // Чорні фігури
        grid[0][0] = new Rook(ChessColor.BLACK);
        grid[0][1] = new Knight(ChessColor.BLACK);
        grid[0][2] = new Bishop(ChessColor.BLACK);
        grid[0][3] = new Queen(ChessColor.BLACK);
        grid[0][4] = new King(ChessColor.BLACK);
        grid[0][5] = new Bishop(ChessColor.BLACK);
        grid[0][6] = new Knight(ChessColor.BLACK);
        grid[0][7] = new Rook(ChessColor.BLACK);
        for (int i = 0; i < 8; i++) grid[1][i] = new Pawn(ChessColor.BLACK);

        // Білі фігури
        for (int i = 0; i < 8; i++) grid[6][i] = new Pawn(ChessColor.WHITE);
        grid[7][0] = new Rook(ChessColor.WHITE);
        grid[7][1] = new Knight(ChessColor.WHITE);
        grid[7][2] = new Bishop(ChessColor.WHITE);
        grid[7][3] = new Queen(ChessColor.WHITE);
        grid[7][4] = new King(ChessColor.WHITE);
        grid[7][5] = new Bishop(ChessColor.WHITE);
        grid[7][6] = new Knight(ChessColor.WHITE);
        grid[7][7] = new Rook(ChessColor.WHITE);
    }

    public Piece[][] getGrid() { return grid; }
    public ChessColor getCurrentTurn() { return currentTurn; }

    public Position findKingPosition(ChessColor color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p instanceof King && p.getColor() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

    public boolean isInCheck(ChessColor color) {
        Position kingPos = findKingPosition(color);
        if (kingPos == null) return false;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece opponentPiece = grid[r][c];
                if (opponentPiece != null && opponentPiece.getColor() != color) {
                    if (opponentPiece.isValidMove(new Position(r, c), kingPos, grid)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // НОВИЙ МЕТОД: Перевірка, чи є у гравця бодай ОДИН дозволений хід на всій дошці
    public boolean hasLegalMoves(ChessColor color) {
        for (int rStart = 0; rStart < 8; rStart++) {
            for (int cStart = 0; cStart < 8; cStart++) {
                Piece piece = grid[rStart][cStart];

                // Знайшли фігуру поточного гравця
                if (piece != null && piece.getColor() == color) {
                    Position start = new Position(rStart, cStart);

                    // Перевіряємо всі можливі клітинки куди вона теоретично може походити
                    for (int rEnd = 0; rEnd < 8; rEnd++) {
                        for (int cEnd = 0; cEnd < 8; cEnd++) {
                            Position end = new Position(rEnd, cEnd);

                            if (piece.isValidMove(start, end, grid)) {
                                // Симулюємо цей хід
                                Piece targetPiece = grid[rEnd][cEnd];
                                grid[rEnd][cEnd] = piece;
                                grid[rStart][cStart] = null;

                                // Чи в безпеці король після цього ходу?
                                boolean isKingSafe = !isInCheck(color);

                                // Повертаємо все назад
                                grid[rStart][cStart] = piece;
                                grid[rEnd][cEnd] = targetPiece;

                                // Якщо хід легальний і рятує короля — повертаємо true
                                if (isKingSafe) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return false; // Жодного легального ходу немає
    }

    // НОВИЙ МЕТОД: Перевірка на Мат
    public boolean isCheckmate(ChessColor color) {
        return isInCheck(color) && !hasLegalMoves(color);
    }

    // НОВИЙ МЕТОД: Перевірка на Пат (Нічия)
    public boolean isStalemate(ChessColor color) {
        return !isInCheck(color) && !hasLegalMoves(color);
    }

    public boolean makeMove(Position start, Position end) {
        if (!start.isValid() || !end.isValid()) return false;

        Piece movingPiece = grid[start.getRow()][start.getCol()];
        if (movingPiece == null || movingPiece.getColor() != currentTurn) return false;

        if (!movingPiece.isValidMove(start, end, grid)) return false;

        // Симуляція
        Piece targetPiece = grid[end.getRow()][end.getCol()];
        grid[end.getRow()][end.getCol()] = movingPiece;
        grid[start.getRow()][start.getCol()] = null;

        boolean isOurKingSafe = !isInCheck(currentTurn);

        // Скасування симуляції
        grid[start.getRow()][start.getCol()] = movingPiece;
        grid[end.getRow()][end.getCol()] = targetPiece;

        if (!isOurKingSafe) return false;

        // Реальний хід
        grid[end.getRow()][end.getCol()] = movingPiece;
        grid[start.getRow()][start.getCol()] = null;

        currentTurn = currentTurn.opposite();
        return true;
    }
}