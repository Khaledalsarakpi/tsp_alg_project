# Academic Report for TSP Metaheuristics

**Date:** Tue Jan 13 10:53:50 EET 2026

## 1. Experimental Configuration
This section details the global configuration and algorithm-specific parameters used in this study.

### 1.1 General Settings
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Max Evaluations** | 500000 | Maximum number of function evaluations per run |
| **Independent Runs** | 10 | Number of repetitions to ensure statistical validity |
| **Instances Loaded** | 30 | Number of TSPLIB instances tested |

### 1.2 Genetic Algorithm (GA) Parameters
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Population Size** | 100 | Number of individuals in the population |
| **Crossover Probability** | 0.8 | Probability of applying crossover operator |
| **Mutation Probability** | 0.2 | Probability of applying mutation operator |
| **Tournament Size** | 5 | Size of tournament for selection |

### 1.3 Simulated Annealing (SA) Parameters
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Cooling Rate** | 0.95 | Rate at which temperature decreases (geometric cooling) |
| **Max Iterations** | 1000 | Maximum iterations per temperature level |
| **Initial Temp Strategy** | 0.1 * Initial Cost | Adaptive initial temperature based on solution quality |

### 1.4 Tabu Search (TS) Parameters
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Tenure Factor** | 0.5 | Factor to determine tabu list size based on problem size |
| **Neighbors (Small)** | 30 | Neighborhood size for instances <= 1000 cities |
| **Neighbors (Large)** | 15 | Neighborhood size for instances > 1000 cities |

### 1.5 Ant Colony System (ACS) Parameters
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Number of Ants** | 25 | Number of ants constructing solutions per iteration |
| **Alpha** | 1.0 | Importance of pheromone trail |
| **Beta** | 3.0 | Importance of heuristic information (visibility) |
| **Rho** | 0.1 | Pheromone evaporation rate |
| **Q0** | 0.7 | Probability of selecting best move (exploitation vs exploration) |
| **Candidate List** | 20 | Size of candidate list for nearest neighbors |

### 1.6 Hybrid Strategy Architecture (GA/ACS -> SA/TS)
The hybrid strategy combines global exploration with parallel local refinement.

**Phase 1: Global Exploration (GA or ACS)**
- **Budget:** 80% of max evaluations.
- **Goal:** Rapidly converge to a promising basin of attraction.

**Phase 2: Local Refinement (Parallel Branches)**
- **Budget:** 10% of max evaluations per branch.

**Branch A: Simulated Annealing (Refinement Mode)**
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Initial Temp** | 0.002 * Cost | Low temperature for fine-tuning |
| **Cooling Rate** | 0.95 | Geometric cooling schedule |
| **Max Iterations** | 1000 | Iterations per temperature step |

**Branch B: Tabu Search (Refinement Mode)**
| Parameter | Value | Description |
| :--- | :--- | :--- |
| **Tabu Tenure** | 0.5 * N | Adaptive memory size |
| **Neighbors** | 30 / 15 | Sampled neighborhood size (Small/Large instances) |

## 2. Algorithm Descriptions
| Algorithm | Objective | Principle |
| :--- | :--- | :--- |
| **ACS** | Path construction via ant colony pheromone updates | Exploration/exploitation with q0; local/global pheromone updates |
| **ACS+(SA/TS)** | Multi-stage Hybrid: ACS for global search followed by parallel SA/TS refinement | Combines exploration of ACS with exploitation of SA and TS |
| **GA+(SA/TS)** | Multi-stage Hybrid: GA for global search followed by parallel SA/TS refinement | Combines exploration of GA with exploitation of SA and TS |
| **GA** | Population-based evolution of tours with crossover and mutation | Selection, crossover, mutation, and replacement based on fitness |
| **SA** | Trajectory improvement via temporary acceptance of worse moves | Gradual cooling schedule controlling acceptance |
| **TS** | Local search with memory to avoid cycles | Tabu list, best admissible move, aspiration mechanism |

## 3. Computational Results
### 3.1 Detailed Results per Instance
#### Instance: a280 (n=280)
- **Optimal/Best Known:** 2579

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 2606 | 1.05 | 2.82 | 0.86 | 89.64 |
| ACS+SA (Hybrid) | 2703 | 4.81 | 7.50 | 1.34 | 89.65 |
| ACS | 2758 | 6.94 | 9.63 | 1.08 | 106.04 |
| GA+TS (Hybrid) | 2777 | 7.68 | 11.01 | 1.93 | 5.62 |
| TS | 2730 | 5.85 | 11.24 | 2.08 | 0.06 |
| SA | 2888 | 11.98 | 15.60 | 1.96 | 0.12 |
| GA+SA (Hybrid) | 3738 | 44.94 | 49.69 | 3.44 | 5.61 |
| GA | 5944 | 130.48 | 149.82 | 9.56 | 7.13 |

