package tsp_project.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import tsp_project.utils.TSPUtils;

public class TSPInstance {
    public String name;
    public int size;
    public int[][] distance;
    public int bestKnown;
    public double avgDistance;

    public TSPInstance(String n, int s, int[][] d, int bk) {
        name = n;
        size = s;
        distance = d;
        bestKnown = bk;
        avgDistance = calculateAvgDistance();
    }

    private double calculateAvgDistance() {
        long total = 0;
        int count = 0;
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                total += distance[i][j];
                count++;
            }
        }
        return count > 0 ? (double) total / count : 1.0;
    }

    public static List<TSPInstance> loadFromDirectory(String directoryPath) {
        List<TSPInstance> instances = new ArrayList<>();
        File dir = new File(directoryPath);

        if (!dir.exists()) {
            System.err.println("Directory does not exist: " + directoryPath);
            return instances;
        }

        File[] files = dir.listFiles((d, name) -> name.endsWith(".tsp"));
        if (files == null) {
            return instances;
        }

        for (File file : files) {
            try {
                instances.add(loadFromFile(file));
            } catch (Exception e) {
                System.err.println("Error loading " + file.getName() + ": " + e.getMessage());
            }
        }

        return instances;
    }

    public static TSPInstance loadFromFile(File file) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(file));
        String name = file.getName().replace(".tsp", "");
        int size = 0;
        List<double[]> coords = new ArrayList<>();
        int[][] distance = null;
        String edgeWeightType = "";
        String edgeWeightFormat = "";
        String line;

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("DIMENSION")) {
                String[] parts = line.split(":");
                size = Integer.parseInt(parts[parts.length - 1].trim());
            } else if (line.startsWith("EDGE_WEIGHT_TYPE")) {
                String[] parts = line.split(":");
                edgeWeightType = parts[parts.length - 1].trim();
            } else if (line.startsWith("EDGE_WEIGHT_FORMAT")) {
                String[] parts = line.split(":");
                edgeWeightFormat = parts[parts.length - 1].trim();
            } else if (line.startsWith("NODE_COORD_SECTION")) {
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.equals("EOF") || line.equals("DISPLAY_DATA_SECTION")) break;
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 3) {
                        try {
                            coords.add(new double[]{
                                Double.parseDouble(parts[1]),
                                Double.parseDouble(parts[2])
                            });
                        } catch (NumberFormatException e) {
                            // Handle scientific notation or other formats if needed
                        }
                    }
                    if (coords.size() == size) break;
                }
            } else if (line.startsWith("EDGE_WEIGHT_SECTION")) {
                distance = new int[size][size];
                List<Integer> weights = new ArrayList<>();
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.equals("EOF") || line.equals("DISPLAY_DATA_SECTION")) break;
                    String[] parts = line.split("\\s+");
                    for (String p : parts) {
                        if (!p.isEmpty()) {
                            try {
                                weights.add((int) Math.round(Double.parseDouble(p)));
                            } catch (NumberFormatException e) {}
                        }
                    }
                    if (edgeWeightFormat.equals("UPPER_ROW") && weights.size() >= (size * (size - 1)) / 2) break;
                    if (edgeWeightFormat.equals("FULL_MATRIX") && weights.size() >= size * size) break;
                    if (edgeWeightFormat.equals("LOWER_ROW") && weights.size() >= (size * (size - 1)) / 2) break;
                    if (edgeWeightFormat.equals("LOWER_DIAG_ROW") && weights.size() >= (size * (size + 1)) / 2) break;
                }

                int k = 0;
                if (edgeWeightFormat.equals("UPPER_ROW")) {
                    for (int i = 0; i < size; i++) {
                        for (int j = i + 1; j < size; j++) {
                            if (k < weights.size()) {
                                int w = weights.get(k++);
                                distance[i][j] = w;
                                distance[j][i] = w;
                            }
                        }
                    }
                } else if (edgeWeightFormat.equals("FULL_MATRIX")) {
                    for (int i = 0; i < size; i++) {
                        for (int j = 0; j < size; j++) {
                            if (k < weights.size()) {
                                distance[i][j] = weights.get(k++);
                            }
                        }
                    }
                } else if (edgeWeightFormat.equals("LOWER_ROW")) {
                    for (int i = 0; i < size; i++) {
                        for (int j = 0; j < i; j++) {
                            if (k < weights.size()) {
                                int w = weights.get(k++);
                                distance[i][j] = w;
                                distance[j][i] = w;
                            }
                        }
                    }
                } else if (edgeWeightFormat.equals("LOWER_DIAG_ROW")) {
                    for (int i = 0; i < size; i++) {
                        for (int j = 0; j <= i; j++) {
                            if (k < weights.size()) {
                                int w = weights.get(k++);
                                distance[i][j] = w;
                                distance[j][i] = w;
                            }
                        }
                    }
                }
                // Add other formats as needed
            }
        }
        br.close();

        if (distance == null) {
            if (coords.size() != size) {
                throw new IOException("Dimension mismatch: expected " + size + " coordinates, found " + coords.size());
            }

            distance = new int[size][size];
            for (int i = 0; i < size; i++) {
                for (int j = i + 1; j < size; j++) {
                    double x1 = coords.get(i)[0];
                    double y1 = coords.get(i)[1];
                    double x2 = coords.get(j)[0];
                    double y2 = coords.get(j)[1];

                    int dist = 0;
                    if (edgeWeightType.equals("EUC_2D")) {
                        double dx = x1 - x2;
                        double dy = y1 - y2;
                        dist = (int) Math.round(Math.sqrt(dx * dx + dy * dy));
                    } else if (edgeWeightType.equals("ATT")) {
                        double dx = x1 - x2;
                        double dy = y1 - y2;
                        double rij = Math.sqrt((dx * dx + dy * dy) / 10.0);
                        int tij = (int) Math.round(rij);
                        dist = (tij < rij) ? tij + 1 : tij;
                    } else if (edgeWeightType.equals("GEO")) {
                        double lat1 = geoCoordToRadians(x1);
                        double lon1 = geoCoordToRadians(y1);
                        double lat2 = geoCoordToRadians(x2);
                        double lon2 = geoCoordToRadians(y2);
                        dist = geoDistance(lat1, lon1, lat2, lon2);
                    }

                    distance[i][j] = dist;
                    distance[j][i] = dist;
                }
            }
        }

        int bestKnown = TSPUtils.getBestKnown(name);

        return new TSPInstance(name, size, distance, bestKnown);
    }

    
    private static double geoCoordToRadians(double coord) {
        // TSPLIB GEO format conversion
        // Formula: PI * (deg + 5.0 * min / 3.0) / 180.0
        double PI = 3.141592;
        int deg = (int) coord;
        double min = coord - deg;
        double rad = PI * (deg + 5.0 * min / 3.0) / 180.0;
        return rad;
    }

    private static int geoDistance(double lat1, double lon1, double lat2, double lon2) {
        double RRR = 6378.388;
        double q1 = Math.cos(lon1 - lon2);
        double q2 = Math.cos(lat1 - lat2);
        double q3 = Math.cos(lat1 + lat2);
        double expr = 0.5 * ((1.0 + q1) * q2 - (1.0 - q1) * q3);
        
        // Clamp to [-1, 1] to avoid NaN
        if (expr > 1.0) expr = 1.0;
        if (expr < -1.0) expr = -1.0;
        
        double dist = RRR * Math.acos(expr);
        return (int) (dist + 1.0);
    }

    private static int loadOptimalCost(File optFile, int[][] distance) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(optFile));
        List<Integer> tour = new ArrayList<>();
        String line;

        while ((line = br.readLine()) != null) {
            if (line.startsWith("TOUR_SECTION")) {
                while ((line = br.readLine()) != null && !line.equals("-1") && !line.equals("EOF")) {
                    tour.add(Integer.parseInt(line.trim()) - 1);
                }
                break;
            }
        }
        br.close();

        if (tour.size() < 2) {
            return 0;
        }

        int cost = 0;
        for (int i = 0; i < tour.size() - 1; i++) {
            cost += distance[tour.get(i)][tour.get(i + 1)];
        }
        cost += distance[tour.get(tour.size() - 1)][tour.get(0)];
        return cost;
    }
}
