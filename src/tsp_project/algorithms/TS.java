package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.Move;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import tsp_project.utils.TSPUtils;
import java.util.*;

public class TS implements Algorithm {
    @Override
    public String getName() {
        return "TS";
    }

    @Override
    public String getParameters() {
        return "TabuTenure: " + TSPConfig.TS_TENURE_FACTOR + "*N, Neighbors: " + TSPConfig.TS_NEIGHBORS_SMALL + "/" + TSPConfig.TS_NEIGHBORS_LARGE;
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        return refineWithBudget(new TSPSolution(TSPUtils.generateRandomTour(instance.size), 0), instance, TSPConfig.MAX_EVALUATIONS);
    }

    public TSPSolution refineWithBudget(TSPSolution initialSolution, TSPInstance instance, int budget) {
        long startTime = System.currentTimeMillis();
        int n = instance.size;
        int[] currentTour = initialSolution.tour.clone();
        int currentCost = initialSolution.cost == 0 ? TSPUtils.calculateTourCost(currentTour, instance.distance, n) : initialSolution.cost;

        int[] bestTour = currentTour.clone();
        int bestCost = currentCost;

        int tabuTenure = Math.max(5, (int) (n * TSPConfig.TS_TENURE_FACTOR));
        Set<String> tabuList = new HashSet<>();

        int evaluations = 1;

        int maxNeighbors = n > 1000 ? TSPConfig.TS_NEIGHBORS_LARGE : TSPConfig.TS_NEIGHBORS_SMALL;

        while (evaluations < budget) {
            List<Move> neighbors = generateLimitedNeighbors(currentTour, instance.distance, n, maxNeighbors);

            Move bestMove = null;
            int bestMoveCost = Integer.MAX_VALUE;

            for (Move move : neighbors) {
                if (evaluations >= budget) {
                    break;
                }

                String moveKey = move.city1 + "-" + move.city2;
                if (tabuList.contains(moveKey) && move.newCost >= bestCost) {
                    continue;
                }

                if (move.newCost < bestMoveCost) {
                    bestMove = move;
                    bestMoveCost = move.newCost;
                }
            }

            if (bestMove == null) {
                break;
            }

            apply2Opt(currentTour, bestMove.city1, bestMove.city2);
            currentCost = bestMoveCost;
            evaluations += neighbors.size();

            if (currentCost < bestCost) {
                bestTour = currentTour.clone();
                bestCost = currentCost;
            }

            tabuList.add(bestMove.city1 + "-" + bestMove.city2);
            if (tabuList.size() > tabuTenure) {
                tabuList.remove(tabuList.iterator().next());
            }
        }

        TSPSolution result = new TSPSolution(bestTour, bestCost);
        long endTime = System.currentTimeMillis();
        result.setExecutionTime(endTime - startTime);
        return result;
    }

    private List<Move> generateLimitedNeighbors(int[] tour, int[][] distance, int n, int limit) {
        List<Move> moves = new ArrayList<>();

        for (int i = 1; i < n - 2 && moves.size() < limit * 2; i++) {
            for (int j = i + 1; j < n && moves.size() < limit * 2; j++) {
                int delta = calculateDelta(tour, distance, i, j);
                if (delta < 0) {
                    int newCost = TSPUtils.calculateTourCost(tour, distance, n) + delta;
                    moves.add(new Move(i, j, newCost));
                }
            }
        }

        moves.sort(Comparator.comparingInt(m -> m.newCost));
        return moves.subList(0, Math.min(limit, moves.size()));
    }

    public int calculateDelta(int[] tour, int[][] distance, int i, int j) {
        int before = distance[tour[i - 1]][tour[i]] + distance[tour[j]][tour[(j + 1) % tour.length]];
        int after = distance[tour[i - 1]][tour[j]] + distance[tour[i]][tour[(j + 1) % tour.length]];
        return after - before;
    }

    public void apply2Opt(int[] tour, int i, int j) {
        while (i < j) {
            int temp = tour[i];
            tour[i] = tour[j];
            tour[j] = temp;
            i++;
            j--;
        }
    }
}