#### Instance: berlin52 (n=52)
- **Optimal/Best Known:** 7542

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 7542 | 0.00 | 0.00 | 0.00 | 8.94 |
| ACS+TS (Hybrid) | 7542 | 0.00 | 0.00 | 0.00 | 8.94 |
| ACS | 7542 | 0.00 | 0.06 | 0.02 | 12.39 |
| SA | 7542 | 0.00 | 1.46 | 2.17 | 0.03 |
| GA+SA (Hybrid) | 7658 | 1.54 | 6.48 | 2.34 | 0.39 |
| TS | 7756 | 2.84 | 6.58 | 2.64 | 0.00 |
| GA+TS (Hybrid) | 7596 | 0.72 | 6.78 | 3.07 | 0.38 |
| GA | 9330 | 23.71 | 29.96 | 4.18 | 0.42 |

#### Instance: brazil58 (n=58)
- **Optimal/Best Known:** 25355

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| SA | 25395 | 0.16 | 0.61 | 0.66 | 0.03 |
| ACS+SA (Hybrid) | 25395 | 0.16 | 0.96 | 0.41 | 10.66 |
| ACS+TS (Hybrid) | 25395 | 0.16 | 1.07 | 0.32 | 10.65 |
| ACS | 25654 | 1.18 | 1.46 | 0.36 | 13.78 |
| GA+SA (Hybrid) | 25475 | 0.47 | 1.88 | 1.72 | 0.36 |
| GA+TS (Hybrid) | 25395 | 0.16 | 3.55 | 2.40 | 0.35 |
| TS | 25562 | 0.82 | 4.14 | 2.76 | 0.00 |
| GA | 30563 | 20.54 | 29.59 | 6.66 | 0.45 |

#### Instance: brg180 (n=180)
- **Optimal/Best Known:** 1950

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS | 1950 | 0.00 | 0.00 | 0.00 | 71.51 |
| ACS+SA (Hybrid) | 1950 | 0.00 | 0.00 | 0.00 | 54.17 |
| ACS+TS (Hybrid) | 1950 | 0.00 | 0.00 | 0.00 | 54.16 |
| SA | 2000 | 2.56 | 4.15 | 1.51 | 0.08 |
| GA+TS (Hybrid) | 2130 | 9.23 | 21.64 | 9.38 | 2.41 |
| TS | 2270 | 16.41 | 23.08 | 4.71 | 0.01 |
| GA+SA (Hybrid) | 2860 | 46.67 | 66.82 | 15.91 | 2.42 |
| GA | 4520 | 131.79 | 784.77 | 274.62 | 3.00 |

#### Instance: d198 (n=198)
- **Optimal/Best Known:** 15780

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 15956 | 1.12 | 1.81 | 0.33 | 58.80 |
| SA | 16228 | 2.84 | 4.27 | 0.68 | 0.08 |
| TS | 16149 | 2.34 | 4.46 | 1.43 | 0.02 |
| ACS+SA (Hybrid) | 16281 | 3.17 | 4.61 | 0.79 | 58.81 |
| GA+TS (Hybrid) | 16267 | 3.09 | 4.79 | 1.11 | 2.92 |
| ACS | 16385 | 3.83 | 5.10 | 0.62 | 76.97 |
| GA+SA (Hybrid) | 16890 | 7.03 | 11.61 | 5.01 | 2.93 |
| GA | 28432 | 80.18 | 103.68 | 16.18 | 3.64 |

#### Instance: eil101 (n=101)
- **Optimal/Best Known:** 629

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 629 | 0.00 | 2.43 | 1.52 | 17.77 |
| ACS+SA (Hybrid) | 631 | 0.32 | 2.64 | 1.12 | 17.78 |
| SA | 649 | 3.18 | 5.88 | 1.51 | 0.04 |
| ACS | 657 | 4.45 | 7.15 | 1.18 | 22.47 |
| GA+SA (Hybrid) | 648 | 3.02 | 7.25 | 2.28 | 0.80 |
| TS | 662 | 5.25 | 8.70 | 1.88 | 0.00 |
| GA+TS (Hybrid) | 663 | 5.41 | 9.21 | 1.68 | 0.79 |
| GA | 840 | 33.55 | 45.18 | 6.62 | 1.00 |

#### Instance: eil51 (n=51)
- **Optimal/Best Known:** 426

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 426 | 0.00 | 0.85 | 0.42 | 8.02 |
| ACS+TS (Hybrid) | 426 | 0.00 | 0.94 | 0.43 | 8.02 |
| ACS | 429 | 0.70 | 2.25 | 0.79 | 10.18 |
| SA | 430 | 0.94 | 2.82 | 0.83 | 0.02 |
| GA+SA (Hybrid) | 440 | 3.29 | 4.91 | 1.49 | 0.30 |
| TS | 431 | 1.17 | 5.19 | 2.79 | 0.00 |
| GA+TS (Hybrid) | 435 | 2.11 | 6.06 | 3.29 | 0.30 |
| GA | 502 | 17.84 | 29.39 | 8.22 | 0.37 |

