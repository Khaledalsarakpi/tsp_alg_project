package tsp_project;

import java.io.*;
import java.util.*;
import tsp_project.algorithms.*;
import tsp_project.config.TSPConfig;
import tsp_project.model.ExperimentResult;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import tsp_project.utils.TSPUtils;

/**
 * TSP Solver - Enhanced Metaheuristic Algorithms
 * Main entry point for running experiments and generating reports.
 */
public class TSPSolver {

    public static void main(String[] args) {
        printHeader();

        new File(TSPConfig.RESULTS_DIR).mkdirs();

        List<TSPInstance> instances = TSPInstance.loadFromDirectory(TSPConfig.INSTANCE_DIR);
        if (instances.isEmpty()) {
            System.err.println(" [ERROR] No TSP instances found in " + TSPConfig.INSTANCE_DIR);
            return;
        }

        List<Object> algorithms = Arrays.asList(
//                new SA(),
//                new TS(),
//                new GA(),
//                new GA_SA_TS(),
                new ACS()
//                new ACS_SA_TS()
        );

        Map<String, Map<String, ExperimentResult>> allExperiments = new LinkedHashMap<>();

        for (TSPInstance instance : instances) {
            printInstanceHeader(instance);

            // Print Table Header
            String format = "| %-18s | %-10s | %-10s | %-9s | %-8s | %-8s |%n";
            System.out.println("+" + "-".repeat(18 + 2) + "+" + "-".repeat(10 + 2) + "+" + "-".repeat(10 + 2) + "+"
                    + "-".repeat(9 + 2) + "+" + "-".repeat(8 + 2) + "+" + "-".repeat(8 + 2) + "+");
            System.out.printf(format, "Algorithm", "Best Cost", "Gap(%)", "AvgDev(%)", "StdDev", "Time(s)");
            System.out.println("+" + "-".repeat(18 + 2) + "+" + "-".repeat(10 + 2) + "+" + "-".repeat(10 + 2) + "+"
                    + "-".repeat(9 + 2) + "+" + "-".repeat(8 + 2) + "+" + "-".repeat(8 + 2) + "+");

            Map<String, ExperimentResult> instanceResults = new LinkedHashMap<>();

            for (Object algoObj : algorithms) {
                if (algoObj instanceof Algorithm) {
                    Algorithm algo = (Algorithm) algoObj;
                    // System.out.print(" Executing " + algo.getName() + "...");
                    // Silent execution to keep log clean, or maybe a simple progress indicator?
                    // Let's print a placeholder line or just wait.
                    // For professional logs, usually we print the row AFTER computation.

                    Map<String, ExperimentResult> results = runAlgorithm(algo, instance);
                    instanceResults.putAll(results);

                    results.forEach((name, result) -> {
                        double gap = (instance.bestKnown > 0)
                                ? TSPUtils.calculateDeviation(result.bestCost, instance.bestKnown)
                                : 0.0;
                        System.out.printf(format,
                                truncate(name, 18),
                                result.bestCost,
                                (instance.bestKnown > 0 ? String.format("%.2f%%", gap) : "N/A"),
                                String.format("%.2f", result.avgDev),
                                String.format("%.2f", result.stdDev),
                                String.format("%.2f", result.avgTime));
                    });
                }
            }
            System.out.println("+" + "-".repeat(18 + 2) + "+" + "-".repeat(10 + 2) + "+" + "-".repeat(10 + 2) + "+"
                    + "-".repeat(9 + 2) + "+" + "-".repeat(8 + 2) + "+" + "-".repeat(8 + 2) + "+");
            System.out.println(); // Empty line between instances

            allExperiments.put(instance.name, instanceResults);
        }

        saveComprehensiveReport(allExperiments, instances);
        saveMarkdownReport(allExperiments, instances);
        printFooter();
    }

