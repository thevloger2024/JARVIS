# Power / Sleep Tree
Status: PLANNED; actual measurements not available. Power conservation is the top architecture priority.

~~~text
POWER GOVERNOR
├── Deep Sleep — default idle; no heavy model; minimum OS-permitted activity
├── Watch — bounded low-cost event triggers only, when justified and supported
├── Active — user interaction; load only required components
├── Task — time/resource-bounded work with checkpoint and cancellation
└── Recovery — bounded diagnostics and least-destructive repair
~~~

## Control surfaces
- Event-driven scheduling; no unnecessary polling.
- Lazy model load, reuse and safe unload; enforce RAM/storage budget.
- Audio/wake-word strategy selected only after low-power hardware study.
- Bounded CPU, network, audio sessions and wake locks.
- Batch non-urgent work and defer under Battery Saver/Doze.
- Observe OEM restrictions and provide honest degraded states.
- Measure screen-on/off idle drain, task energy, CPU, RAM, model load/unload time, wakelocks and wake events.
- Prevent retry/restart loops; apply backoff and circuit breakers.
- User can pause nonessential features and inspect per-feature power cost.

Always-on microphone is not assumed. A hardware-supported low-power wake path must be proven on the real device; otherwise use explicit listening or push-to-talk. Never claim zero-power continuous listening.
