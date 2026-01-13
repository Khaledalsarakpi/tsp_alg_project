package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import tsp_project.utils.TSPUtils;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;

public class ACS implements Algorithm {
    @Override
    public String getName() {
        return "ACS";
    }

    @Override
    public String getParameters() {
        return "Ants: " + TSPConfig.NUM_ANTS + ", Alpha: 1.0, Beta: " + TSPConfig.BETA + ", Rho: " + TSPConfig.RHO + ", Q0: " + TSPConfig.Q0 +
                ", Cand: " + TSPConfig.ACS_CANDIDATE_LIST_SIZE;
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        return solveWithBudget(instance, TSPConfig.MAX_EVALUATIONS);
    }

    public TSPSolution solveWithBudget(TSPInstance instance, int budget) {
        long startTime = System.currentTimeMillis();
        int n = instance.size;
        int m = TSPConfig.NUM_ANTS;
        double[][] pheromone = new double[n][n];
        double initialPheromone = TSPConfig.PHEROMONE_INIT_FACTOR / instance.avgDistance;

        for (int i = 0; i < n; i++) {
            Arrays.fill(pheromone[i], initialPheromone);
        }

        double[][] heuristic = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    heuristic[i][j] = 1.0 / instance.distance[i][j];
                }
            }
        }

        TSPSolution bestSolution = null;
        int evaluations = 0;
        int[][] candidateList = buildCandidateList(instance.distance, TSPConfig.ACS_CANDIDATE_LIST_SIZE);

        while (evaluations < budget) {
            TSPSolution[] solutions = new TSPSolution[m];

            for (int k = 0; k < m && evaluations < budget; k++) {
                solutions[k] = constructSolution(instance, pheromone, heuristic, candidateList, n);
                evaluations++;
            }

            TSPSolution iterBest = Arrays.stream(solutions)
                    .filter(java.util.Objects::nonNull)
                    .min(Comparator.comparingDouble(s -> s.cost))
                    .orElse(null);

            if (bestSolution == null || (iterBest != null && iterBest.cost < bestSolution.cost)) {
                if (iterBest != null) bestSolution = iterBest;
            }

            if (bestSolution != null) {
                updatePheromoneGlobal(pheromone, bestSolution, n);
            }
        }

        long endTime = System.currentTimeMillis();
        if (bestSolution != null) {
            bestSolution.setExecutionTime(endTime - startTime);
        }
        return bestSolution;
    }

    private TSPSolution constructSolution(TSPInstance instance, double[][] pheromone,
                                          double[][] heuristic, int[][] candidateList, int n) {
        boolean[] visited = new boolean[n];
        int[] tour = new int[n];
        tour[0] = ThreadLocalRandom.current().nextInt(n);
        visited[tour[0]] = true;

        for (int i = 1; i < n; i++) {
            int current = tour[i - 1];
            int next = selectNextCity(current, visited, pheromone, heuristic, candidateList);
            tour[i] = next;
            visited[next] = true;

            pheromone[current][next] = (1 - TSPConfig.RHO) * pheromone[current][next] +
                    TSPConfig.RHO * (TSPConfig.PHEROMONE_INIT_FACTOR / instance.avgDistance);
        }

        return new TSPSolution(tour, TSPUtils.calculateTourCost(tour, instance.distance, n));
    }

    private int selectNextCity(int current, boolean[] visited, double[][] pheromone,
                               double[][] heuristic, int[][] candidateList) {
        int n = visited.length;
        int[] choiceCities = new int[n];
        double[] weights = new double[n];
        int choiceCount = 0;
        double total = 0.0;

        if (candidateList != null && candidateList.length == n && candidateList[current].length > 0) {
            for (int idx = 0; idx < candidateList[current].length; idx++) {
                int j = candidateList[current][idx];
                if (!visited[j]) {
                    double w = Math.pow(pheromone[current][j], TSPConfig.ALPHA) *
                            Math.pow(heuristic[current][j], TSPConfig.BETA);
                    choiceCities[choiceCount] = j;
                    weights[choiceCount] = w;
                    choiceCount++;
                    total += w;
                }
            }
        }

        if (choiceCount == 0) {
            for (int j = 0; j < n; j++) {
                if (!visited[j]) {
                    double w = Math.pow(pheromone[current][j], TSPConfig.ALPHA) *
                            Math.pow(heuristic[current][j], TSPConfig.BETA);
                    choiceCities[choiceCount] = j;
                    weights[choiceCount] = w;
                    choiceCount++;
                    total += w;
                }
            }
        }

        if (ThreadLocalRandom.current().nextDouble() < TSPConfig.Q0) {
            double best = -1;
            int bestCity = -1;
            for (int i = 0; i < choiceCount; i++) {
                if (weights[i] > best) {
                    best = weights[i];
                    bestCity = choiceCities[i];
                }
            }
            return bestCity;
        } else {
            if (total <= 0.0) {
                return choiceCities[0];
            }
            double r = ThreadLocalRandom.current().nextDouble() * total;
            double sum = 0.0;
            for (int i = 0; i < choiceCount; i++) {
                sum += weights[i];
                if (sum >= r) {
                    return choiceCities[i];
                }
            }
        }

        for (int i = 0; i < choiceCount; i++) {
            if (!visited[choiceCities[i]]) {
                return choiceCities[i];
            }
        }
        return 0;
    }

    private int[][] buildCandidateList(int[][] distance, int k) {
        int n = distance.length;
        int actualK = Math.max(0, Math.min(k, n - 1));
        int[][] candidates = new int[n][actualK];

        for (int i = 0; i < n; i++) {
            int[] bestCities = new int[actualK];
            int[] bestDistances = new int[actualK];
            Arrays.fill(bestCities, -1);
            Arrays.fill(bestDistances, Integer.MAX_VALUE);

            for (int j = 0; j < n; j++) {
                if (j == i) {
                    continue;
                }
                int d = distance[i][j];
                for (int pos = 0; pos < actualK; pos++) {
                    if (d < bestDistances[pos]) {
                        for (int shift = actualK - 1; shift > pos; shift--) {
                            bestDistances[shift] = bestDistances[shift - 1];
                            bestCities[shift] = bestCities[shift - 1];
                        }
                        bestDistances[pos] = d;
                        bestCities[pos] = j;
                        break;
                    }
                }
            }

            candidates[i] = bestCities;
        }

        return candidates;
    }

    // private void updatePheromoneGlobalACO(double[][] pheromone, TSPSolution best, int n) {
    //     for (int i = 0; i < n; i++) {
    //         for (int j = 0; j < n; j++) {
    //             pheromone[i][j] *= (1 - TSPConfig.RHO);
    //         }
    //     }

    //     for (int i = 0; i < n; i++) {
    //         int city1 = best.tour[i];
    //         int city2 = best.tour[(i + 1) % n];
    //         pheromone[city1][city2] += TSPConfig.PHEROMONE_INIT_FACTOR / best.cost;
    //         pheromone[city2][city1] += TSPConfig.PHEROMONE_INIT_FACTOR / best.cost;
    //     }
    // }
    private void updatePheromoneGlobal(double[][] pheromone, TSPSolution bestSoFar, int n) {
    double delta = 1.0 / bestSoFar.cost; // Δτ = 1 / L^bs
    for (int i = 0; i < n; i++) {
        int city1 = bestSoFar.tour[i];
        int city2 = bestSoFar.tour[(i + 1) % n];
        pheromone[city1][city2] = (1 - TSPConfig.RHO) * pheromone[city1][city2] + TSPConfig.RHO * delta;
        pheromone[city2][city1] = pheromone[city1][city2];  
    }
}
}
