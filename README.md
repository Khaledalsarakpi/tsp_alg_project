# TSP Metaheuristics Solver

This project implements a suite of metaheuristic algorithms to solve the Traveling Salesman Problem (TSP). It focuses on comparing single-strategy approaches (Genetic Algorithm, Simulated Annealing, Tabu Search, Ant Colony System) with hybrid architectures that combine global exploration and local refinement.

## Features

- **Standard Algorithms:**
  - **Genetic Algorithm (GA):** Population-based evolutionary search.
  - **Simulated Annealing (SA):** Probabilistic technique for approximating the global optimum.
  - **Tabu Search (TS):** Local search with memory structures to avoid cycles.
  - **Ant Colony System (ACS):** Swarm intelligence method based on ant pheromone trails.

- **Hybrid Architectures:**
  - **GA + (SA/TS):** Uses GA for global exploration (80% budget) followed by parallel local refinement using SA and TS (10% budget each).
  - **ACS + (SA/TS):** Uses ACS for high-quality initial construction followed by parallel refinement.

- **Performance Metrics:**
  - Tracks Best Cost, Gap to Optimal (%), Average Deviation, Standard Deviation, and Execution Time.
  - Automatically verifies results against known optimal values from TSPLIB.

- **Data Support:**
  - Fully compatible with TSPLIB format (.tsp files).
  - Includes a dataset of 30+ standard instances (e.g., a280, berlin52, gr137).

## Project Structure

```
src/
├── dataset/                # TSPLIB instance files
├── tsp_project/
│   ├── algorithms/         # Algorithm implementations (GA, SA, TS, ACS, Hybrids)
│   ├── config/             # Configuration parameters (TSPConfig.java)
│   ├── model/              # Data models (TSPInstance, TSPSolution)
│   ├── utils/              # Utilities (File I/O, Distance calc)
│   └── TSPSolver.java      # Main entry point
└── results/                # Output reports (Markdown, PDF, Text)
```

## Configuration

The solver is highly configurable via `src/tsp_project/config/TSPConfig.java`. Key parameters include:

- **Max Evaluations:** 500,000 (default)
- **Independent Runs:** 10
- **GA Parameters:** Population=100, Crossover=0.8, Mutation=0.2
- **SA Parameters:** Cooling Rate=0.95, Initial Temp Strategy
- **TS Parameters:** Tabu Tenure Factor=0.5
- **ACS Parameters:** Ants=25, Alpha=1.0, Beta=3.0, Rho=0.1

## Usage

### Prerequisites
- Java Development Kit (JDK) 8 or higher.

### Compilation
Navigate to the project root and compile the source code:

```bash
javac -d build/classes -sourcepath src src/tsp_project/TSPSolver.java
```

### Running the Solver
Run the main class with the classpath pointing to the build directory:

```bash
java -cp build/classes tsp_project.TSPSolver
```

The program will:
1. Load instances from `src/dataset`.
2. Execute all configured algorithms.
3. Display progress in the console.
4. Generate a detailed report in `results/final_report.md`.

## Results
The system generates a comprehensive Markdown report containing:
- Experimental configuration.
- Detailed tables for each instance with Best Cost, Gap%, and Timing.
- Summary of best-performing algorithms across all instances.

## Author
Khaled Al-Sarakpi
