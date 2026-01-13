package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import tsp_project.utils.TSPUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GA implements Algorithm {
    @Override
    public String getName() {
        return "GA";
    }

    @Override
    public String getParameters() {
        return "PopSize: " + TSPConfig.POPULATION_SIZE + 
               ", Crossover: " + TSPConfig.CROSSOVER_PROB + 
               ", Mutation: " + TSPConfig.MUTATION_PROB + 
               ", Tournament: " + TSPConfig.TOURNAMENT_SIZE;
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        return solveWithBudget(instance, TSPConfig.MAX_EVALUATIONS, null);
    }

    public TSPSolution solveWithBudget(TSPInstance instance, int budget) {
        return solveWithBudget(instance, budget, null);
    }

    public TSPSolution solveWithBudget(TSPInstance instance, int budget, TSPSolution seed) {
        long startTime = System.currentTimeMillis();
        int n = instance.size;
        TSPSolution[] population = new TSPSolution[TSPConfig.POPULATION_SIZE];

        for (int i = 0; i < TSPConfig.POPULATION_SIZE; i++) {
            if (i == 0 && seed != null) {
                population[i] = new TSPSolution(seed.tour, seed.cost);
            } else {
                int[] tour = TSPUtils.generateRandomTour(n);
                int cost = TSPUtils.calculateTourCost(tour, instance.distance, n);
                population[i] = new TSPSolution(tour, cost);
            }
        }

        int evaluations = TSPConfig.POPULATION_SIZE;
        TSPSolution bestSolution = population[0];
        for (int i = 1; i < population.length; i++) {
            if (population[i].cost < bestSolution.cost) {
                bestSolution = population[i];
            }
        }

        if (evaluations >= budget) {
            long endTime = System.currentTimeMillis();
            bestSolution.setExecutionTime(endTime - startTime);
            return bestSolution;
        }

        while (evaluations < budget) {
            TSPSolution[] parents = tournamentSelection(population);
            int[] childTour = orderCrossover(parents[0].tour, parents[1].tour, n);

            if (ThreadLocalRandom.current().nextDouble() < TSPConfig.MUTATION_PROB) {
                mutate(childTour, n);
            }

            int childCost = TSPUtils.calculateTourCost(childTour, instance.distance, n);
            evaluations++;

            int worstIndex = findWorstIndex(population);
            population[worstIndex] = new TSPSolution(childTour, childCost);

            if (childCost < bestSolution.cost) {
                bestSolution = population[worstIndex];
            }
        }

        long endTime = System.currentTimeMillis();
        bestSolution.setExecutionTime(endTime - startTime);
        return bestSolution;
    }

    private TSPSolution[] tournamentSelection(TSPSolution[] population) {
        TSPSolution[] parents = new TSPSolution[2];
        for (int p = 0; p < 2; p++) {
            TSPSolution best = null;
            for (int i = 0; i < TSPConfig.TOURNAMENT_SIZE; i++) {
                int idx = ThreadLocalRandom.current().nextInt(TSPConfig.POPULATION_SIZE);
                if (best == null || population[idx].cost < best.cost) {
                    best = population[idx];
                }
            }
            parents[p] = best;
        }
        return parents;
    }

    private int[] orderCrossover(int[] parent1, int[] parent2, int n) {
        int[] child = new int[n];
        Arrays.fill(child, -1);

        int start = ThreadLocalRandom.current().nextInt(n);
        int end = ThreadLocalRandom.current().nextInt(n);

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        for (int i = start; i <= end; i++) {
            child[i] = parent1[i];
        }

        int childIndex = (end + 1) % n;
        for (int i = 0; i < n; i++) {
            int city = parent2[(end + 1 + i) % n];
            if (!TSPUtils.contains(child, city)) {
                child[childIndex] = city;
                childIndex = (childIndex + 1) % n;
            }
        }

        return child;
    }

    private void mutate(int[] tour, int n) {
        int i = ThreadLocalRandom.current().nextInt(n);
        int j = ThreadLocalRandom.current().nextInt(n);
        int temp = tour[i];
        tour[i] = tour[j];
        tour[j] = temp;
    }

    private int findWorstIndex(TSPSolution[] population) {
        int worstIdx = 0;
        for (int i = 1; i < population.length; i++) {
            if (population[i].cost > population[worstIdx].cost) {
                worstIdx = i;
            }
        }
        return worstIdx;
    }
}
