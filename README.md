# Skoda Kushaq Connect

<p align="center">
  <img src="screenshots/1-home.jpg" width="19%" alt="Home: live gauges, fuel and odometer">
  <img src="screenshots/2-trips.jpg" width="19%" alt="Past trips with mileage and cost">
  <img src="screenshots/3-trip-details.jpg" width="19%" alt="Trip details">
  <img src="screenshots/4-colours.jpg" width="19%" alt="Pick your Kushaq's colour">
  <img src="screenshots/5-health.jpg" width="19%" alt="Health check and fault codes">
</p>
<p align="center">
  <img src="screenshots/6-laptop.jpg" width="80%" alt="The same dashboard on a laptop">
</p>

**Kushaq OBD** is an Android app that reads live data from a Skoda Kushaq (1.0 / 1.5 TSI) through a cheap ELM327
Bluetooth OBD adapter: live gauges, health check, mileage and trip cost, past trips, data export,
home-screen widgets and a compact screen for Android Auto. It also runs on a laptop.

**Android 8+ (arm64)** · **any ELM327 Bluetooth Classic adapter** · **read-only: never writes to the car**

## Try it

- **Live app:** https://skoda-kushaq-connect-site.vercel.app/
- **Repository:** https://github.com/Deep0902/Skoda-Kushaq-Connect
- **Case study:** https://deeprakesh.vercel.app/portfolio/skoda-kushaq-connect

## Get started

### On your phone (recommended)

1. **Download** the latest `KushaqOBD-vX.Y.apk` from **[Releases](https://github.com/Deep0902/Skoda-Kushaq-Connect/releases/latest)**.
2. **Install** it. Android will ask you to allow installs from your browser or file manager the first time.
3. **Plug** the ELM327 adapter into the OBD port under the steering wheel and switch the ignition on.
4. **Pair** the adapter in Android's Bluetooth settings (the PIN is usually `1234` or `0000`).
5. **Open** Kushaq OBD, allow Bluetooth and notifications, and the readings start within a few seconds.

Fuel level and odometer fill in by themselves when the car reports them. If yours doesn't, enter them once
in **My Car** and the app keeps them up to date from your trips.

### On a laptop

1. Pair the ELM327 adapter with the laptop over Bluetooth and note its serial port
   (Windows: Device Manager → Ports, e.g. `COM5`; Mac: `/dev/cu.OBDII`).
2. Install Python 3.12, then in this folder run:
   ```
   python -m venv .venv
   .venv\Scripts\pip install obd==0.7.3 pyserial==3.5 numpy     # Mac/Linux: .venv/bin/pip ...
   .venv\Scripts\python obd_dashboard.py --port COM5
   ```
3. Open **http://127.0.0.1:8327** in your browser.

No car nearby? Add `--demo` instead of `--port` to try the dashboard with made-up readings.

## How it works

| Part | Where | Does |
|---|---|---|
| Bluetooth link | `android/app/src/main/java/com/carobd/kushaq/BluetoothBridge.java` | Connects to the paired OBD adapter, keeps the link alive, reconnects, serves it on `127.0.0.1:35000` |
| Background service | `ObdService.java` | Keeps the link and the engine running with the screen off; notification with **Stop** |
| Phone screen | `MainActivity.java` | Full-screen dashboard, permissions, "Save as" for exports, Refresh hook |
| Android Auto screen | `CarDashService.java`, `CarDashScreen.java` | Live readings on the car display (Google's car templates) |
| OBD engine | `obd_dashboard.py`, `cars.py`, `trips.py`, `re_learn.py`, `module_scan.py` (repo root) | Talks ELM327, decodes readings, trips, fuel estimate, local web API on `127.0.0.1:8327`; runs inside the app via [Chaquopy](https://chaquo.com/chaquopy/) |
| Dashboard screen | `dashboard.html` (repo root) | The whole UI (no build step) |
| Car profile | `cars/kushaq.json` | Engine size, fuel price, variants, adapter tuning |

The root files are copied into the app on every build (`copyDashboard` in `android/app/build.gradle.kts`).

## Build

See **[myreadme.md](myreadme.md)** for the full developer guide (tools, build, install, testing the
UI on a laptop, Android Auto, troubleshooting).

## Credits

Based on [CAR OBD Dashboard AI](https://github.com/navyansh1/CAR-OBD-Dashboard-AI) by **Navyansh Kothari**
([navygeeks.in](https://www.navygeeks.in)), which reads cars from a Mac. This branch turns it into an
Android app for the Skoda Kushaq.

- [python-OBD](https://github.com/brendan-w/python-OBD) for the OBD-II command set.

## License

[MIT](LICENSE).

<sub>Use at your own risk. Don't look at the phone while driving.</sub>

## Inspiration

This project was inspired by [CAR-OBD-Dashboard-AI](https://github.com/navyansh1/CAR-OBD-Dashboard-AI).
