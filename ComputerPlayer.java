public class ComputerPlayer implements Player {

    private final Mark mark;
    private final String name;

    public ComputerPlayer(String name, Mark mark) {
        this.name = name;
        this.mark = mark;
    }

    public Mark getMark() {
        return mark;
    }

    public String getName() {
        return name;
    }

    @Override
    public GamePiece move(String cell, GameBoard board) {

        return new GamePiece(0, 0, mark);
    }
}
