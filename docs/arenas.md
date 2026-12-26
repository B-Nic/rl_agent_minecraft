## Training Arena Setup (`v0.1.0`)

To keep training fast, deterministic, and easy to debug, the `v0.1.0` environment runs inside a fixed, flat arena:

- **Dimensions:** `24×24` blocks (`x ∈ [-12, 12]`, `z ∈ [-12, 12]`, fixed `y`).
- **Max Diagonal Distance:** `~33.94` blocks (used to normalize `rel.distance` to `[0, 1]` in Python).
- **Terrain:** Completely flat floor with no obstacles, liquids, or elevation changes.
- **Boundaries:** Fixed invisible/physical perimeter at `±12` blocks. Stepping outside triggers `terminated: true` with `done_reason: "out_of_bounds"`.
- **Spawn & Target:**
  - Bot spawns at the center `(0, 0)` with a randomized initial `yaw` (or fixed `0.0°` during initial sanity checks).
  - Target spawns randomly inside the arena with a minimum safety margin of `2` blocks from the borders (`[-10, 10]`).
- **Goal Radius:** Reaching within a **3D Euclidean distance** of `1.0` block from the target (`sqrt(dx² + dy² + dz²)`), always measured from the **entity foot/origin position** (`getX(), getY(), getZ()`) on both bot and target (or top surface `y` for block targets). In the flat `v0.1.0` arena where `dy = 0`, this naturally reduces to horizontal `XZ` distance.- **Base Episode Timeout:** `MAX_TICKS = 300` (~15 seconds at 20 TPS). Reaching the limit triggers `truncated: true` with `done_reason: "timeout"`.
- **Environment Conditions:** Peaceful/no hostile mobs, fixed daytime, clear weather, no hunger drain.

## Success Criteria (`v0.1.0`)

To close `v0.1.0` and validate the Java ↔ Python RL pipeline, the trained agent must meet the following criteria during an **evaluation run** (deterministic policy, exploration disabled, unseen random target seeds):

- **Success Rate:** Reach the target (`done_reason: "goal_reached"`) in **> 90%** of `100` consecutive evaluation episodes.
- **No Unnecessary Timeouts:** `< 10%` of episodes ending in `out_of_bounds` or `timeout` (`tick >= 300`).
- **System Stability:** Complete the entire evaluation run with **zero** TCP disconnects, JSON parse errors, or tick desynchronizations between Java and Python.