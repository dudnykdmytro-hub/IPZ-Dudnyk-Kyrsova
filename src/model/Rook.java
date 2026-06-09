package model;

public class Rook extends Piece {
    public Rook(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        if (start.getRow() != end.getRow() && start.getCol() != end.getCol()) return false;

        // Перевірка, чи немає фігур на шляху
        int rowStep = Integer.compare(end.getRow(), start.getRow());
        int colStep = Integer.compare(end.getCol(), start.getCol());

        int currRow = start.getRow() + rowStep;
        int currCol = start.getCol() + colStep;

        while (currRow != end.getRow() || currCol != end.getCol()) {
            if (grid[currRow][currCol] != null) return false; // Шлях заблоковано
            currRow += rowStep;
            currCol += colStep;
        }

        // Клітинка призначення порожня або там фігура суперника
        Piece target = grid[end.getRow()][end.getCol()];
        return target == null || target.getColor() != this.color;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♖" : "♜"; }
}