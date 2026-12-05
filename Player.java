public interface Player {

    String getName();

    Mark getMark(); 
  GamePiece move(String cell, GameBoard board);

}