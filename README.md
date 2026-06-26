# Content-Aware Image Resizer (`content-aware-resizer`)

An elegant, high-performance computer vision implementation of the **Seam Carving (Image Retargeting)** optimization algorithm written in Java. 

Traditional image resizing crops important edges or uniformly scales and distorts primary subjects. This project applies **Dynamic Programming (DP)** to intelligently locate and extract paths of lowest spatial energy (such as background walls, skies, or empty roads), enabling horizontal image reduction while preserving structural features seamlessly.

---

## 🛠️ Key Architectural Features & Data Structures

* **Energy Mapping (Dual-Gradient):** Computes a pixel-by-pixel spatial energy map using horizontal and vertical partial derivatives. High-contrast object contours retain maximum energy, while flat, uniform backgrounds evaluate to zero-level thresholds.
* **Dynamic Programming (DP) State Space:** Constructs a cumulative minimum energy grid map. Rather than evaluating an exponential brute-force array traversal ($O(3^H)$), the DP state transitions resolve the global minimum vertical path in optimal linear time.
* **Backtracking Optimizer:** Traces back from the absolute minimum accumulation node on the bottom row to the top, isolating the target coordinates array.
* **In-Memory Optimization:** Coordinates manipulations are executed directly on a flat 2D matrix arrays layout via bit-shifting channel masks for high-speed color evaluation.

---

## 📊 Performance & Algorithmic Complexity

| Phase | Core Operation | Data Structure Used | Time Complexity | Space Complexity |
| :--- | :--- | :--- | :--- | :--- |
| **1. Gradient Map** | Spatial Derivative Analysis | 2D Primitive Matrix Array | $O(W \times H)$ | $O(W \times H)$ |
| **2. Path Selection** | Accumulative Minimization | Dynamic Programming Grid | $O(W \times H)$ | $O(W \times H)$ |
| **3. Backtracking** | Cost State Resolution | 1D Primitive Array Vector | $O(H)$ | $O(H)$ |
| **4. Seam Carving** | Coordinate Shifts (`System.arraycopy`) | 2D Linear Array Reduction | $O(W \times H)$ | $O(1)$ *In-place* |

---

## 🚀 How to Run Locally

This utility runs natively with zero external library configuration requirements.

### 1. Compilation
Compile the standalone source file inside your terminal terminal framework:
```bash
javac SeamCarver.java