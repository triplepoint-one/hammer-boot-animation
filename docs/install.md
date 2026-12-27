# Install Boot Animation

Slowly, one step after the other. Everything here can be undone, and further down it says how.

## Before you start

| You need | Why | Where |
|---|---|---|
| A TrimUI Brick Hammer Pro U, model TG4070 | The setting this uses is in its firmware. Tested with `TG4070_B15_EN_U_02_20261207` | Android's Settings, About, Build number |
| A Mac or Linux computer and a USB-C cable that carries data | One step can't be done on the console | |
| Android's platform tools on that computer | They bring `adb`, the program that talks to the console | [developer.android.com](https://developer.android.com/tools/releases/platform-tools) |

## Install

1. On the console, open Android's Settings, then About, and tap "Build number" seven times. Android says that you are a developer now. Congratulations.
2. Go to Settings, System, Developer options and switch on USB debugging.
3. On the computer, download `Boot-Animation-1.1.0.apk` and `install.sh` from the [latest release](https://github.com/triplepoint-one/hammer-boot-animation/releases/latest) into the same folder.
4. Plug in the cable. Open a terminal in that folder. On a Mac, that's the app called Terminal: type `cd` and a space, drag the folder into its window and press Return. Then run:

```bash
bash install.sh
```

5. The console asks whether it may trust this computer. Say yes, and run the line again if it stopped there.
6. Open Boot Animation on the console, choose a row and press A.

In NX Redux Mobile the app is in Tools, All Apps. Press Menu on it and then Add to Tools, and it stays in the list.

The installer makes one folder for the animations, installs the app and restarts nothing. If you like typing, it can do a bit more:

| Run this | And it does this |
|---|---|
| `bash install.sh status` | Says what's on the console and what plays at the next start |
| `bash install.sh add FILE.zip` | Copies a finished boot animation from the computer. It has to be 1024 x 768, with nothing compressed in the zip |
| `bash install.sh use 41_Landing` | Chooses one from the computer |
| `bash install.sh off` | TrimUI's animation again. The app stays |
| `bash install.sh remove` | Undoes everything |

## Check that it works

The row you chose has a tick, and the line under the preview says "Plays at the next start". Restart the console. The TrimUI logo comes first, and then it's your turn.

## Update

Run the installer with the new file. Your animations and your choice stay.

## Remove it

```bash
bash install.sh remove
```

It sets the console back to TrimUI's animation, deletes the folder with the animations and removes the app. Nothing else is left. No hard feelings.

No script at hand? These three lines do the same:

```bash
adb shell "setprop persist.sys.customanim.boot ''"
adb shell rm -r /data/local/tmp/nx-boot
adb uninstall com.nxextras.bootanim
```

If you remove only the app on the console, the console keeps playing the last animation you chose. Choose TrimUI Original first, and it doesn't.

Switch USB debugging off again if you don't use it for anything else.

## If something goes wrong

| You see | It means | Do this |
|---|---|---|
| "adb is missing" | The computer doesn't have Android's platform tools | Install them, or put the path of `adb` in front: `ADB=/path/to/adb bash install.sh` |
| "No device found" | The cable only charges, or USB debugging is off | Try another cable, then step 2 |
| "The console is asking for permission" | The question is waiting on its screen | Wake it, say Allow, run the installer again |
| "More than one device" | A phone is plugged in too | Unplug it, or put `DEVICE=serial` in front |
| "This is a ..., not a Hammer Pro U" | The installer found another model | Nothing was changed. It's only made for the TG4070 |
| "signed with another key" | There's a Boot Animation on it from somebody else's build | `adb uninstall com.nxextras.bootanim`, then run the installer again |
| "One step on a computer is left", in the app | The folder isn't there | Run the installer |
| "This firmware didn't allow the change" | The firmware no longer lets apps change the setting | Try `bash install.sh use 41_Landing`. If that fails too, the update has closed this door |
| TrimUI's waves at the start | The setting is empty, or the file is gone | Open the app and look for the tick |

## Build it yourself

You need a JDK 17 or newer, and from the Android SDK `platforms;android-36` and `build-tools;36.0.0`. There's no Gradle. The six animations are drawn first, and that needs Python 3 with NumPy and Pillow. All in all it takes less than a minute:

```bash
python3 -m pip install numpy pillow
export ANDROID_HOME=/path/to/android-sdk
bash build.sh
bash install.sh
```

This signs the app with your debug key, which is fine for your console. If `python3` can't find NumPy, put another one in front: `PYTHON=/path/to/python3 bash build.sh`. To sign with a real key, put a file `keystore.properties` next to `build.sh`. Git ignores it.

```properties
storeFile=~/my-key.jks
keyAlias=my-key
```

The build then asks for the password. If nobody is there to type it, put it in the environment as `STORE_PASS`, or add a line `storePassword=`, and `keyPassword=` if the key has a different one.

To change an animation, edit `tools/make_animations.py`. This draws just the ones you name, into a folder:

```bash
python3 tools/make_animations.py drawn Landing
```