#### Instance: eil76 (n=76)
- **Optimal/Best Known:** 538

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 545 | 1.30 | 2.14 | 0.42 | 12.99 |
| ACS+SA (Hybrid) | 545 | 1.30 | 2.16 | 0.40 | 12.99 |
| ACS | 550 | 2.23 | 2.70 | 0.43 | 16.59 |
| SA | 546 | 1.49 | 4.24 | 1.38 | 0.03 |
| GA+SA (Hybrid) | 559 | 3.90 | 6.49 | 1.48 | 0.53 |
| GA+TS (Hybrid) | 560 | 4.09 | 8.31 | 3.38 | 0.52 |
| TS | 566 | 5.20 | 8.36 | 1.98 | 0.00 |
| GA | 660 | 22.68 | 38.10 | 7.98 | 0.66 |

#### Instance: gil262 (n=262)
- **Optimal/Best Known:** 2378

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 2423 | 1.89 | 2.82 | 0.56 | 96.21 |
| ACS+SA (Hybrid) | 2496 | 4.96 | 7.47 | 1.20 | 96.22 |
| ACS | 2547 | 7.11 | 8.81 | 0.78 | 124.10 |
| TS | 2530 | 6.39 | 9.67 | 1.89 | 0.04 |
| GA+TS (Hybrid) | 2545 | 7.02 | 9.70 | 1.37 | 4.86 |
| SA | 2631 | 10.64 | 12.82 | 1.21 | 0.10 |
| GA+SA (Hybrid) | 3090 | 29.94 | 36.22 | 4.20 | 4.86 |
| GA | 4992 | 109.92 | 135.48 | 11.84 | 6.05 |

#### Instance: gr120 (n=120)
- **Optimal/Best Known:** 6942

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 7077 | 1.94 | 2.91 | 0.71 | 24.78 |
| ACS+SA (Hybrid) | 7075 | 1.92 | 3.45 | 1.08 | 24.79 |
| SA | 7171 | 3.30 | 5.18 | 1.16 | 0.05 |
| GA+SA (Hybrid) | 7222 | 4.03 | 7.33 | 1.52 | 1.12 |
| GA+TS (Hybrid) | 7277 | 4.83 | 8.56 | 1.71 | 1.11 |
| TS | 7361 | 6.04 | 8.70 | 2.34 | 0.00 |
| ACS | 7519 | 8.31 | 10.25 | 0.93 | 31.72 |
| GA | 9772 | 40.77 | 67.13 | 13.43 | 1.39 |

#### Instance: gr137 (n=137)
- **Optimal/Best Known:** 69853

| Algorithm             | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
|-----------------------|-----------|---------|-------------|---------|----------|
| ACS+TS (Hybrid)       | 70231     | 0.54    | 1.19        | 3.80    | 34.71    |
| ACS+SA (Hybrid)       | 70496     | 0.92    | 1.70        | 5.65    | 34.72    |
| ACS                   | 72584     | 3.91    | 4.90        | 7.12    | 45.83    |
| SA                    | 71520     | 2.39    | 5.06        | 15.13   | 0.06     |
| GA+SA (Hybrid)        | 72737     | 4.13    | 6.77        | 20.10   | 1.48     |
| TS                    | 72507     | 3.80    | 7.35        | 20.12   | 0.01     |
| GA+TS (Hybrid)        | 73357     | 5.02    | 8.03        | 24.01   | 1.48     |
| GA                    | 102671    | 47.00   | 73.52       | 131.41  | 1.84     |

#### Instance: gr202 (n=202)
- **Optimal/Best Known:** 40160

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 41565 | 3.50 | 4.35 | 0.47 | 54.13 |
| TS | 42067 | 4.75 | 7.37 | 1.37 | 0.02 |
| GA+TS (Hybrid) | 41672 | 3.76 | 7.75 | 1.70 | 2.92 |
| ACS+SA (Hybrid) | 42674 | 6.26 | 7.76 | 1.03 | 54.14 |
| SA | 42340 | 5.43 | 8.19 | 1.86 | 0.09 |
| ACS | 44614 | 11.09 | 11.49 | 0.37 | 70.77 |
| GA+SA (Hybrid) | 44378 | 10.50 | 16.06 | 2.39 | 2.93 |
| GA | 62356 | 55.27 | 62.34 | 5.56 | 3.64 |

#### Instance: gr229 (n=229)
- **Optimal/Best Known:** 134673

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 136565 | 1.40 | 2.59 | 0.79 | 69.99 |
| ACS+SA (Hybrid) | 139541 | 3.61 | 5.76 | 1.27 | 70.00 |
| GA+TS (Hybrid) | 141819 | 5.31 | 7.08 | 1.13 | 3.74 |
| TS | 140986 | 4.69 | 7.49 | 1.67 | 0.02 |
| SA | 142750 | 6.00 | 8.21 | 1.37 | 0.11 |
| ACS | 145045 | 7.70 | 8.70 | 0.70 | 91.49 |
| GA+SA (Hybrid) | 159810 | 18.67 | 24.44 | 5.42 | 3.74 |
| GA | 251863 | 87.02 | 100.95 | 10.27 | 4.65 |

