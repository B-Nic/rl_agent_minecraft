# Architecture & Communication Contract (`v0.1.0`)

## Transport Protocol
Communication between the Minecraft Fabric mod and the Python RL agent uses a synchronous **TCP Socket** over `localhost`.

- **Host:** `127.0.0.1`
- **Port:** `5000` (configurable)
- **Server:** Minecraft Fabric Mod (Java)
- **Client:** RL Agent (Python)
- **Message Framing:** Newline-Delimited JSON (`\n` terminates each message)


## Observation Schema (Java → Python)

The Fabric mod acts as a pure sensor and sends a **single unified `"obs"` payload** on every tick (including the initial observation after `reset`). All feature engineering (`sin`/`cos` encoding, scaling, clipping) and **reward calculation** are performed on the Python side so representations and reward weights can be iterated without recompiling or restarting the Java mod.

### Example Payload
```json
{
  "type": "obs",
  "tick": 120,
  "bot": {
    "x": 10.5,
    "z": -4.2,
    "vx": 0.12,
    "vz": -0.05,
    "yaw": 90.0
  },
  "target": {
    "x": 20.0,
    "z": 5.0
  },
  "rel": {
    "dx": 9.5,
    "dz": 9.2,
    "distance": 13.22,
    "angle_to_target": 44.08
  },
  "terminated": false,
  "truncated": false,
  "done_reason": null
}
```
*(After a `reset`, Java returns this same schema with `tick: 0`, `terminated: false`, `truncated: false`, and `done_reason: null`.)*

## Action Schema (Python → Java)

All outputs are continuous (`spaces.Box`) and applied **simultaneously** on every game tick.

- **Mutually exclusive actions** share a single axis (e.g., `forward` vs. `backward` on `[-1.0, 1.0]`), making conflicting movement commands mathematically impossible.
- **Game-rule conflicts** (such as requesting `sprint` while moving backward) are enforced natively by the Java side, mirroring vanilla Minecraft behavior.
- `delta_yaw` is applied smoothly to mimic mouse movement, while movement keys are thresholded in Java to preserve player-like binary inputs.

### Example Payload
```json
{
  "type": "action",
  "tick": 120,
  "forward": 1.0,
  "strafe": 0.0,
  "delta_yaw": -0.25,
  "sprint": 0.0
}
```

## Control Signals & Episode Lifecycle

Control messages manage connection startup, episode resets, termination conditions, and reward signals. Like observations and actions, all messages use single-line Newline-Delimited JSON (`\n`).

### 1. Handshake (Connection Initialization)
Sent once when the Python client connects to the Java TCP server to validate protocol compatibility before training starts.

**Python → Java (`handshake`):**
```json
{
  "type": "handshake",
  "protocol_version": "0.1.0",
  "client": "python-ppo"
}
```

**Java → Python (`handshake_ack`):**
```json
{
  "type": "handshake_ack",
  "protocol_version": "0.1.0",
  "status": "ok"
}
```

### 2. Episode Reset (`reset`)
Triggered by Python at the start of every episode (or after `done`). Java teleports the bot to the arena spawn, spawns/places a new target, zeroes velocities, resets `tick` to `0`, and replies with the initial `obs`.

**Python → Java (`reset`):**
```json
{
  "type": "reset",
  "seed": 42
}
```
*(Java responds with a standard `"type": "obs"` payload for `tick: 0`.)*

### 3. Step Outcome (`terminated`, `truncated`, `done_reason`) & Reward
Step status flags are included directly in the `"type": "obs"` payload above on every tick. The scalar **`reward`** is **computed strictly in Python** from the raw state (`distance`, `done_reason`, etc.) and is not transmitted over TCP.

### Field Reference

| Field | Source | Type | Description | Purpose in RL / Gymnasium |
| :--- | :--- | :--- | :--- | :--- |
| `reward` | **Python** | `float` | Scalar feedback for the last tick. | Computed in Python from raw state for fast tuning without recompiling Java. |
| `terminated` | Java | `bool` | Episode ended due to a **task condition** (e.g., reached target, fell out of arena, died). | Sets Gymnasium `terminated=True` (no value bootstrapping). |
| `truncated` | Java | `bool` | Episode ended due to a **time/limit condition** (e.g., `tick >= MAX_TICKS`). | Sets Gymnasium `truncated=True` (Gymnasium/PPO still bootstraps value). |
| `done_reason` | Java | `string \| null` | Optional label (`"goal_reached"`, `"out_of_bounds"`, `"timeout"`). | Used for logging, debugging, and terminal reward logic in Python. |