    private static void printHeader() {
        System.out.println("======================================================================================");
        System.out.println("                          TSP METAHEURISTIC SOLVER v2.0                               ");
        System.out.println("       Academic Research Environment - " + new java.util.Date());
        System.out.println("======================================================================================");

        System.out.println("  1. Global Configuration:");
        System.out.printf("     %-30s : %d%n", "Max Evaluations", TSPConfig.MAX_EVALUATIONS);
        System.out.printf("     %-30s : %d%n", "Independent Runs", TSPConfig.INDEPENDENT_RUNS);
        System.out.println();

        System.out.println("  2. Algorithm Parameters (Standalone & Hybrid Components):");

        System.out.println("     [Genetic Algorithm - GA]");
        System.out.printf("       %-28s : %d%n", "Population Size", TSPConfig.POPULATION_SIZE);
        System.out.printf("       %-28s : %.2f%n", "Crossover Probability", TSPConfig.CROSSOVER_PROB);
        System.out.printf("       %-28s : %.2f%n", "Mutation Probability", TSPConfig.MUTATION_PROB);
        System.out.printf("       %-28s : %d%n", "Tournament Size", TSPConfig.TOURNAMENT_SIZE);
        System.out.println();

        System.out.println("     [Simulated Annealing - SA]");
        System.out.printf("       %-28s : %.2f%n", "Cooling Rate", TSPConfig.SA_COOLING_RATE);
        System.out.printf("       %-28s : %d%n", "Max Iterations per Temp", TSPConfig.SA_MAX_ITERATIONS);
        System.out.printf("       %-28s : %s%n", "Neighborhood Structure",
                "2-Opt (3-Opt if N > " + TSPConfig.LARGE_INSTANCE_THRESHOLD + ")");
        System.out.printf("       %-28s : %s%n", "Initial Temperature",
                "Adaptive (0.1 * Cost for Standalone, 0.002 * Cost for Hybrid)");
        System.out.println();

        System.out.println("     [Tabu Search - TS]");
        System.out.printf("       %-28s : %.1f * N (Adaptive)%n", "Tabu Tenure Factor", TSPConfig.TS_TENURE_FACTOR);
        System.out.printf("       %-28s : %d (Small), %d (Large)%n", "Neighbors Evaluated",
                TSPConfig.TS_NEIGHBORS_SMALL, TSPConfig.TS_NEIGHBORS_LARGE);
        System.out.printf("       %-28s : %s%n", "Move Type", "2-Opt Best Improvement");
        System.out.println();

        System.out.println("     [Ant Colony System - ACS]");
        System.out.printf("       %-28s : %d%n", "Number of Ants", TSPConfig.NUM_ANTS);
        System.out.printf("       %-28s : %.1f (Alpha), %.1f (Beta)%n", "Pheromone/Heuristic Weight", TSPConfig.ALPHA,
                TSPConfig.BETA);
        System.out.printf("       %-28s : %.1f (Rho), %.1f (Q0)%n", "Evaporation/Exploitation", TSPConfig.RHO,
                TSPConfig.Q0);
        System.out.println();

        System.out.println("  3. Hybrid Strategy Architecture (GA/ACS -> SA/TS):");
        System.out.println("     This strategy executes a multi-stage optimization process:");
        System.out.println("     Phase 1: Global Exploration (GA or ACS)");
        System.out.printf("       - Budget Allocated             : %.0f%% (%d evaluations)%n",
                TSPConfig.BASE_ALG_FACTOR * 100, (int) (TSPConfig.MAX_EVALUATIONS * TSPConfig.BASE_ALG_FACTOR));
        System.out.println(
                "       - Goal                         : Rapidly converge to a high-quality basin of attraction.");

        System.out.println("     Phase 2: Local Refinement (Parallel Execution)");
        System.out.printf("       - Budget Allocated             : %.0f%% (%d evaluations) per branch%n",
                TSPConfig.SECOND_ALG_FACTOR * 100, (int) (TSPConfig.MAX_EVALUATIONS * TSPConfig.SECOND_ALG_FACTOR));
        System.out.println(
                "       - Branch A (SA)                : Refines using Simulated Annealing with low initial temp (0.002).");
        System.out.println("       - Branch B (TS)                : Refines using Tabu Search with adaptive memory.");
        System.out.println("       - Final Output                 : The best solution found among all branches.");

        System.out.println("======================================================================================\n");
    }

    private static void printInstanceHeader(TSPInstance instance) {
        System.out.println(">>> PROCESSING INSTANCE: " + instance.name + " (Size: " + instance.size + ")");
        System.out.println("    Best Known Opt: " + (instance.bestKnown > 0 ? instance.bestKnown : "Unknown"));
    }

    private static void printFooter() {
        System.out.println("======================================================================================");
        System.out.println("  Execution Completed Successfully.");
        System.out.println("  Reports generated in: " + TSPConfig.RESULTS_DIR);
        System.out.println("======================================================================================");
    }