#### Instance: gr96 (n=96)
- **Optimal/Best Known:** 55209

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 55536 | 0.59 | 0.93 | 0.40 | 24.44 |
| ACS+TS (Hybrid) | 55569 | 0.65 | 0.96 | 0.24 | 24.43 |
| ACS | 56242 | 1.87 | 3.32 | 0.76 | 32.21 |
| SA | 55816 | 1.10 | 4.77 | 2.11 | 0.05 |
| GA+SA (Hybrid) | 57154 | 3.52 | 5.53 | 1.80 | 0.78 |
| TS | 57142 | 3.50 | 6.30 | 1.80 | 0.00 |
| GA+TS (Hybrid) | 56782 | 2.85 | 6.31 | 1.88 | 0.77 |
| GA | 79290 | 43.62 | 58.65 | 11.38 | 0.97 |

#### Instance: kroA200 (n=200)
- **Optimal/Best Known:** 29368

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 29602 | 0.80 | 1.64 | 0.45 | 64.12 |
| ACS+SA (Hybrid) | 30148 | 2.66 | 3.83 | 0.79 | 64.13 |
| ACS | 31604 | 7.61 | 8.18 | 0.41 | 83.20 |
| SA | 30786 | 4.83 | 8.91 | 2.37 | 0.08 |
| TS | 31095 | 5.88 | 9.29 | 2.28 | 0.02 |
| GA+TS (Hybrid) | 31216 | 6.29 | 9.40 | 2.00 | 2.99 |
| GA+SA (Hybrid) | 32565 | 10.89 | 16.07 | 2.91 | 2.99 |
| GA | 56219 | 91.43 | 114.41 | 15.04 | 3.72 |

#### Instance: kroB150 (n=150)
- **Optimal/Best Known:** 26130

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 26435 | 1.17 | 2.32 | 0.58 | 41.03 |
| ACS+SA (Hybrid) | 26426 | 1.13 | 2.59 | 0.74 | 41.04 |
| ACS | 27608 | 5.66 | 7.02 | 0.70 | 53.53 |
| SA | 27285 | 4.42 | 7.38 | 2.24 | 0.07 |
| GA+TS (Hybrid) | 27463 | 5.10 | 8.10 | 1.80 | 1.69 |
| TS | 26764 | 2.43 | 8.17 | 2.75 | 0.01 |
| GA+SA (Hybrid) | 27473 | 5.14 | 8.67 | 2.22 | 1.69 |
| GA | 43771 | 67.51 | 85.05 | 12.46 | 2.10 |

#### Instance: kroB200 (n=200)
- **Optimal/Best Known:** 29437

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 29991 | 1.88 | 3.03 | 0.99 | 65.15 |
| ACS+SA (Hybrid) | 30210 | 2.63 | 4.25 | 1.30 | 65.16 |
| GA+TS (Hybrid) | 30862 | 4.84 | 8.89 | 3.00 | 2.99 |
| ACS | 31844 | 8.18 | 9.77 | 0.78 | 84.46 |
| TS | 31525 | 7.09 | 10.01 | 2.15 | 0.02 |
| SA | 31780 | 7.96 | 10.33 | 1.60 | 0.09 |
| GA+SA (Hybrid) | 33480 | 13.73 | 17.23 | 2.03 | 2.99 |
| GA | 54165 | 84.00 | 100.65 | 10.03 | 3.71 |

#### Instance: kroC100 (n=100)
- **Optimal/Best Known:** 20749

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 20802 | 0.26 | 1.07 | 0.66 | 24.65 |
| ACS+SA (Hybrid) | 20787 | 0.18 | 1.21 | 0.67 | 24.66 |
| ACS | 21279 | 2.55 | 3.25 | 0.40 | 32.47 |
| SA | 21169 | 2.02 | 5.42 | 2.40 | 0.05 |
| GA+SA (Hybrid) | 21322 | 2.76 | 6.46 | 1.74 | 0.82 |
| TS | 21526 | 3.74 | 7.53 | 3.94 | 0.00 |
| GA+TS (Hybrid) | 21785 | 4.99 | 9.12 | 2.90 | 0.81 |
| GA | 28550 | 37.60 | 65.15 | 12.15 | 1.01 |

#### Instance: kroD100 (n=100)
- **Optimal/Best Known:** 21294

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 21402 | 0.51 | 2.14 | 0.94 | 24.54 |
| ACS+SA (Hybrid) | 21600 | 1.44 | 2.49 | 0.63 | 24.55 |
| ACS | 22257 | 4.52 | 4.98 | 0.38 | 32.07 |
| SA | 21849 | 2.61 | 5.09 | 2.32 | 0.05 |
| TS | 21859 | 2.65 | 6.69 | 3.05 | 0.00 |
| GA+TS (Hybrid) | 22322 | 4.83 | 7.31 | 2.16 | 0.81 |
| GA+SA (Hybrid) | 22206 | 4.28 | 7.45 | 2.30 | 0.81 |
| GA | 31925 | 49.92 | 69.00 | 13.63 | 1.01 |

