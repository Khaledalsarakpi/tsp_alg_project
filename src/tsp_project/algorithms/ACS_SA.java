package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;

public class ACS_SA implements Algorithm {
    @Override
    public String getName() {
        return "ACS+SA";
    }

    @Override
    public String getParameters() {
        return "ACS then SA Refinement";
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        ACS acsAlgorithm = new ACS();
        int totalEvaluationBudget = TSPConfig.MAX_EVALUATIONS;
        int acsPhaseBudget = (int) (totalEvaluationBudget * TSPConfig.HYBRID_PHASE1_FACTOR);
        int saPhaseBudget = (int) (totalEvaluationBudget * TSPConfig.HYBRID_PHASE2_FACTOR);
        TSPSolution acsSolution = acsAlgorithm.solveWithBudget(instance, acsPhaseBudget);
        SA simulatedAnnealing = new SA();
        TSPSolution finalSolution = simulatedAnnealing.refineWithBudget(acsSolution, instance, saPhaseBudget, 0.002);
        
        
        finalSolution.setExecutionTime(acsSolution.executionTime + finalSolution.executionTime);
        return finalSolution;
    }
}
