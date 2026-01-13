package tsp_project.model;

import java.util.List;

public class ExperimentResult {
    public double avgDev, stdDev, avgTime;
    public int bestCost;
    public List<Integer> bestTour;
    public String parameters;

    public ExperimentResult(double ad, double sd, double at, int bestCost, List<Integer> bestTour, String parameters) {
        this.avgDev = ad;
        this.stdDev = sd;
        this.avgTime = at;
        this.bestCost = bestCost;
        this.bestTour = bestTour;
        this.parameters = parameters;
    }
}