#### Instance: kroE100 (n=100)
- **Optimal/Best Known:** 22068

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 22178 | 0.50 | 1.07 | 0.36 | 23.93 |
| ACS+SA (Hybrid) | 22141 | 0.33 | 1.10 | 0.47 | 23.94 |
| SA | 22271 | 0.92 | 3.94 | 1.84 | 0.05 |
| ACS | 22634 | 2.56 | 4.03 | 0.76 | 31.49 |
| TS | 22694 | 2.84 | 6.28 | 2.20 | 0.00 |
| GA+SA (Hybrid) | 22583 | 2.33 | 6.39 | 2.52 | 0.81 |
| GA+TS (Hybrid) | 22868 | 3.63 | 7.03 | 2.29 | 0.81 |
| GA | 32170 | 45.78 | 64.14 | 11.00 | 1.01 |

#### Instance: lin105 (n=105)
- **Optimal/Best Known:** 14379

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 14379 | 0.00 | 0.67 | 0.37 | 29.87 |
| ACS+TS (Hybrid) | 14379 | 0.00 | 0.67 | 0.37 | 29.86 |
| ACS | 14506 | 0.88 | 2.03 | 0.54 | 39.26 |
| SA | 14656 | 1.93 | 5.01 | 2.35 | 0.05 |
| GA+TS (Hybrid) | 14539 | 1.11 | 6.11 | 3.17 | 0.83 |
| TS | 14768 | 2.71 | 6.83 | 1.97 | 0.00 |
| GA+SA (Hybrid) | 14578 | 1.38 | 7.00 | 2.98 | 0.84 |
| GA | 23030 | 60.16 | 70.69 | 9.23 | 1.03 |

#### Instance: pr107 (n=107)
- **Optimal/Best Known:** 44303

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 44303 | 0.00 | 0.47 | 0.32 | 797.52 |
| ACS+SA (Hybrid) | 44303 | 0.00 | 0.49 | 0.46 | 797.53 |
| ACS | 45109 | 1.82 | 2.39 | 0.29 | 32.15 |
| SA | 44573 | 0.61 | 4.61 | 1.80 | 0.05 |
| GA+SA (Hybrid) | 45161 | 1.94 | 4.95 | 3.26 | 0.88 |
| GA+TS (Hybrid) | 45512 | 2.73 | 5.64 | 2.45 | 0.87 |
| TS | 45159 | 1.93 | 5.77 | 2.54 | 0.00 |
| GA | 65102 | 46.95 | 107.29 | 36.87 | 1.08 |

#### Instance: pr124 (n=124)
- **Optimal/Best Known:** 59030

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 59608 | 0.98 | 0.98 | 0.00 | 39.86 |
| ACS+SA (Hybrid) | 59551 | 0.88 | 0.99 | 0.10 | 39.86 |
| ACS | 59844 | 1.38 | 1.49 | 0.14 | 53.55 |
| SA | 59458 | 0.73 | 3.70 | 1.49 | 0.06 |
| TS | 59735 | 1.19 | 3.95 | 1.92 | 0.01 |
| GA+SA (Hybrid) | 59925 | 1.52 | 4.25 | 1.96 | 1.17 |
| GA+TS (Hybrid) | 59433 | 0.68 | 4.57 | 2.22 | 1.16 |
| GA | 102119 | 73.00 | 117.12 | 24.04 | 1.46 |

#### Instance: pr136 (n=136)
- **Optimal/Best Known:** 96772

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 99413 | 2.73 | 4.35 | 1.46 | 29.84 |
| ACS+TS (Hybrid) | 99944 | 3.28 | 4.94 | 1.40 | 29.83 |
| SA | 100662 | 4.02 | 6.07 | 1.75 | 0.07 |
| TS | 101454 | 4.84 | 7.28 | 1.83 | 0.01 |
| GA+TS (Hybrid) | 101390 | 4.77 | 7.85 | 1.89 | 1.39 |
| GA+SA (Hybrid) | 103480 | 6.93 | 9.37 | 2.01 | 1.39 |
| ACS | 105613 | 9.14 | 10.56 | 0.53 | 38.16 |
| GA | 157385 | 62.63 | 81.61 | 11.91 | 1.73 |

#### Instance: pr144 (n=144)
- **Optimal/Best Known:** 58537

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 58571 | 0.06 | 0.39 | 0.17 | 55.91 |
| ACS+TS (Hybrid) | 58636 | 0.17 | 0.40 | 0.16 | 55.90 |
| ACS | 58999 | 0.79 | 0.93 | 0.06 | 75.07 |
| TS | 58796 | 0.44 | 3.68 | 3.51 | 0.01 |
| SA | 58882 | 0.59 | 4.69 | 2.34 | 0.07 |
| GA+TS (Hybrid) | 59414 | 1.50 | 5.51 | 3.00 | 1.59 |
| GA+SA (Hybrid) | 60155 | 2.76 | 8.71 | 3.85 | 1.59 |
| GA | 138143 | 135.99 | 176.75 | 30.30 | 1.98 |