    private static String truncate(String str, int width) {
        if (str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }

    private static Map<String, ExperimentResult> runAlgorithm(Algorithm algo, TSPInstance instance) {
        Map<String, List<Double>> deviations = new HashMap<>();
        Map<String, List<Long>> times = new HashMap<>();
        Map<String, TSPSolution> bestSolutions = new HashMap<>();

        for (int run = 0; run < TSPConfig.INDEPENDENT_RUNS; run++) {
            long startTime = System.currentTimeMillis();
            Map<String, TSPSolution> solutions = algo.solveMulti(instance);
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime; // This is total time for all branches

            solutions.forEach((key, solution) -> {
                deviations.computeIfAbsent(key, k -> new ArrayList<>())
                        .add(TSPUtils.calculateDeviation(solution.cost, instance.bestKnown));
                // Use the specific execution time reported by the algorithm/solution
                // This ensures correct timing for parallel/hybrid branches (e.g. GA+SA vs
                // GA+TS)
                long time = solution.executionTime > 0 ? solution.executionTime : duration;
                times.computeIfAbsent(key, k -> new ArrayList<>()).add(time);

                if (!bestSolutions.containsKey(key) || solution.cost < bestSolutions.get(key).cost) {
                    bestSolutions.put(key, solution);
                }
            });
        }

        Map<String, ExperimentResult> results = new HashMap<>();
        bestSolutions.forEach((key, bestSol) -> {
            List<Double> devs = deviations.get(key);
            List<Long> ts = times.get(key);

            double avgDev = devs.stream().mapToDouble(d -> d).average().orElse(0);
            double stdDev = TSPUtils.calculateStdDev(devs, avgDev);
            double avgTime = ts.stream().mapToDouble(t -> t / 1000.0).average().orElse(0);

            results.put(key, new ExperimentResult(avgDev, stdDev, avgTime, bestSol.cost,
                    Arrays.stream(bestSol.tour).boxed().toList(),
                    algo.getParameters()));
        });

        return results;
    }

    private static void saveMarkdownReport(Map<String, Map<String, ExperimentResult>> allExperiments,
            List<TSPInstance> instances) {
        String reportPath = TSPConfig.RESULTS_DIR + "final_report.md";
        try (PrintWriter pw = new PrintWriter(new File(reportPath))) {
            pw.println("# Academic Report for TSP Metaheuristics");
            pw.println();
            pw.println("**Date:** " + new java.util.Date());
            pw.println();

            // ==========================================
            // Detailed Configuration Section
            // ==========================================
            pw.println("## 1. Experimental Configuration");
            pw.println(
                    "This section details the global configuration and algorithm-specific parameters used in this study.");
            pw.println();

            pw.println("### 1.1 General Settings");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Max Evaluations** | " + TSPConfig.MAX_EVALUATIONS
                    + " | Maximum number of function evaluations per run |");
            pw.println("| **Independent Runs** | " + TSPConfig.INDEPENDENT_RUNS
                    + " | Number of repetitions to ensure statistical validity |");
            pw.println("| **Instances Loaded** | " + instances.size() + " | Number of TSPLIB instances tested |");
            pw.println();

            pw.println("### 1.2 Genetic Algorithm (GA) Parameters");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Population Size** | " + TSPConfig.POPULATION_SIZE
                    + " | Number of individuals in the population |");
            pw.println("| **Crossover Probability** | " + TSPConfig.CROSSOVER_PROB
                    + " | Probability of applying crossover operator |");
            pw.println("| **Mutation Probability** | " + TSPConfig.MUTATION_PROB
                    + " | Probability of applying mutation operator |");
            pw.println(
                    "| **Tournament Size** | " + TSPConfig.TOURNAMENT_SIZE + " | Size of tournament for selection |");
            pw.println();

            pw.println("### 1.3 Simulated Annealing (SA) Parameters");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Cooling Rate** | " + TSPConfig.SA_COOLING_RATE
                    + " | Rate at which temperature decreases (geometric cooling) |");
            pw.println("| **Max Iterations** | " + TSPConfig.SA_MAX_ITERATIONS
                    + " | Maximum iterations per temperature level |");
            pw.println(
                    "| **Initial Temp Strategy** | 0.1 * Initial Cost | Adaptive initial temperature based on solution quality |");
            pw.println();

