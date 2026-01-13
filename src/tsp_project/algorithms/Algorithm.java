package tsp_project.algorithms;

import tsp_project.model.TSPInstance;
import tsp_project.model.TSPSolution;
import java.util.HashMap;
import java.util.Map;

public interface Algorithm {
    String getName();
    String getParameters();
    TSPSolution solve(TSPInstance instance);

   
    default Map<String, TSPSolution> solveMulti(TSPInstance instance) {
        Map<String, TSPSolution> map = new HashMap<>();
        map.put(getName(), solve(instance));
        return map;
    }
}
