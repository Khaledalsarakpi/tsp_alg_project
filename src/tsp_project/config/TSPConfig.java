package tsp_project.config;

public class TSPConfig {
    
    public static final int MAX_EVALUATIONS = 500000;
    public static final int INDEPENDENT_RUNS = 10;
    public static final String INSTANCE_DIR = "src/dataset/";
    public static final String RETEST_INSTANCE_DIR = "src/retest/";
    public static final String RESULTS_DIR = "results/";
    
    // ACS Parameters
    public static final int NUM_ANTS = 25;
    public static final double ALPHA = 1.0;
    public static final double BETA = 3.0;
    public static final double RHO = 0.1;
    public static final double Q0 = 0.7;
    public static final double PHEROMONE_INIT_FACTOR = 0.01;
    public static final int ACS_CANDIDATE_LIST_SIZE = 20;
    
    
    // SA Parameters
    public static final double SA_COOLING_RATE = 0.95;
    public static final int SA_MAX_ITERATIONS = 1000;
    public static final int LARGE_INSTANCE_THRESHOLD = 200; // For 3-opt
    
    // Hybrid Budget Factors
    public static final double HYBRID_PHASE1_FACTOR = 0.90;
    public static final double HYBRID_PHASE2_FACTOR = 0.10;

    // Multi-Stage Hybrid Factors (GA+SA+TS)
    public static final double BASE_ALG_FACTOR = 0.80;   // GA
    public static final double SECOND_ALG_FACTOR = 0.10; // SA & TS
    
    // TS Parameters - ADAPTIVE
    public static final double TS_TENURE_FACTOR = 0.5;
    public static final int TS_NEIGHBORS_SMALL = 30;  // For n <= 1000
    public static final int TS_NEIGHBORS_LARGE = 15;  // For n > 1000
    
    // GA Parameters
    public static final int POPULATION_SIZE = 100;
    public static final double CROSSOVER_PROB = 0.8;
    public static final double MUTATION_PROB = 0.2;
    public static final int TOURNAMENT_SIZE = 5;
}
