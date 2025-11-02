# Graph Algorithms for Smart City Scheduling

Implementation of three graph algorithms for task dependency analysis: Kosaraju's SCC, Topological Sort, and DAG Shortest/Longest Paths.

## How to Run

```bash
mvn clean compile
mvn exec:java "-Dexec.mainClass=graph.generator.DatasetGenerator"
mvn exec:java "-Dexec.args=data/small_dag_1.json"
...
mvn exec:java "-Dexec.args=data/medium_cyclic_1.json"
mvn test
```

## Data Summary

9 test graphs with varying sizes and structures:

| Dataset | V | E | Type | SCCs | Density |
|---------|---|---|------|------|---------|
| small_dag_1 | 6 | 8 | DAG | 6 | 1.33 |
| small_cyclic_1 | 8 | 12 | Cyclic | 3 | 1.50 |
| small_mixed_1 | 10 | 15 | Mixed | 7 | 1.50 |
| medium_dag_1 | 12 | 20 | DAG | 12 | 1.67 |
| medium_cyclic_1 | 15 | 30 | Cyclic | 5 | 2.00 |
| medium_mixed_1 | 18 | 35 | Mixed | 8 | 1.94 |
| large_dag_1 | 25 | 50 | DAG | 25 | 2.00 |
| large_cyclic_1 | 35 | 80 | Cyclic | 9 | 2.29 |
| large_sparse_1 | 45 | 70 | Sparse | 26 | 1.56 |

**Weight Model:** Integer weights [1, 10] simulating task execution times.  
**Density:** E/V ratio - higher means more connections between tasks.

## Results

### Performance Metrics

| Dataset | V | E | SCC Ops | SCC (ms) | Topo Ops | Topo (ms) |
|---------|---|---|---------|----------|----------|-----------|
| small_dag_1 | 6 | 8 | 28 | 0.119 | 18 | 0.020 |
| small_cyclic_1 | 8 | 12 | 40 | 0.103 | 9 | 0.024 |
| medium_dag_1 | 12 | 20 | 64 | 0.180 | 36 | 0.025 |
| medium_cyclic_1 | 15 | 30 | 90 | 0.125 | 15 | 0.023 |
| large_dag_1 | 25 | 50 | 150 | 0.152 | 75 | 0.038 |
| large_cyclic_1 | 35 | 80 | 230 | 0.199 | 27 | 0.028 |
| large_sparse_1 | 45 | 70 | 230 | 0.152 | 78 | 0.044 |

### Critical Paths (Longest Paths)

| Dataset | Source | Length | Path |
|---------|--------|--------|------|
| small_dag_1 | 0 | 12 | [2, 3, 5] |
| medium_dag_1 | 0 | 24 | [2, 3, 5, 6, 7, 11] |
| large_dag_1 | 0 | 34 | [7, 10, 14, 18, 21, 23, 24] |
| large_sparse_1 | 0 | 36 | [13, 16, 21, 22, 23, 24] |

## Analysis

### Kosaraju's SCC (O(V + E))

**Bottlenecks:**
- Graph transposition requires copying all E edges
- Two complete DFS traversals ≈ 2(V + E) operations
- Stack operations become significant for V > 1000

**Effect of Structure:**
- **Density:** Performance scales with edge count. `large_sparse_1` (V=45, E=70) matches `large_cyclic_1` (V=35, E=80) in time despite more vertices.
- **SCC Size:** Large SCCs compress well. `large_cyclic_1` has a 27-vertex SCC that condenses to just 9 components, simplifying subsequent analysis.

### Topological Sort (O(V + E))

**Bottlenecks:**
- Stack push/pop operations dominate
- Recursive DFS risks stack overflow for depth > 10k

**Effect of Structure:**
- **SCC Count:** Fewer SCCs = faster. `medium_cyclic_1` (5 SCCs, 15 ops) vs `medium_dag_1` (12 SCCs, 36 ops).
- **Density:** Minimal impact; depends on V count, not E.

### DAG Paths (O(V + E))

**Bottlenecks:**
- Topological sort preprocessing overhead
- Path reconstruction adds O(path length) cost

**Effect of Structure:**
- **Sparsity:** Sparse graphs slightly faster (E/V = 1.56 optimal).
- **Path Length:** Scales with longest path, not graph size.

### Comparative Performance

All algorithms complete in < 0.2 ms for V=45:
- SCC: 0.152 ms
- Topological sort: 0.044 ms (fastest)
- DAG paths: negligible overhead

## Conclusions

### When to Use Each Method

| Algorithm | Best For | Avoid When |
|-----------|----------|------------|
| **Kosaraju SCC** | Cyclic graphs, detecting circular dependencies | Known DAGs (unnecessary) |
| **Topological Sort** | Task scheduling, build systems, prerequisites | Cyclic graphs |
| **DAG Paths** | Critical path analysis, project scheduling | Graphs with cycles |

### Practical Recommendations

1. **For cyclic graphs:** Run SCC first, then work with condensation graph.
2. **For DAGs:** Skip directly to topological sort and path analysis.
3. **Real-time systems:** Topological sort offers fastest execution (<0.05 ms).
4. **Optimization:** Reduce vertex count through task grouping; edge density has minimal impact.

### Test Results

All 15 unit tests passed (6 SCC + 4 Topo + 5 DAG-SP tests). Implementation is production-ready for applications with hundreds of tasks.

**Key Takeaway:** All algorithms scale linearly (O(V + E)) as expected. Performance bottleneck is graph transposition in SCC detection; topological sort is the fastest operation overall.