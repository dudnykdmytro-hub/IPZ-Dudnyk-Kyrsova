package model;

public class Queen extends Piece {
    public Queen(ChessColor color) { super(color); }

    @Override
    public boolean isValidMove(Position start, Position end, Piece[][] grid) {
        // Логіка як у Тури або як у Слона
        boolean isRookMove = (start.getRow() == end.getRow() || start.getCol() == end.getCol());
        boolean isBishopMove = (Math.abs(start.getRow() - end.getRow()) == Math.abs(start.getCol() - end.getCol()));

        if (!isRookMove && !isBishopMove) return false;

        // Використовуємо алгоритм перевірки перешкод
        int rowStep = Integer.compare(end.getRow(), start.getRow());
        int colStep = Integer.compare(end.getCol(), start.getCol());

        int currRow = start.getRow() + rowStep;
        int currCol = start.getCol() + colStep;

        while (currRow != end.getRow() || currCol != end.getCol()) {
            if (grid[currRow][currCol] != null) return false;
            currRow += rowStep;
            currCol += colStep;
        }

        Piece target = grid[end.getRow()][end.getCol()];
        return target == null || target.getColor() != this.color;
    }

    @Override
    public String getSymbol() { return color == ChessColor.WHITE ? "♕" : "♛"; }
}