#### Instance: pr152 (n=152)
- **Optimal/Best Known:** 73682

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 74114 | 0.59 | 1.07 | 0.33 | 63.60 |
| ACS+SA (Hybrid) | 74381 | 0.95 | 1.70 | 0.52 | 63.61 |
| ACS | 75364 | 2.28 | 2.80 | 0.55 | 70.68 |
| GA+TS (Hybrid) | 74714 | 1.40 | 3.92 | 1.67 | 1.80 |
| SA | 74835 | 1.56 | 4.39 | 1.20 | 0.07 |
| TS | 75026 | 1.82 | 5.12 | 2.82 | 0.01 |
| GA+SA (Hybrid) | 76561 | 3.91 | 8.48 | 2.35 | 1.81 |
| GA | 178122 | 141.74 | 164.73 | 17.68 | 2.26 |

#### Instance: rat195 (n=195)
- **Optimal/Best Known:** 2323

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 2343 | 0.86 | 1.69 | 0.47 | 59.44 |
| ACS+SA (Hybrid) | 2368 | 1.94 | 2.94 | 0.97 | 59.46 |
| ACS | 2427 | 4.48 | 5.24 | 0.47 | 73.74 |
| GA+TS (Hybrid) | 2541 | 9.38 | 11.36 | 1.18 | 43.31 |
| SA | 2523 | 8.61 | 11.39 | 1.73 | 0.09 |
| TS | 2532 | 9.00 | 11.44 | 1.84 | 0.02 |
| GA+SA (Hybrid) | 2659 | 14.46 | 17.83 | 2.70 | 43.32 |
| GA | 3857 | 66.04 | 85.51 | 10.70 | 3.54 |

#### Instance: rat99 (n=99)
- **Optimal/Best Known:** 1211

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 1213 | 0.17 | 2.12 | 1.02 | 24.60 |
| ACS+TS (Hybrid) | 1214 | 0.25 | 2.23 | 0.92 | 24.59 |
| ACS | 1231 | 1.65 | 4.48 | 1.13 | 33.95 |
| SA | 1275 | 5.28 | 7.43 | 1.27 | 0.05 |
| GA+SA (Hybrid) | 1267 | 4.62 | 8.89 | 2.08 | 0.99 |
| TS | 1277 | 5.45 | 9.63 | 2.77 | 0.01 |
| GA+TS (Hybrid) | 1288 | 6.36 | 9.86 | 2.22 | 0.98 |
| GA | 1655 | 36.66 | 52.45 | 10.99 | 1.36 |

#### Instance: ts225 (n=225)
- **Optimal/Best Known:** 126643

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 127863 | 0.96 | 1.43 | 0.32 | 86.20 |
| ACS+SA (Hybrid) | 128351 | 1.35 | 2.25 | 0.60 | 86.22 |
| ACS | 130085 | 2.72 | 3.38 | 0.38 | 120.20 |
| SA | 129436 | 2.21 | 7.12 | 2.85 | 0.13 |
| GA+TS (Hybrid) | 127838 | 0.94 | 7.42 | 3.28 | 4.74 |
| TS | 132053 | 4.27 | 8.43 | 2.27 | 0.03 |
| GA+SA (Hybrid) | 154765 | 22.21 | 30.05 | 4.82 | 4.74 |
| GA | 288450 | 127.77 | 146.71 | 15.42 | 5.60 |

#### Instance: u159 (n=159)
- **Optimal/Best Known:** 42080

| Algorithm | Best Cost | Gap (%) | Avg Dev (%) | Std Dev | Time (s) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACS+TS (Hybrid) | 42080 | 0.00 | 1.26 | 1.19 | 68.47 |
| ACS+SA (Hybrid) | 42293 | 0.51 | 2.07 | 1.24 | 68.49 |
| ACS | 43463 | 3.29 | 4.67 | 0.96 | 72.06 |
| SA | 44287 | 5.24 | 9.75 | 3.04 | 0.09 |
| TS | 43605 | 3.62 | 10.00 | 3.44 | 0.01 |
| GA+TS (Hybrid) | 44041 | 4.66 | 11.34 | 3.55 | 2.54 |
| GA+SA (Hybrid) | 45361 | 7.80 | 14.09 | 4.55 | 2.55 |
| GA | 75518 | 79.46 | 95.42 | 12.42 | 3.02 |

### 3.2 Global Performance Summary (✅ Corrected)
| Rank | Algorithm | Avg Deviation (%) | Avg Time (s) |
| :--- | :--- | :--- | :--- |
| **1** | ACS+TS (Hybrid) | 1.75 | 68.80 |
| **2** | ACS+SA (Hybrid) | 2.64 | 68.81 |
| **3** | ACS | 5.03 | 55.07 |
| **4** | SA | 6.28 | 0.07 |
| **5** | TS | 7.96 | 0.01 |
| **6** | GA+TS (Hybrid) | 8.07 | 3.25 |
| **7** | GA+SA (Hybrid) | 14.25 | 3.25 |
| **8** | GA | 110.17 | 2.36 |


