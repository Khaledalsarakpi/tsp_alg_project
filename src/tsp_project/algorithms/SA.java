package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import tsp_project.utils.TSPUtils;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

public class SA implements Algorithm {
    @Override
    public String getName() {
        return "SA";
    }

    @Override
    public String getParameters() {
        return "InitialTemp: 0.1*Cost, Cooling: 0.999, Iterations: " + TSPConfig.SA_MAX_ITERATIONS;
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        return refineWithBudget(new TSPSolution(TSPUtils.generateRandomTour(instance.size), 0), instance,
                TSPConfig.MAX_EVALUATIONS, 0.1);
    }

    public TSPSolution refineWithBudget(TSPSolution initialSolution, TSPInstance instance, int budget) {
        return refineWithBudget(initialSolution, instance, budget, 0.1);
    }

    public TSPSolution refineWithBudget(TSPSolution initialSolution, TSPInstance instance, int budget,
            double initialTempRatio) {
        long startTime = System.currentTimeMillis();
        int n = instance.size;
        int[] currentTour = initialSolution.tour.clone();
        int currentCost = initialSolution.cost == 0 ? TSPUtils.calculateTourCost(currentTour, instance.distance, n)
                : initialSolution.cost;

        int[] bestTour = currentTour.clone();
        int bestCost = currentCost;

        double temperature = currentCost * initialTempRatio;
        int evaluations = 1;

        boolean use3Opt = n > TSPConfig.LARGE_INSTANCE_THRESHOLD;

        while (evaluations < budget) {
            for (int iter = 0; iter < TSPConfig.SA_MAX_ITERATIONS && evaluations < budget; iter++) {
                int[] neighborTour = currentTour.clone();

                if (use3Opt) {
                    threeOptSwap(neighborTour, n);
                } else {
                    twoOptSwap(neighborTour, n);
                }

                int neighborCost = TSPUtils.calculateTourCost(neighborTour, instance.distance, n);
                evaluations++;

                if (neighborCost < currentCost ||
                        Math.exp((currentCost - neighborCost) / temperature) > ThreadLocalRandom.current()
                                .nextDouble()) {
                    currentTour = neighborTour;
                    currentCost = neighborCost;

                    if (currentCost < bestCost) {
                        bestTour = currentTour.clone();
                        bestCost = currentCost;
                    }
                }
            }

            temperature *= TSPConfig.SA_COOLING_RATE;
            if (temperature < 0.001) {
                break;
            }
        }

        TSPSolution result = new TSPSolution(bestTour, bestCost);
        long endTime = System.currentTimeMillis();
        result.setExecutionTime(endTime - startTime);
        return result;
    }

    public void twoOptSwap(int[] tour, int n) {
        int i = ThreadLocalRandom.current().nextInt(1, n - 2);
        int j = ThreadLocalRandom.current().nextInt(i + 1, n);
        reverseSegment(tour, i, j);
    }

    public void threeOptSwap(int[] tour, int n) {
        int i = ThreadLocalRandom.current().nextInt(1, n - 3);
        int j = ThreadLocalRandom.current().nextInt(i + 1, n - 1);
        int k = ThreadLocalRandom.current().nextInt(j + 1, n);

        int moveType = ThreadLocalRandom.current().nextInt(8);

        switch (moveType) {
            case 0:
                reverseSegment(tour, i, j);
                break;
            case 1:
                reverseSegment(tour, j, k);
                break;
            case 2:
                int[] temp = Arrays.copyOfRange(tour, i, j);
                System.arraycopy(tour, j, tour, i, k - j);
                System.arraycopy(temp, 0, tour, i + (k - j), temp.length);
                break;
            case 3:
                reverseSegment(tour, i, j);
                reverseSegment(tour, j, k);
                break;
            default:
                twoOptSwap(tour, n);
        }
    }

    public void reverseSegment(int[] tour, int i, int j) {
        while (i < j) {
            int temp = tour[i];
            tour[i] = tour[j];
            tour[j] = temp;
            i++;
            j--;
        }
    }
}
