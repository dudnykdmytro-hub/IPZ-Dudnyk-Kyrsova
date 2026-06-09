package model;

public class Knight extends Piece {
    public Knight(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        int rowDiff = Math.abs(start.getRow() - end.getRow());
        int colDiff = Math.abs(start.getCol() - end.getCol());

        // Хід "літерою Г": 2х1 або 1х2 клітинки
        if ((rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2)) {
            Piece target = grid[end.getRow()][end.getCol()];
            return target == null || target.getColor() != this.color;
        }
        return false;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♘" : "♞"; }
}