package model;

public class Bishop extends Piece {
    public Bishop(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        if (Math.abs(start.getRow() - end.getRow()) != Math.abs(start.getCol() - end.getCol())) return false;

        int rowStep = Integer.compare(end.getRow(), start.getRow());
        int colStep = Integer.compare(end.getCol(), start.getCol());

        int currRow = start.getRow() + rowStep;
        int currCol = start.getCol() + colStep;

        while (currRow != end.getRow() && currCol != end.getCol()) {
            if (grid[currRow][currCol] != null) return false;
            currRow += rowStep;
            currCol += colStep;
        }

        Piece target = grid[end.getRow()][end.getCol()];
        return target == null || target.getColor() != this.color;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♗" : "♝"; }
}