### 3.3 Unified Comparison Table
| Instance | Optimal | ACS (Best) | ACS (Gap%) | ACS+SA (Hybrid) (Best) | ACS+SA (Hybrid) (Gap%) | ACS+TS (Hybrid) (Best) | ACS+TS (Hybrid) (Gap%) | GA (Best) | GA (Gap%) | GA+SA (Hybrid) (Best) | GA+SA (Hybrid) (Gap%) | GA+TS (Hybrid) (Best) | GA+TS (Hybrid) (Gap%) | SA (Best) | SA (Gap%) | TS (Best) | TS (Gap%) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **a280** | 2579 | 2758 | 6.94 | 2703 | 4.81 | 2606 | 1.05 | 5944 | 130.48 | 3738 | 44.94 | 2777 | 7.68 | 2888 | 11.98 | 2730 | 5.85 |
| **berlin52** | 7542 | 7542 | 0.00 | 7542 | 0.00 | 7542 | 0.00 | 9330 | 23.71 | 7658 | 1.54 | 7596 | 0.72 | 7542 | 0.00 | 7756 | 2.84 |
| **brazil58** | 25355 | 25654 | 1.18 | 25395 | 0.16 | 25395 | 0.16 | 30563 | 20.54 | 25475 | 0.47 | 25395 | 0.16 | 25395 | 0.16 | 25562 | 0.82 |
| **brg180** | 1950 | 1950 | 0.00 | 1950 | 0.00 | 1950 | 0.00 | 4520 | 131.79 | 2860 | 46.67 | 2130 | 9.23 | 2000 | 2.56 | 2270 | 16.41 |
| **d198** | 15780 | 16385 | 3.83 | 16281 | 3.17 | 15956 | 1.12 | 28432 | 80.18 | 16890 | 7.03 | 16267 | 3.09 | 16228 | 2.84 | 16149 | 2.34 |
| **eil101** | 629 | 657 | 4.45 | 631 | 0.32 | 629 | 0.00 | 840 | 33.55 | 648 | 3.02 | 663 | 5.41 | 649 | 3.18 | 662 | 5.25 |
| **eil51** | 426 | 429 | 0.70 | 426 | 0.00 | 426 | 0.00 | 502 | 17.84 | 440 | 3.29 | 435 | 2.11 | 430 | 0.94 | 431 | 1.17 |
| **eil76** | 538 | 550 | 2.23 | 545 | 1.30 | 545 | 1.30 | 660 | 22.68 | 559 | 3.90 | 560 | 4.09 | 546 | 1.49 | 566 | 5.20 |
| **gil262** | 2378 | 2547 | 7.11 | 2496 | 4.96 | 2423 | 1.89 | 4992 | 109.92 | 3090 | 29.94 | 2545 | 7.02 | 2631 | 10.64 | 2530 | 6.39 |
| **gr120** | 6942 | 7519 | 8.31 | 7075 | 1.92 | 7077 | 1.94 | 9772 | 40.77 | 7222 | 4.03 | 7277 | 4.83 | 7171 | 3.30 | 7361 | 6.04 |
| **gr137** | 69853 | 72584 | 3.91 | 70496 | 0.92 | 70231 | 0.54 | 102671 | 47.00 | 72737 | 4.13 | 73357 | 5.02 | 71520 | 2.39 | 72507 | 3.80 |
| **gr202** | 40160 | 44614 | 11.09 | 42674 | 6.26 | 41565 | 3.50 | 62356 | 55.27 | 44378 | 10.50 | 41672 | 3.76 | 42340 | 5.43 | 42067 | 4.75 |
| **gr229** | 134673 | 145045 | 7.70 | 139541 | 3.61 | 136565 | 1.40 | 251863 | 87.02 | 159810 | 18.67 | 141819 | 5.31 | 142750 | 6.00 | 140986 | 4.69 |
| **gr96** | 55209 | 56242 | 1.87 | 55536 | 0.59 | 55569 | 0.65 | 79290 | 43.62 | 57154 | 3.52 | 56782 | 2.85 | 55816 | 1.10 | 57142 | 3.50 |
| **kroA200** | 29368 | 31604 | 7.61 | 30148 | 2.66 | 29602 | 0.80 | 56219 | 91.43 | 32565 | 10.89 | 31216 | 6.29 | 30786 | 4.83 | 31095 | 5.88 |
| **kroB150** | 26130 | 27608 | 5.66 | 26426 | 1.13 | 26435 | 1.17 | 43771 | 67.51 | 27473 | 5.14 | 27463 | 5.10 | 27285 | 4.42 | 26764 | 2.43 |
| **kroB200** | 29437 | 31844 | 8.18 | 30210 | 2.63 | 29991 | 1.88 | 54165 | 84.00 | 33480 | 13.73 | 30862 | 4.84 | 31780 | 7.96 | 31525 | 7.09 |
| **kroC100** | 20749 | 21279 | 2.55 | 20787 | 0.18 | 20802 | 0.26 | 28550 | 37.60 | 21322 | 2.76 | 21785 | 4.99 | 21169 | 2.02 | 21526 | 3.74 |
| **kroD100** | 21294 | 22257 | 4.52 | 21600 | 1.44 | 21402 | 0.51 | 31925 | 49.92 | 22206 | 4.28 | 22322 | 4.83 | 21849 | 2.61 | 21859 | 2.65 |
| **kroE100** | 22068 | 22634 | 2.56 | 22141 | 0.33 | 22178 | 0.50 | 32170 | 45.78 | 22583 | 2.33 | 22868 | 3.63 | 22271 | 0.92 | 22694 | 2.84 |
| **lin105** | 14379 | 14506 | 0.88 | 14379 | 0.00 | 14379 | 0.00 | 23030 | 60.16 | 14578 | 1.38 | 14539 | 1.11 | 14656 | 1.93 | 14768 | 2.71 |
| **pr107** | 44303 | 45109 | 1.82 | 44303 | 0.00 | 44303 | 0.00 | 65102 | 46.95 | 45161 | 1.94 | 45512 | 2.73 | 44573 | 0.61 | 45159 | 1.93 |
| **pr124** | 59030 | 59844 | 1.38 | 59551 | 0.88 | 59608 | 0.98 | 102119 | 73.00 | 59925 | 1.52 | 59433 | 0.68 | 59458 | 0.73 | 59735 | 1.19 |
| **pr136** | 96772 | 105613 | 9.14 | 99413 | 2.73 | 99944 | 3.28 | 157385 | 62.63 | 103480 | 6.93 | 101390 | 4.77 | 100662 | 4.02 | 101454 | 4.84 |
| **pr144** | 58537 | 58999 | 0.79 | 58571 | 0.06 | 58636 | 0.17 | 138143 | 135.99 | 60155 | 2.76 | 59414 | 1.50 | 58882 | 0.59 | 58796 | 0.44 |
| **pr152** | 73682 | 75364 | 2.28 | 74381 | 0.95 | 74114 | 0.59 | 178122 | 141.74 | 76561 | 3.91 | 74714 | 1.40 | 74835 | 1.56 | 75026 | 1.82 |
| **rat195** | 2323 | 2427 | 4.48 | 2368 | 1.94 | 2343 | 0.86 | 3857 | 66.04 | 2659 | 14.46 | 2541 | 9.38 | 2523 | 8.61 | 2532 | 9.00 |
| **rat99** | 1211 | 1231 | 1.65 | 1213 | 0.17 | 1214 | 0.25 | 1655 | 36.66 | 1267 | 4.62 | 1288 | 6.36 | 1275 | 5.28 | 1277 | 5.45 |
| **ts225** | 126643 | 130085 | 2.72 | 128351 | 1.35 | 127863 | 0.96 | 288450 | 127.77 | 154765 | 22.21 | 127838 | 0.94 | 129436 | 2.21 | 132053 | 4.27 |
| **u159** | 42080 | 43463 | 3.29 | 42293 | 0.51 | 42080 | 0.00 | 75518 | 79.46 | 45361 | 7.80 | 44041 | 4.66 | 44287 | 5.24 | 43605 | 3.62 |

