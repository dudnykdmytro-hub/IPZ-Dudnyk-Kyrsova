package model;

public class King extends Piece {
    public King(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        int rowDiff = Math.abs(start.getRow() - end.getRow());
        int colDiff = Math.abs(start.getCol() - end.getCol());

        // Король ходить лише на 1 клітинку в будь-якому напрямку
        if (rowDiff <= 1 && colDiff <= 1) {
            Piece target = grid[end.getRow()][end.getCol()];
            return target == null || target.getColor() != this.color;
        }
        return false;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♔" : "♚"; }
}