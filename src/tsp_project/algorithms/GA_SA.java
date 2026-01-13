package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;

public class GA_SA implements Algorithm {
    @Override
    public String getName() {
        return "GA+SA";
    }

    @Override
    public String getParameters() {
        return "GA then SA Refinement";
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        GA geneticAlgorithm = new GA();
        int totalEvaluationBudget = TSPConfig.MAX_EVALUATIONS;
        int gaPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE1_FACTOR);
        int saPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE2_FACTOR);
        TSPSolution gaSolution = geneticAlgorithm.solveWithBudget(instance, gaPhaseBudget);

        SA simulatedAnnealing = new SA();
        
        TSPSolution finalSolution = simulatedAnnealing.refineWithBudget(gaSolution, instance, saPhaseBudget, 0.002);
        
        
        finalSolution.setExecutionTime(gaSolution.executionTime + finalSolution.executionTime);
        return finalSolution;
    }
}
