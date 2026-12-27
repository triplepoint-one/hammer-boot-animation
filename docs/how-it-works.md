# How Boot Animation works

Android plays a zip full of pictures while it starts. TrimUI's firmware asks a system setting which zip that should be, and plays its waves if the setting is empty. The app fills in the setting, and everything else is about giving it a nice list.

```mermaid
flowchart LR
  you["You"] --> app["Boot Animation"]
  file["Your picture or GIF"] --> app
  app -->|"makes it fit"| folder["/data/local/tmp/nx-boot"]
  app -->|"setprop"| setting["persist.sys.customanim.boot"]
  setting --> player["TrimUI's boot animation player"]
  folder --> player
```

| Part | Where | What it does |
|---|---|---|
| The setting and the folder | `src/com/nxextras/bootanim/BootAnim.java` | Reads and writes the setting, and checks that it took |
| The list | `PickerView.java`, `MainActivity.java` | Draws everything, and turns buttons and touches into moves |
| The preview | `Player.java` | Plays a zip the way Android does, into three pictures that it uses over and over |
| Add your own | `Adder.java` | Turns a picture, a GIF or a foreign zip into one that fits |
| Random | `BootReceiver.java` | Picks the next one after a start |
| The animations | `tools/make_animations.py` | Draws all six |
| The installer | `install.sh` | Makes the folder, installs, undoes |

## Decisions worth knowing

**The folder is `/data/local/tmp/nx-boot`.** The boot animation starts long before apps and their storage are ready, so the file has to be somewhere it can be read that early. An app can't make a folder there, so the computer makes it once. It's open to every app on the console, which may add, replace or delete a file there. Android treats an app that was removed and installed again as a stranger, and only an open folder lets it delete what it added before.

**It needs a firmware that looks away.** Android has a guard called SELinux, and normally it forbids an app to change a setting like this one. On the tested firmware the guard only takes notes. The app never tries to change that. It reads the setting back after every change and says so when the change didn't take.

**Pictures in the zip aren't compressed.** The player skips the ones that are. The app stores them plainly, whatever the zip you gave it looked like.

**A loop stays short.** Android keeps every picture of a part that repeats in graphics memory. At 1024 x 768 that's 3 MB each, so 60 of them is where the app draws the line.

**An animation that ends gets a last picture that stays.** Otherwise the screen would go black before Android is up.

**A failed file is harmless.** If the zip is gone or can't be read, the firmware plays TrimUI's waves and the console starts as always.

## The zip, if you want to make one

`desc.txt` comes first, then folders with numbered PNGs:

```text
1024 768 30
p 1 0 part0
p 0 0 part1
```

That's the size and the speed, then a part that plays once, then a part that repeats until Android is up. Keep the first part under three and a half seconds, because a start only shows about five. Zip it without compression:

```bash
zip -0 -r my-animation.zip desc.txt part0 part1
```

The whole format is described in [Android's source](https://android.googlesource.com/platform/frameworks/base/+/master/cmds/bootanimation/FORMAT.md).

## The numbers

| What | Value | How it was measured |
|---|---|---|
| Size of the app | 3.0 MB | The release file. Nearly all of it is the six animations |
| How long a boot animation shows | About 5 s | The log of one restart of a Hammer Pro U, 27 December 2026 |
| Drawing one picture of the preview | 5 ms | Middle value of Android's frame statistics on the Hammer Pro U, version 1.0.0 |
| Permissions | 1 | It may run once after a start, for Random. It can't go online |
| Code | About 800 lines of Java, no libraries | Counted. The installer and the script that draws come on top |

## Tests

There are none that run by themselves. Every screen was opened and looked at, and what was tried on what is in [limits](limits.md).
