package tsp_project.model;

public class Move {
    public int city1, city2, newCost;

    public Move(int c1, int c2, int cost) {
        city1 = c1;
        city2 = c2;
        newCost = cost;
    }
}
