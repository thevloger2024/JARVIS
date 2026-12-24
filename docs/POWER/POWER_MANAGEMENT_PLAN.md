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
