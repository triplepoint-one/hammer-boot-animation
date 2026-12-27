<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/banner.png">
    <img src="docs/media/banner.gif" alt="Boot Animation. Choose what it plays while it wakes up." width="100%">
  </picture>
</p>

I start my handheld several times a day, and every time it showed me somebody else's waves. NX Redux had spoiled me with a whole shelf of boot logos on the other console, so the Hammer needed a shelf too.

| Version | Runs on | Needs | Licence | State |
|---|---|---|---|---|
| 1.1.0, 27 December 2026 | TrimUI Brick Hammer Pro U (TG4070), Android 15 | A computer with `adb` and a USB cable, once | [GPL-3.0](LICENSE) | Tested on one Hammer Pro U. Five of the six animations are Not tested yet at a real start, and some parts are Bench only: [the table](docs/limits.md#tested-where) |

<p align="center">
  <img src="docs/media/01-six-animations.gif" alt="Six small screens. A rocket lands, a sun rises over a grid, stars race past, a cartridge drops in, a line draws a controller and a terminal types" width="800">
</p>
<p align="center"><em>Six ways to wake up, all of them quiet.</em></p>

## What it does

**Pick an animation** from a list, with its preview playing next to it. The console plays it from the next start on. No root, and no system file is touched.

![The app's list on the left, with Landing chosen, and its preview playing on the right](docs/media/02-the-list.png)

**Six animations** come with it, drawn for this screen: Landing, Sunrise, Warp, Cartridge, Pulse and Terminal.

**Add your own.** A picture, a GIF, or a boot animation made for some phone. The app makes it fit the screen, right on the console.

**Random** picks a different one after every start, and never the same one twice in a row.

**TrimUI Original** brings the waves back, in case you miss them.

| | |
|---|---|
| ![A small pixel cat in the preview, and the hints Back, Delete, Full screen and Use](docs/media/03-add-your-own.png) | ![The Random row, with a line that says it's on](docs/media/04-random.png) |
| A GIF of a cat, added on the console | Random, for people who can't decide |

Everything it can do, one by one: [features](docs/features.md).

## Get it running

You need a Mac or Linux computer with Android's platform tools, and a USB-C cable that carries data.

1. Switch on USB debugging on the console. The [install page](docs/install.md) says where that hides.
2. Download the APK and `install.sh` from the [latest release](https://github.com/triplepoint-one/hammer-boot-animation/releases/latest) into the same folder.
3. Plug in the cable and run `bash install.sh` in that folder.
4. Open Boot Animation on the console, choose one and press A. A tick appears next to it.

You'll see it at the next start. The long version, with updates and how to undo everything: [install](docs/install.md).

## Try these first

| Do this | What you get |
|---|---|
| Stand on Landing and press X | The rocket lands on the whole screen |
| Press A, then restart the console | It lands again, this time for real |
| Add your own, then a GIF of 160 x 144 | Big square dots, in whole steps, with no blur |
| Random, A | A small surprise a day |

## The numbers

| What | Value | How it was measured |
|---|---|---|
| Size of the app | 3.0 MB | The release file. Nearly all of it is the six animations |
| How long a boot animation shows | About 5 s | The log of one restart of a Hammer Pro U, 27 December 2026 |
| Drawing one picture of the preview | 5 ms | Middle value of Android's frame statistics on the Hammer Pro U, version 1.0.0 |
| Permissions | 1 | It may run once after a start, for Random. It can't go online |

## What it can't do

The TrimUI logo at the very beginning stays. It sits in the bootloader, and a mistake there can turn a console into a paperweight. No, thank you.

For two or three seconds between the animation and your home screen, Android shows its wallpaper. That's Android waiting for its storage. A black wallpaper hides it well.

It works because this firmware lets ordinary apps change the setting. An update from TrimUI could end that. Then the app says so, and the console plays TrimUI's waves again.

It doesn't do sound, and it leaves the shutdown animation alone.

The full table of what was tested where: [limits](docs/limits.md).

## What it changes on your console

One system setting, `persist.sys.customanim.boot`, and one folder, `/data/local/tmp/nx-boot`. The firmware's boot animation player reads the setting by itself, that hook is TrimUI's work. One line undoes all of it: `bash install.sh remove`.

What the app sees and what stays where: [privacy](docs/privacy.md).

## How it's made

About 800 lines of plain Java without a single library, and a shell script. The animations are drawn by a Python script on a grid of 256 x 192 squares. The drawing is in [how it works](docs/how-it-works.md).

Made by Rohan Vimal at [Triple Point](https://triplepoint.one). The code was developed with Claude, who has watched these six animations more often than anybody should.

## Thanks

These people did the parts that made this easy. If something breaks, it isn't their fault.

| Who | What for |
|---|---|
| Mohammad Syuhada ([@mohammadsyuhada](https://github.com/mohammadsyuhada)) and everybody behind [NX Redux](https://github.com/nx-redux) | The idea of a shelf of boot logos, and the look of the list |
| The [Android Open Source Project](https://source.android.com) | The boot animation format, and a good description of it |
| TrimUI | A boot animation player that asks a setting what to play |
| Alfredo Marco Pradil ([@marcologous](https://github.com/marcologous)) | [Hanken Grotesk](https://github.com/marcologous/hanken-grotesk), the lettering in the banner |

Versions and licences: [third-party notices](THIRD_PARTY_NOTICES.md).

## Small print

It comes as it is, without a warranty of any kind. The licence says it in longer words.

Back up your card first. It changes a setting that somebody else's firmware reads.

Animations and pictures you add are yours to look after. If a logo in them belongs to somebody, please keep it on your console.

Made by Triple Point. Not affiliated with, endorsed by or sponsored by the companies named here, nor by NX Redux.

The licence covers the code and the six animations. The names and logos of Triple Point aren't part of it.

Android is a trademark of Google LLC. Mac and macOS are trademarks of Apple Inc., registered in the U.S. and other countries and regions. Claude is a trademark of Anthropic, PBC. All other names belong to their owners.

Licensed under [GPL-3.0](LICENSE).
