package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;

public class GA_TS implements Algorithm {
    @Override
    public String getName() {
        return "GA+TS";
    }

    @Override
    public String getParameters() {
        return "GA then TS Refinement";
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
        GA geneticAlgorithm = new GA();
        int totalEvaluationBudget = TSPConfig.MAX_EVALUATIONS;
        int gaPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE1_FACTOR);
        int tsPhaseBudget = (int)(totalEvaluationBudget * TSPConfig.HYBRID_PHASE2_FACTOR);
        TSPSolution gaSolution = geneticAlgorithm.solveWithBudget(instance, gaPhaseBudget);

        TS tabuSearch = new TS();
        TSPSolution finalSolution = tabuSearch.refineWithBudget(gaSolution, instance, tsPhaseBudget);
        
         
        finalSolution.setExecutionTime(gaSolution.executionTime + finalSolution.executionTime);
        return finalSolution;
    }
}
