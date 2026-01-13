package tsp_project.algorithms;

import tsp_project.config.TSPConfig;
import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import java.util.HashMap;
import java.util.Map;

public class ACS_SA_TS implements Algorithm {

    @Override
    public String getName() {
        return "ACS+(SA/TS)";
    }

    @Override
    public String getParameters() {
        return "ACS(" + (int) (TSPConfig.BASE_ALG_FACTOR * 100) + "%) -> " +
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
        int acsBudget = (int) (totalBudget * TSPConfig.BASE_ALG_FACTOR);
        int refinementBudget = (int) (totalBudget * TSPConfig.SECOND_ALG_FACTOR);

        
        long tStartACS = System.currentTimeMillis();
        ACS acs = new ACS();
        TSPSolution acsSolution = acs.solveWithBudget(instance, acsBudget);
        long tEndACS = System.currentTimeMillis();
        long acsTime = tEndACS - tStartACS;

        Map<String, TSPSolution> results = new HashMap<>();

         
        long tStartSA = System.currentTimeMillis();
        SA sa = new SA();
       
        TSPSolution saBranchSolution = sa.refineWithBudget(acsSolution, instance, refinementBudget, 0.002);
        long tEndSA = System.currentTimeMillis();
        saBranchSolution.setExecutionTime(acsTime + (tEndSA - tStartSA));
        results.put("ACS+SA (Hybrid)", saBranchSolution);

        
        long tStartTS = System.currentTimeMillis();
        TS ts = new TS();
        TSPSolution tsBranchSolution = ts.refineWithBudget(acsSolution, instance, refinementBudget);
        long tEndTS = System.currentTimeMillis();
        tsBranchSolution.setExecutionTime(acsTime + (tEndTS - tStartTS));
        results.put("ACS+TS (Hybrid)", tsBranchSolution);

        return results;
    }
}
