package model;

public abstract class Piece {
    protected final ChessColor color;

    public Piece(ChessColor color) {
        this.color = color;
    }

    public ChessColor getColor() {
        return color;
    }

    // Абстрактний метод для перевірки правил ходу (кожна фігура реалізує свій)
    public abstract boolean isValidMove(Position start, Position end, Piece[][] grid);

    // Метод для отримання Unicode-символу фігури
    public abstract String getSymbol();
}