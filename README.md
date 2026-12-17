# EV Charge Manager

An Android Automotive app for managing the charging of an electric vehicle, built with Kotlin and
Jetpack Compose. It is designed for a head unit screen of **1408 x 792 dp**.

The app can read its data from three sources, which you choose in one place:

| Source | What it is |
|---|---|
| **Fake** | Fixed demo data, no car and no server needed. |
| **Car** | The real vehicle, through the Android Automotive Car API. |
| **KUKSA** | An Eclipse KUKSA databroker (0.7.1) that holds Vehicle Signal Specification (VSS) signals. |

> **Note:** the vehicle has no signals for everything the app reads and sets (for example the charge
> schedule, the session values and the calculated battery values). With the **Car** source, not
> everything works. The **KUKSA** source covers the complete set of signals the app uses, with the
> demo-only parts described below playing the vehicle's role.

## What the app does

- Shows the charging state, the battery percentage, the charging power, the time remaining until the
  charge limit, the estimated range, the time the battery can still be used, and the details of the
  current charging session.
- **Start / Stop charging** from the main screen (stopping asks for confirmation).
- **Charge limit** dialog: sets the maximum charge level (50 to 100 %).
- **Scheduled charging** dialog: turns a schedule on or off and sets the start time and the days.
- **Charging completed** and **Charging interrupted** dialogs open by themselves when charging ends.
  *Retry* in the interrupted dialog starts charging again.
- The title follows the state: *Charging*, *Ready to charge*, *Charging completed*,
  *Charging interrupted*. The car picture shows the cable only while charging.

All dialogs fit on the screen without scrolling.

## Architecture

The code is layered, and only the parts that fit the project are used:

```
app/      Application class and AppContainer (creates the objects, picks the data source)
ui/       Compose screens, dialogs, ViewModel, theme
domain/   Models (ChargingStatus, ChargeSchedule, ChargingState) and the VehicleEnergyRepository interface
data/     Repositories for each source, mappers, session trackers, schedule runner, demo simulation
car/      Car API access (connection, property flows, readings)
kuksa/    KUKSA access (gRPC client, connection, polling source, VSS paths, value types)
```

The UI talks only to `VehicleEnergyRepository`. Each source has its own implementation
(`FakeVehicleEnergyRepository`, `CarVehicleEnergyRepository`, `KuksaVehicleEnergyRepository`), so
switching the source changes nothing in the screens.

### Choosing the data source

`AppContainer` has `enum class DataSource { Fake, Car, Kuksa }`. Set its data source to
`DataSource.Fake`, `DataSource.Car` or `DataSource.Kuksa`, and the repository for that source is created.

## KUKSA source

### How it works

- The app talks to the databroker with **gRPC (KUKSA VAL v2)**, using classes generated from the
  `.proto` files in `app/src/main/proto/kuksa/val/v2/`.
- It **polls** the signals once per second (`GetValues`). It does not use `Subscribe`.
- Values are written with `PublishValue`. The `Actuate` call needs a provider, and there is none in
  this setup (it fails with `UNAVAILABLE: Provider ... does not exist`).
- The databroker keeps its values **in memory only**. After a restart, all values are empty again.
- The emulator reaches the databroker on your computer at `10.0.2.2:55555`.

### Start the databroker

The compose file and the VSS file are in the `databroker/` folder.

```yaml
services:
  databroker:
    image: ghcr.io/eclipse-kuksa/kuksa-databroker:0.7.1
    container_name: kuksa-demo-databroker
    command:
      - --address
      - 0.0.0.0
      - --port
      - "55555"
      - --insecure                 # local development only: no TLS, no authorization
      - --vss
      - /data/vss_ev_charge_manager.json
    volumes:
      - ./vss_ev_charge_manager.json:/data/vss_ev_charge_manager.json:ro
    ports:
      - "55555:55555"
    restart: unless-stopped

  cli:
    image: ghcr.io/eclipse-kuksa/kuksa-databroker-cli:0.7.1
    profiles: ["tools"]
    depends_on:
      - databroker
    command: ["--server", "http://databroker:55555"]
    stdin_open: true
    tty: true
```

```
cd databroker
docker compose up -d
docker logs kuksa-demo-databroker      # should end with: Listening on 0.0.0.0:55555
```

If the container restarts in a loop and the log says `Is a directory`, the JSON file is not where the
`volumes` line points. Docker then creates an empty folder in its place.

### The databroker CLI

```
docker compose --profile tools run --rm cli
```

Inside it:

```
get Vehicle.Powertrain.TractionBattery.NetCapacity
publish Vehicle.Powertrain.TractionBattery.NetCapacity 60
```

The commands are `get` and `publish`. Open a new CLI after you recreate the databroker with
`docker compose down` and `up`, because an old CLI container is attached to the old network.

### Values to set after each databroker start

The databroker starts without values, so set the battery before you try the app:

```
publish Vehicle.Powertrain.TractionBattery.CurrentPower 125000
publish Vehicle.Powertrain.TractionBattery.NetCapacity 60
publish Vehicle.Powertrain.TractionBattery.StateOfCharge.CurrentEnergy 40.5
publish Vehicle.ChargeManager.Battery.Consumption 14
publish Vehicle.Powertrain.TractionBattery.Charging.IsChargingCableConnected true
```

That is a 60 kWh battery at 67.5 %, a range of about 289 km, and a charging power of 125 kW. With the
default charge limit of 80 %, the limit is reached about 4 minutes after you press *Start Charging*.
To test again, publish a lower `CurrentEnergy`, for example 40.5.

### Signals

The VSS file is `databroker/vss_ev_charge_manager.json`. It holds the standard battery signals and
custom signals under `Vehicle.ChargeManager`.

