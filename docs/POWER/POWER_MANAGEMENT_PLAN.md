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


## Local inference and voice resource management — PLANNED (2026-12-25)

- Model inference is demand-loaded. Do not keep the full LLM, ASR, TTS and speaker model resident simultaneously on a 4 GB device unless measurements prove the working set safe.
- CPU is the initial verified backend; GPU/NPU delegates are optional only after exact device/driver proof.
- Model loads and Python orchestration run off the UI thread with bounded queue, context/KV cache, timeouts and cancellation.
- Unload idle models and free owned buffers when safe; record cold load, warm first-token, decode rate, peak RAM, CPU use, thermal rise and battery impact.
- Low-memory or thermal-pressure state defers eligible tasks or shows a precise blocked state. It must not switch to hosted inference or silently drop product features.
- Push-to-talk is the initial speech mode. Always-on wake-word is not promised until low-power capability, Android lifecycle and battery testing prove it.
- SD-card storage increases persistent capacity only; it does not increase RAM. A runtime that requires private model staging must verify internal free space first.