            pw.println("### 1.4 Tabu Search (TS) Parameters");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Tenure Factor** | " + TSPConfig.TS_TENURE_FACTOR
                    + " | Factor to determine tabu list size based on problem size |");
            pw.println("| **Neighbors (Small)** | " + TSPConfig.TS_NEIGHBORS_SMALL
                    + " | Neighborhood size for instances <= 1000 cities |");
            pw.println("| **Neighbors (Large)** | " + TSPConfig.TS_NEIGHBORS_LARGE
                    + " | Neighborhood size for instances > 1000 cities |");
            pw.println();

            pw.println("### 1.5 Ant Colony System (ACS) Parameters");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Number of Ants** | " + TSPConfig.NUM_ANTS
                    + " | Number of ants constructing solutions per iteration |");
            pw.println("| **Alpha** | " + TSPConfig.ALPHA + " | Importance of pheromone trail |");
            pw.println("| **Beta** | " + TSPConfig.BETA + " | Importance of heuristic information (visibility) |");
            pw.println("| **Rho** | " + TSPConfig.RHO + " | Pheromone evaporation rate |");
            pw.println("| **Q0** | " + TSPConfig.Q0
                    + " | Probability of selecting best move (exploitation vs exploration) |");
            pw.println("| **Candidate List** | " + TSPConfig.ACS_CANDIDATE_LIST_SIZE
                    + " | Size of candidate list for nearest neighbors |");
            pw.println();

            pw.println("### 1.6 Hybrid Strategy Architecture (GA/ACS -> SA/TS)");
            pw.println("The hybrid strategy combines global exploration with parallel local refinement.");
            pw.println();
            pw.println("**Phase 1: Global Exploration (GA or ACS)**");
            pw.println("- **Budget:** " + String.format("%.0f%%", TSPConfig.BASE_ALG_FACTOR * 100)
                    + " of max evaluations.");
            pw.println("- **Goal:** Rapidly converge to a promising basin of attraction.");
            pw.println();
            pw.println("**Phase 2: Local Refinement (Parallel Branches)**");
            pw.println("- **Budget:** " + String.format("%.0f%%", TSPConfig.SECOND_ALG_FACTOR * 100)
                    + " of max evaluations per branch.");
            pw.println();
            pw.println("**Branch A: Simulated Annealing (Refinement Mode)**");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Initial Temp** | 0.002 * Cost | Low temperature for fine-tuning |");
            pw.println("| **Cooling Rate** | " + TSPConfig.SA_COOLING_RATE + " | Geometric cooling schedule |");
            pw.println(
                    "| **Max Iterations** | " + TSPConfig.SA_MAX_ITERATIONS + " | Iterations per temperature step |");
            pw.println();
            pw.println("**Branch B: Tabu Search (Refinement Mode)**");
            pw.println("| Parameter | Value | Description |");
            pw.println("| :--- | :--- | :--- |");
            pw.println("| **Tabu Tenure** | " + TSPConfig.TS_TENURE_FACTOR + " * N | Adaptive memory size |");
            pw.println("| **Neighbors** | " + TSPConfig.TS_NEIGHBORS_SMALL + " / " + TSPConfig.TS_NEIGHBORS_LARGE
                    + " | Sampled neighborhood size (Small/Large instances) |");
            pw.println();

            // ==========================================
            // Algorithm Descriptions
            // ==========================================
            pw.println("## 2. Algorithm Descriptions");
            Map<String, String[]> algoDesc = new HashMap<>();
            algoDesc.put("ACS", new String[] {
                    "Path construction via ant colony pheromone updates",
                    "Exploration/exploitation with q0; local/global pheromone updates"
            });
            algoDesc.put("SA", new String[] {
                    "Trajectory improvement via temporary acceptance of worse moves",
                    "Gradual cooling schedule controlling acceptance"
            });
            algoDesc.put("TS", new String[] {
                    "Local search with memory to avoid cycles",
                    "Tabu list, best admissible move, aspiration mechanism"
            });
            algoDesc.put("GA", new String[] {
                    "Population-based evolution of tours with crossover and mutation",
                    "Selection, crossover, mutation, and replacement based on fitness"
            });
            algoDesc.put("GA+(SA/TS)", new String[] {
                    "Multi-stage Hybrid: GA for global search followed by parallel SA/TS refinement",
                    "Combines exploration of GA with exploitation of SA and TS"
            });
            algoDesc.put("ACS+(SA/TS)", new String[] {
                    "Multi-stage Hybrid: ACS for global search followed by parallel SA/TS refinement",
                    "Combines exploration of ACS with exploitation of SA and TS"
            });

            pw.println("| Algorithm | Objective | Principle |");
            pw.println("| :--- | :--- | :--- |");

            // We use a set of known algorithms to keep this table static and clean,
            // or we can iterate over results. Let's iterate over results to be dynamic but
            // use descriptions.
            // Actually, let's just list the ones we have descriptions for to be safe and
            // academic.
            algoDesc.forEach((key, desc) -> {
                pw.println("| **" + key + "** | " + desc[0] + " | " + desc[1] + " |");
            });
            pw.println();

            // ==========================================
            // Results
            // ==========================================
            pw.println("## 3. Computational Results");

            pw.println("### 3.1 Detailed Results per Instance");
            allExperiments.forEach((instanceName, results) -> {
                TSPInstance instance = instances.stream().filter(i -> i.name.equals(instanceName)).findFirst()
                        .orElse(null);
                int optimal = (instance != null) ? instance.bestKnown : 0;
                int size = (instance != null) ? instance.size : 0;
                pw.println("#### Instance: " + instanceName + " (n=" + size + ")");
                pw.println("- **Optimal/Best Known:** " + (optimal > 0 ? optimal : "Unknown"));
                pw.println();

                // Table
                pw.println("| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |");
                pw.println("| :--- | :--- | :--- | :--- | :--- | :--- |");

                results.entrySet().stream()
                        .sorted(Comparator.comparingDouble(e -> e.getValue().avgDev))
                        .forEach(e -> {
                            String algoName = e.getKey();
                            ExperimentResult res = e.getValue();
                            double devToOptimal = optimal > 0 ? TSPUtils.calculateDeviation(res.bestCost, optimal)
                                    : 0.0;

                            pw.printf("| %s | %d | %s | %.2f | %.2f | %.2f |%n",
                                    algoName,
                                    res.bestCost,
                                    (optimal > 0 ? String.format("%.2f", devToOptimal) : "N/A"),
                                    res.avgDev,
                                    res.stdDev,
                                    res.avgTime);
                        });
                pw.println();
            });

            pw.println("### 3.2 Global Performance Summary");
            Map<String, List<ExperimentResult>> algoToResults = new HashMap<>();
            allExperiments.values().forEach(instanceMap -> {
                instanceMap.forEach((algoName, res) -> {
                    algoToResults.computeIfAbsent(algoName, k -> new ArrayList<>()).add(res);
                });
            });

            List<Map.Entry<String, Double>> rankings = algoToResults.entrySet().stream()
                    .map(e -> Map.entry(e.getKey(),
                            e.getValue().stream().mapToDouble(r -> r.avgDev).average().orElse(0.0)))
                    .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                    .toList();

            pw.println("| Rank | Algorithm | Avg Deviation (%) | Avg Time (s) |");
            pw.println("| :--- | :--- | :--- | :--- |");
            for (int i = 0; i < rankings.size(); i++) {
                String algoName = rankings.get(i).getKey();
                double globalAvgDev = rankings.get(i).getValue();
                double globalAvgTime = algoToResults.get(algoName).stream().mapToDouble(r -> r.avgTime).average()
                        .orElse(0.0);
                pw.printf("| **%d** | %s | %.2f | %.2f |%n", (i + 1), algoName, globalAvgDev, globalAvgTime);
            }
            pw.println();

            pw.println("### 3.3 Unified Comparison Table");
            // Prepare sorted algorithm names
            List<String> algoNames = new ArrayList<>(algoToResults.keySet());
            Collections.sort(algoNames);

            // Header
            StringBuilder header = new StringBuilder("| Instance | Optimal |");
            StringBuilder sep = new StringBuilder("| :--- | :---: |");
            for (String a : algoNames) {
                header.append(" ").append(a).append(" (Best) | ")
                        .append(a).append(" (Gap%) |");
                sep.append(" :---: | :---: |");
            }
            pw.println(header.toString());
            pw.println(sep.toString());

            // Rows
            allExperiments.forEach((instanceName, results) -> {
                TSPInstance inst = instances.stream().filter(i -> i.name.equals(instanceName)).findFirst().orElse(null);
                int optimal = inst != null ? inst.bestKnown : 0;
                StringBuilder row = new StringBuilder();
                row.append("| **").append(instanceName).append("** | ")
                        .append(optimal > 0 ? optimal : "-").append(" |");

                for (String a : algoNames) {
                    ExperimentResult r = results.get(a);
                    if (r != null) {
                        double gap = optimal > 0 ? TSPUtils.calculateDeviation(r.bestCost, optimal) : 0.0;
                        row.append(" ").append(r.bestCost).append(" | ")
                                .append(optimal > 0 ? String.format("%.2f", gap) : "-").append(" |");
                    } else {
                        row.append(" - | - |");
                    }
                }
                pw.println(row.toString());
            });
            pw.println();

            // ==========================================
            // Relative Improvement Analysis
            // ==========================================
            if (!rankings.isEmpty()) {
                pw.println("### 3.4 Relative Improvement Analysis");
                String bestAlgoName = rankings.get(0).getKey();
                double bestAlgoDev = rankings.get(0).getValue();

                pw.println("Comparing the Best Algorithm (**" + bestAlgoName + "**) against other approaches.");
                pw.println(
                        "The **Relative Improvement (RI)** is calculated as: `(Other_Dev - Best_Dev) / Other_Dev * 100`.");
                pw.println();
                pw.println(
                        "| Compared Algorithm | Avg Dev (%) | **" + bestAlgoName + "** Dev (%) | Improvement (RI) |");
                pw.println("| :--- | :--- | :--- | :--- |");

                for (int i = 1; i < rankings.size(); i++) {
                    String otherName = rankings.get(i).getKey();
                    double otherDev = rankings.get(i).getValue();
                    double improvement = 0.0;
                    if (otherDev > 0.0001) { // Avoid division by zero
                        improvement = ((otherDev - bestAlgoDev) / otherDev) * 100.0;
                    } else {
                        improvement = 0.0;
                    }

                    pw.printf("| %s | %.2f | %.2f | **%.2f%%** |%n",
                            otherName, otherDev, bestAlgoDev, improvement);
                }
                pw.println();
            }

            pw.println("## 4. Conclusion");
            pw.println(
                    "This report presents a detailed performance analysis of the implemented metaheuristic algorithms. The Hybrid approaches demonstrate the effectiveness of combining global search (GA/ACS) with local refinement (SA/TS).");

            pw.println();
            pw.println("## 5. Metric Definitions");
            pw.println("| Metric | Definition |");
            pw.println("| :--- | :--- |");
            pw.println(
                    "| **Gap (%)** | Percentage deviation from the Best Known Solution (BKS). Calculated as `((BestCost - BKS) / BKS) * 100`. 0% indicates an optimal solution. |");
            pw.println(
                    "| **Avg Dev (%)** | Average deviation of all independent runs from the BKS. Indicates the stability of the algorithm. |");
            pw.println(
                    "| **Std Dev** | Standard deviation of the deviation values. Lower values indicate more consistent performance. |");
            pw.println(
                    "| **Time (s)** | Average execution time in seconds for a complete run (including all phases for hybrids). |");

        } catch (IOException e) {
            System.err.println("Error saving markdown report: " + e.getMessage());
        }
    }

    private static void saveComprehensiveReport(Map<String, Map<String, ExperimentResult>> allExperiments,
            List<TSPInstance> instances) {
        String reportPath = TSPConfig.RESULTS_DIR + "final_report.txt";
        try (PrintWriter pw = new PrintWriter(new File(reportPath))) {
            pw.println("==========================================================================");
            pw.println("                FINAL TSP METAHEURISTICS EXPERIMENT REPORT");
            pw.println("                Date: " + new java.util.Date());
            pw.println("                Max Evaluations: " + TSPConfig.MAX_EVALUATIONS);
            pw.println("                Independent Runs: " + TSPConfig.INDEPENDENT_RUNS);
            pw.println("==========================================================================");

            // Detailed Instance Results
            allExperiments.forEach((instanceName, results) -> {
                TSPInstance instance = instances.stream().filter(i -> i.name.equals(instanceName)).findFirst()
                        .orElse(null);
                int optimal = (instance != null) ? instance.bestKnown : 0;

                pw.println(
                        "\nINSTANCE: " + instanceName + " (Size: " + (instance != null ? instance.size : "??") + ")");
                pw.println("OPTIMAL : " + (optimal > 0 ? optimal : "Unknown"));
                pw.println("-".repeat(50));

                results.forEach((algoName, res) -> {
                    double devToOptimal = optimal > 0 ? TSPUtils.calculateDeviation(res.bestCost, optimal) : 0.0;
                    int gap = optimal > 0 ? (res.bestCost - optimal) : 0;
                    pw.printf("  %-10s | Best: %-8d | Avg Dev: %-7.2f%% | Std: %-6.2f | Time: %-5.2fs%n",
                            algoName, res.bestCost, res.avgDev, res.stdDev, res.avgTime);
                    pw.println("    Parameters : " + res.parameters);
                    pw.println("    Best Path  : " + res.bestTour);
                    pw.println("    Optimal Gap: " + (optimal > 0 ? gap : "Unknown") +
                            (optimal > 0 ? (" (" + String.format("%.2f", devToOptimal) + "%)") : ""));
                });
                pw.println(".".repeat(74));
            });

            // Global Statistics & Comparison
            pw.println("\n\n" + "=".repeat(74));
            pw.println("                       GLOBAL ALGORITHM COMPARISON");
            pw.println("=".repeat(74));
            pw.printf("%-15s | %-15s | %-15s | %-15s%n", "Algorithm", "Avg Deviation", "Avg Time (s)", "Rank");
            pw.println("-".repeat(74));

            Map<String, List<ExperimentResult>> algoToResults = new HashMap<>();
            allExperiments.values().forEach(instanceMap -> {
                instanceMap.forEach((algoName, res) -> {
                    algoToResults.computeIfAbsent(algoName, k -> new ArrayList<>()).add(res);
                });
            });

            List<Map.Entry<String, Double>> rankings = algoToResults.entrySet().stream()
                    .map(e -> {
                        double avgDev = e.getValue().stream().mapToDouble(r -> r.avgDev).average().orElse(0.0);
                        return Map.entry(e.getKey(), avgDev);
                    })
                    .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                    .toList();

            for (int i = 0; i < rankings.size(); i++) {
                String algoName = rankings.get(i).getKey();
                double globalAvgDev = rankings.get(i).getValue();
                double globalAvgTime = algoToResults.get(algoName).stream()
                        .mapToDouble(r -> r.avgTime).average().orElse(0.0);

                pw.printf("%-15s | %-14.2f%% | %-14.2fs | #%-2d%n",
                        algoName, globalAvgDev, globalAvgTime, (i + 1));
            }

            pw.println("=".repeat(74));

            // Relative Improvement Table against best algorithm
            pw.println("\nRELATIVE IMPROVEMENT AGAINST BEST ALGORITHM");
            pw.println("-".repeat(74));
            String bestAlgoName = rankings.get(0).getKey();
            double bestAvgDev = rankings.get(0).getValue();
            Map<String, Integer> nisCount = new HashMap<>();
            allExperiments.forEach((instName, resMap) -> {
                String winner = resMap.entrySet().stream()
                        .min(Comparator.comparingDouble(e -> e.getValue().avgDev))
                        .map(Map.Entry::getKey).orElse(null);
                if (winner != null) {
                    nisCount.put(winner, nisCount.getOrDefault(winner, 0) + 1);
                }
            });
            pw.printf("%-15s | %-6s | %-15s | %-12s%n", "Algorithm", "NIS", "Avg Dev", "RI_best (%)");
            pw.println("-".repeat(74));
            rankings.forEach(e -> {
                String algoName = e.getKey();
                double avgDev = e.getValue();
                double ri = avgDev > 0 ? ((avgDev - bestAvgDev) / avgDev) * 100.0 : 0.0;
                int nis = nisCount.getOrDefault(algoName, 0);
                pw.printf("%-15s | %-6d | %-14.2f%% | %-11.0f%n", algoName, nis, avgDev, ri);
            });
            pw.println("=".repeat(74));
            System.out.println("\nFinal unified report saved to: " + reportPath);

        } catch (IOException e) {
            System.err.println("Error saving final report: " + e.getMessage());
        }
    }
}
