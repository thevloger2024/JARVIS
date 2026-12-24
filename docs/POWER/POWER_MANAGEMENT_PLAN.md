# Smart Power Management Plan

Power saving is a primary requirement.
- Modes: Deep Sleep, Watch, Active, Task, Recovery.
- Event-driven wake; no frequent polling.
- Load models only on demand; unload idle models.
- Bound CPU threads, RAM, wake locks, networking, microphone and audio sessions.
- Batch nonurgent tasks; pause safe work on low battery/thermal pressure.
- Honour Android Doze/App Standby and OEM restrictions.
- Measure idle/active battery drain on the target phone.
- Always-on wake word consumes power and requires hardware feasibility testing; no zero-power claim.

Record device/build/battery/screen/radio/test duration/app version and CPU/RAM.


## Android implementation gates
- P1 shell must not start background work, microphone capture, periodic polling or wake locks.
- During later phases, measure energy for idle, typed interaction, local inference, speech capture/playback, background task and recovery on the confirmed device.
- Include thermal state, screen/radio state, battery saver and OEM restrictions in every performance record.
- Lazy-load model/runtime components and unload when safe. Pause/checkpoint nonessential work under low battery, memory or thermal pressure.
- AI Studio emulator/build-preview results are not battery benchmarks. Do not claim zero-impact or all-day always-on behavior without measured evidence.
