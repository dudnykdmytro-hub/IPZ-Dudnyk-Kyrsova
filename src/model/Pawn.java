package model;

public class Pawn extends Piece {
    public Pawn(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        int direction = (color == ChessColor.WHITE) ? -1 : 1; // Білі йдуть вгору (-1 ряд), чорні вниз (+1)
        int startRow = (color == ChessColor.WHITE) ? 6 : 1;

        int rowDiff = end.getRow() - start.getRow();
        int colDiff = end.getCol() - start.getCol();

        // 1. Хід вперед на 1 клітинку (якщо вона порожня)
        if (colDiff == 0 && rowDiff == direction && grid[end.getRow()][end.getCol()] == null) {
            return true;
        }
        // 2. Початковий хід на 2 клітинки вперед
        if (colDiff == 0 && start.getRow() == startRow && rowDiff == 2 * direction) {
            int intermediateRow = start.getRow() + direction;
            if (grid[intermediateRow][start.getCol()] == null && grid[end.getRow()][end.getCol()] == null) {
                return true;
            }
        }
        // 3. Взяття фігури суперника по діагоналі
        if (Math.abs(colDiff) == 1 && rowDiff == direction) {
            Piece target = grid[end.getRow()][end.getCol()];
            if (target != null && target.getColor() != this.color) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♙" : "♟"; }
}