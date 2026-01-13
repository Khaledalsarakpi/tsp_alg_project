package tsp_project.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class TSPUtils {

    public static int[] generateRandomTour(int n) {
        int[] tour = new int[n];
        for (int i = 0; i < n; i++) {
            tour[i] = i;
        }
        shuffleArray(tour);
        return tour;
    }

    public static void shuffleArray(int[] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int index = ThreadLocalRandom.current().nextInt(i + 1);
            int temp = array[index];
            array[index] = array[i];
            array[i] = temp;
        }
    }

    public static int calculateTourCost(int[] tour, int[][] distance, int n) {
        int cost = 0;
        for (int i = 0; i < n - 1; i++) {
            cost += distance[tour[i]][tour[i + 1]];
        }
        cost += distance[tour[n - 1]][tour[0]];
        return cost;
    }

    public static double calculateDeviation(int cost, int bestKnown) {
        if (bestKnown == 0) {
            return 0;
        }
        return ((double) (cost - bestKnown) / bestKnown) * 100.0;
    }

    public static double calculateStdDev(List<Double> values, double mean) {
        double sumSq = 0.0;
        for (double v : values) {
            sumSq += Math.pow(v - mean, 2);
        }
        return Math.sqrt(sumSq / values.size());
    }

    public static boolean contains(int[] array, int value) {
        for (int v : array) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }

    public static int getBestKnown(String instanceName) {
        // Source for optimal values: http://comopt.ifi.uni-heidelberg.de/software/TSPLIB95/STSP.html
        Map<String, Integer> bestKnownValues = new HashMap<>();
        bestKnownValues.put("a280", 2579);
        bestKnownValues.put("berlin52", 7542);
        bestKnownValues.put("brazil58", 25355);
        bestKnownValues.put("brg180", 1950);
        bestKnownValues.put("d198", 15780);
        bestKnownValues.put("eil101", 629);
        bestKnownValues.put("eil51", 426);
        bestKnownValues.put("eil76", 538);
        bestKnownValues.put("gil262", 2378);
        bestKnownValues.put("gr120", 6942);
        bestKnownValues.put("gr137", 69853);
        bestKnownValues.put("gr202", 40160);
        bestKnownValues.put("gr229", 134602);
        bestKnownValues.put("gr96", 55209);
        bestKnownValues.put("kroa200", 29368);
        bestKnownValues.put("krob150", 26130);
        bestKnownValues.put("krob200", 29437);
        bestKnownValues.put("kroc100", 20749);
        bestKnownValues.put("krod100", 21294);
        bestKnownValues.put("kroe100", 22068);
        bestKnownValues.put("lin105", 14379);
        bestKnownValues.put("pr107", 44303);
        bestKnownValues.put("pr124", 59030);
        bestKnownValues.put("pr136", 96772);
        bestKnownValues.put("pr144", 58537);
        bestKnownValues.put("pr152", 73682);
        bestKnownValues.put("rat195", 2323);
        bestKnownValues.put("rat99", 1211);
        bestKnownValues.put("ts225", 126643);
        bestKnownValues.put("u159", 42080);

        return bestKnownValues.getOrDefault(instanceName.toLowerCase(), 0);
    }
}