| Signal | Type | Set by |
|---|---|---|
| `Vehicle.Powertrain.TractionBattery.StateOfCharge.CurrentEnergy` | sensor, float, kWh | you (CLI) and the battery simulator |
| `Vehicle.Powertrain.TractionBattery.NetCapacity` | sensor, uint16, kWh | you (CLI) |
| `Vehicle.Powertrain.TractionBattery.CurrentPower` | sensor, float, W | you (CLI) |
| `Vehicle.Powertrain.TractionBattery.Charging.IsChargingCableConnected` | sensor, boolean | you (CLI) |
| `Vehicle.Powertrain.TractionBattery.Charging.IsCharging` | sensor, boolean | the app (demo vehicle) |
| `Vehicle.Powertrain.TractionBattery.Charging.ChargeLimit` | actuator, uint8, % | the app (Save in the dialog) |
| `Vehicle.Powertrain.TractionBattery.Charging.StartStopCharging` | actuator, string | the app (Start / Stop) |
| `Vehicle.Powertrain.TractionBattery.StateOfCharge.Current` | sensor, float, % | the app (calculated) |
| `Vehicle.Powertrain.TractionBattery.Range` | sensor, uint32, m | the app (calculated) |
| `Vehicle.Powertrain.TractionBattery.Charging.TimeToComplete` | sensor, uint32, s | the app (calculated) |
| `Vehicle.ChargeManager.State` | sensor, string: IDLE, CHARGING, COMPLETED, INTERRUPTED | the app (demo vehicle) |
| `Vehicle.ChargeManager.Schedule.Enabled / StartTime / Days` | actuator | the app (schedule dialog) |
| `Vehicle.ChargeManager.Session.StartedAt / Duration / EnergyAdded / AveragePower` | sensor | the app (calculated) |
| `Vehicle.ChargeManager.Battery.Consumption` | sensor, float, kWh/100km | you (CLI) |

The paths are listed in one place, `VssPaths`, in the `kuksa/` package. When you add or remove a
signal, change `VssPaths` and the JSON file together. A path that is missing in the JSON makes the
whole `GetValues` call fail with `NOT_FOUND`.

### What the app calculates

The app works these out itself and publishes them back to the databroker:

- **Battery %** = current energy / net capacity.
- **Range** = current energy / consumption x 100.
- **Time remaining to charge** (upper left, while charging) = the time until the battery holds the
  *charge limit* (not 100 %) at the current power. It assumes a constant power and ignores the
  slowdown that real chargers have near full.
- **Battery usage time** (the "Time Remaining" cell next to the range) = how long the battery lasts
  before it is empty = range / an assumed average speed of 50 km/h. It is only shown on the screen
  and is not published to the databroker. The Car source leaves it empty ("—").
- **Session values** (start time, duration, energy added, average power) come from a tracker that
  starts a session when the state becomes *Charging*.

### Demo-only parts

There is no real vehicle behind the databroker, so the app plays the vehicle. These classes exist only
for the demo, and are meant to be deleted when a real provider takes over:

| Class | What it pretends to be |
|---|---|
| `simulateVehicle` in `KuksaVehicleEnergyRepository` | The vehicle reacting to Start and Stop: it sets `IsCharging` and `State`. |
| `ChargeScheduleRunner` | The vehicle starting a scheduled charge: it checks every 30 seconds, and starts when the schedule is enabled, today is a selected day, no more than 5 minutes have passed since the start time, the cable is connected and nothing is charging yet. It doesn't look at the battery level. A missed start is skipped. Each start (day and time) is handled once, so a manual stop is not undone, and a new start time on the same day counts as a new start. |
| `KuksaBatterySimulator` | The battery: while the state is `CHARGING`, it adds power x time to the stored energy. It sets `COMPLETED` at the charge limit, `INTERRUPTED` when the cable is removed, and continues charging when the cable is back. |

## Build and run

Requirements:

- Android Studio with an **Android Automotive** system image (emulator), at 1408 x 792 dp.
- Android Gradle Plugin 9 or newer. The protobuf Gradle plugin must be **0.10.0 or newer**. Version
  0.9.x fails with AGP 9 (the plugin casts to a type that the new DSL no longer provides).
- Docker Desktop, for the databroker.
- The `INTERNET` permission in the manifest, for the gRPC connection.

Steps:

1. Start the databroker (above) and set the battery values.
2. Open the project at its **root** folder (the one with `settings.gradle.kts`).
3. Set the data source in `AppContainer`, and run the app on the Automotive emulator.

Logcat tags that help: `KuksaEnergySource`, `KuksaBatterySimulator`, `ChargeScheduleRunner`.

### Android Studio notes

- The generated gRPC and protobuf classes are in `app/build/generated/`. If the editor shows
  `org.eclipse.kuksa...` imports in red while the build passes, mark the `grpc` and `java` folders
  under `generateDebugProto` as **Generated Sources Root**. First unmark `generateDebugProto` itself.
  A Gradle sync can undo this.
- Do not commit the `.idea/` folder. Add it to `.gitignore`.

## Known limitations

- Polling means a change in the databroker shows on the screen after up to about 2 seconds.
- The app connects at startup. If the databroker restarts while the app runs, restart the app if the
  values do not come back.
- The databroker and the app run without TLS and without authorization. This is for local
  development only.
- The charge schedule is held by the databroker only while it runs. After a restart of the databroker,
  the schedule is empty again.
- Time remaining to charge assumes a constant charging power.
- The battery usage time assumes a fixed average speed (50 km/h), because the app has no speed
  signal. It is an estimate, like the range.
