package model;

import java.util.List;

public record Position(int x, int y) {
    public List<Position> voisins() {
        return List.of(new Position(x,y-1), new Position(x+1,y),
                       new Position(x,y+1), new Position(x-1,y));
    }

    int distance(Position p) {
        return Math.abs(x-p.x) + Math.abs(y-p.y);
    }
}
