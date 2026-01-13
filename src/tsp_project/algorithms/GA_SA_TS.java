package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import java.util.HashMap;
import java.util.Map;

public class GA_SA_TS implements Algorithm {

    @Override
    public String getName() {
        return "GA+(SA/TS)";
    }

    @Override
    public String getParameters() {
        return "GA(" + (int) (TSPConfig.BASE_ALG_FACTOR * 100) + "%) -> " +
               "[SA(" + (int) (TSPConfig.SECOND_ALG_FACTOR * 100) + "%) & " +
               "TS(" + (int) (TSPConfig.SECOND_ALG_FACTOR * 100) + "%)]";
    }

    @Override
    public TSPSolution solve(TSPInstance instance) {
         
        Map<String, TSPSolution> results = solveMulti(instance);
        TSPSolution best = null;
        for (TSPSolution sol : results.values()) {
            if (best == null || sol.cost < best.cost) {
                best = sol;
            }
        }
        return best;
    }

    @Override
    public Map<String, TSPSolution> solveMulti(TSPInstance instance) {
        int totalBudget = TSPConfig.MAX_EVALUATIONS;
        int gaBudget = (int) (totalBudget * TSPConfig.BASE_ALG_FACTOR);
        int refinementBudget = (int) (totalBudget * TSPConfig.SECOND_ALG_FACTOR);

         
        long tStartGA = System.currentTimeMillis();
        GA ga = new GA();
        TSPSolution gaSolution = ga.solveWithBudget(instance, gaBudget, null);
        long tEndGA = System.currentTimeMillis();
        long gaTime = tEndGA - tStartGA;

        Map<String, TSPSolution> results = new HashMap<>();

        
        long tStartSA = System.currentTimeMillis();
        SA sa = new SA();
       
        TSPSolution saBranchSolution = sa.refineWithBudget(gaSolution, instance, refinementBudget, 0.002);
        long tEndSA = System.currentTimeMillis();
        saBranchSolution.setExecutionTime(gaTime + (tEndSA - tStartSA));
        results.put("GA+SA (Hybrid)", saBranchSolution);

        
        long tStartTS = System.currentTimeMillis();
        TS ts = new TS();
        TSPSolution tsBranchSolution = ts.refineWithBudget(gaSolution, instance, refinementBudget);
        long tEndTS = System.currentTimeMillis();
        tsBranchSolution.setExecutionTime(gaTime + (tEndTS - tStartTS));
        results.put("GA+TS (Hybrid)", tsBranchSolution);

        return results;
    }
}