### 3.4 Relative Improvement Analysis
Comparing the Best Algorithm (**ACS+TS (Hybrid)**) against other approaches.  
The **Relative Improvement (RI)** is calculated as:  
`(AvgDev_Other - AvgDev_Best) / AvgDev_Other * 100`.

| Compared Algorithm | Avg Dev (%) | **ACS+TS (Hybrid)** Dev (%) | Improvement (RI) |
| :--- | :--- | :--- | :--- |
| ACS+SA (Hybrid) | 2.64 | 1.75 | **33.81%** |
| ACS | 5.03 | 1.75 | **65.28%** |
| SA | 6.28 | 1.75 | **72.18%** |
| TS | 7.96 | 1.75 | **78.03%** |
| GA+TS (Hybrid) | 8.07 | 1.75 | **78.35%** |
| GA+SA (Hybrid) | 14.25 | 1.75 | **87.73%** |
| GA | 110.17 | 1.75 | **98.41%** |

## 4. Conclusion
This report presents a detailed performance analysis of the implemented metaheuristic algorithms. The Hybrid approaches demonstrate the effectiveness of combining global search (GA/ACS) with local refinement (SA/TS).

## 5. Metric Definitions
| Metric | Definition |
| :--- | :--- |
| **Gap (%)** | Percentage deviation from the Best Known Solution (BKS). Calculated as `((BestCost - BKS) / BKS) * 100`. 0% indicates an optimal solution. |
| **Avg Dev (%)** | Average deviation of all independent runs from the BKS. Indicates the stability of the algorithm. |
| **Std Dev** | Standard deviation of the deviation values. Lower values indicate more consistent performance. |
| **Time (s)** | Average execution time in seconds for a complete run (including all phases for hybrids). |
