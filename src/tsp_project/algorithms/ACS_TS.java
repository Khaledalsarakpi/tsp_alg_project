package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;

public class ACS_TS implements Algorithm {
    @Override
    public String getName() {
        return "ACS+TS";
    }

    @Override
    public String getParameters() {
        return "ACS then TS Refinement";
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        ACS acsAlgorithm = new ACS();
        int totalEvaluationBudget = TSPConfig.MAX_EVALUATIONS;
        int acsPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE1_FACTOR);
        int tsPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE2_FACTOR);
        TSPSolution acsSolution = acsAlgorithm.solveWithBudget(instance, acsPhaseBudget);

        TS tabuSearch = new TS();
        TSPSolution finalSolution = tabuSearch.refineWithBudget(acsSolution, instance, tsPhaseBudget);
        
        
        finalSolution.setExecutionTime(acsSolution.executionTime + finalSolution.executionTime);
        return finalSolution;
    }
}
