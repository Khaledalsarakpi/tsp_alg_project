package tsp_project.model;

public class TSPSolution {
    public int[] tour;
    public int cost;
    public long executionTime; // Time in milliseconds

    public TSPSolution(int[] t, int c) {
        tour = t.clone();
        cost = c;
        this.executionTime = 0;
    }

    public void setExecutionTime(long time) {
        this.executionTime = time;
    }
}
