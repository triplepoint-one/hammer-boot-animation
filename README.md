<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/banner.png">
    <img src="docs/media/banner.gif" alt="Boot Animation. Choose what it plays while it wakes up." width="100%">
  </picture>
</p>

Every time I switched on my Hammer Pro U, I got waves. The same waves. Meanwhile my other handheld runs NX Redux, which comes with a whole shelf of boot logos to pick from. You can't give one kid a toy and leave the other one staring at the sea. So here's a shelf for the Hammer.

| Version | Runs on | Needs | Licence | State |
|---|---|---|---|---|
| 1.1.0, 27 December 2026 | TrimUI Brick Hammer Pro U | A Mac or Linux computer and a USB cable, once | [GPL-3.0](LICENSE) | Tested on my Hammer. Five of the six animations are Not tested yet at a real start. [What I tried](docs/limits.md#tested-where) |

<p align="center">
  <img src="docs/media/01-six-animations.gif" alt="Six small screens. A rocket lands, a sun rises over a grid, stars race past, a cartridge drops in, a line draws a controller and a terminal types" width="800">
</p>
<p align="center"><em>Six ways to wake up. All of them quiet, so nobody next to you has to wake up too.</em></p>

## What it does

**Pick one, and that's your wake-up from now on.** Scroll down the list, watch the little preview, press A. Next time you switch the console on, there it is.

![The app's list on the left, with Landing chosen, and its preview playing on the right](docs/media/02-the-list.png)

**Six come with it.** A rocket lands, the sun comes up, stars race past, a cartridge drops in, a heartbeat draws a controller, and a terminal takes itself very seriously.

**Or bring something of yours.** A photo of the dog, a GIF, the boot animation of a phone you used to love. Hand it over and the app makes it fit the screen.

**Can't decide? There's Random.** You get a different one after every start, and never the same one twice in a row.

**Miss the waves?** They're at the bottom of the list. No hard feelings.

| | |
|---|---|
| ![A small pixel cat in the preview, and the hints Back, Delete, Full screen and Use](docs/media/03-add-your-own.png) | ![The Random row, with a line that says it's on](docs/media/04-random.png) |
| Somebody's cat, now with a job. | For people who stand in front of the fridge for too long. |

The whole tour, row by row: [features](docs/features.md).

## Get it running

You need a computer for this part, and only once. A Mac or a Linux one, a USB cable that carries data, and [Android's platform tools](https://developer.android.com/tools/releases/platform-tools), the little kit that lets the two talk to each other.

1. Switch on USB debugging on the console. It's well hidden, and the [install page](docs/install.md) knows where.
2. Download the app and `install.sh` from the [latest release](https://github.com/triplepoint-one/hammer-boot-animation/releases/latest). Put both in one folder.
3. Plug in the cable and run `bash install.sh` in that folder.
4. Open Boot Animation on the console, stand on the one you like and press A. A tick appears.

Now switch it off and on again, for once with something to look forward to.

Never opened a terminal in your life? The [long version](docs/install.md) goes slower, and it also says how to get rid of everything again.

## Try these first

| Do this | What you get |
|---|---|
| Stand on Landing and press X | The rocket gets the whole screen |
| Press A, then restart the console | It lands again, and this time it counts |
| Add a tiny old GIF of yours | Big square pixels, sharp ones. It doesn't turn into soup |
| Choose Random | A small surprise a day |

## The numbers

It's a 3 MB download, and nearly all of that is rocket, sun and stars. You get to see about five seconds of it, and then the console is too awake to care. If you like your numbers with a lab coat on, [they're over here](docs/how-it-works.md#the-numbers).

## What it can't do

**The TrimUI logo at the very beginning stays.** It lives in a part of the console where one wrong move gets you a paperweight. I like mine better as a handheld.

**You'll see your wallpaper for two or three seconds** between the animation and your games. That's Android looking for its slippers. A black wallpaper hides it nicely.

**No sound,** and switching off still looks the way TrimUI made it.

**TrimUI could lock the door I came in through.** It's their firmware, and an update may end the fun. Then the app tells you so, and you get your waves back.

What I tried on the real thing, and what I didn't: [the honest list](docs/limits.md).

## What it changes on your console

One setting and one folder. Nothing of TrimUI's gets replaced, it needs no root, and `bash install.sh remove` puts it all back. The app can't go online even if it wanted to. The setting and the folder have names, and they're in [how it works](docs/how-it-works.md). What the app gets to see is in [privacy](docs/privacy.md), which is a short read.

## How it's made

It's a small app and a script that draws rockets out of squares. If you're the kind of person who opens the bonnet, [how it works](docs/how-it-works.md) is for you.

Made by Rohan Vimal at [Triple Point](https://triplepoint.one). The code was developed with Claude, who has watched these six animations more often than anybody should.

## Thanks

I put up a shelf. These people built the house.

| Who | What for |
|---|---|
| Mohammad Syuhada ([@mohammadsyuhada](https://github.com/mohammadsyuhada)) and everybody behind [NX Redux](https://github.com/nx-redux) | The idea of a shelf full of boot logos, and the look of the list |
| The [Android Open Source Project](https://source.android.com) | The way boot animations work, and for writing it down |
| TrimUI | A console that asks what it should play |
| Alfredo Marco Pradil ([@marcologous](https://github.com/marcologous)) | [Hanken Grotesk](https://github.com/marcologous/hanken-grotesk), the lettering in the banner |

If something breaks, it isn't their fault. Versions and licences: [third-party notices](THIRD_PARTY_NOTICES.md).

## Small print

It comes as it is, without a warranty of any kind. The licence says it in longer words.

Back up your card first. It changes a setting that somebody else's firmware reads.

Animations and pictures you add are yours to look after. If a logo in them belongs to somebody, please keep it on your console.

Made by Triple Point. Not affiliated with, endorsed by or sponsored by the companies named here, nor by NX Redux.

The licence covers the code and the six animations. The names and logos of Triple Point aren't part of it.

Android is a trademark of Google LLC. Mac and macOS are trademarks of Apple Inc., registered in the U.S. and other countries and regions. Claude is a trademark of Anthropic, PBC. All other names belong to their owners.

Licensed under [GPL-3.0](LICENSE).
