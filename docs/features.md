# What Boot Animation can do

One list, from top to bottom. The buttons are the ones printed on the console.

| Button | What it does |
|---|---|
| Up, Down | One row. At the ends it goes round |
| Left, Right, L1, R1 | One page |
| A | Use the row you're on |
| X | Preview on the full screen, and back |
| Y, twice | Delete an animation you added |
| B, Menu | Leave |

Touch works too: tap a row to look at it, tap it again to use it, tap the preview for the full screen.

## The list

A tick marks what plays at the next start. The app reads it from the console's setting every time, so it's right even if something else has changed it.

![The list with Landing chosen](media/02-the-list.png)

State: Tested on a Hammer Pro U, version 1.0.0, 27 December 2026

## The six animations

| Name | What happens |
|---|---|
| Landing | A small rocket comes down on its flame and stands on the pad. The lights beside it blink |
| Sunrise | A sun comes up over a grid that runs towards you |
| Warp | Stars race past and slow down, until one of them stays in the middle |
| Cartridge | A cartridge drops into its slot, and the light goes on |
| Pulse | A heartbeat draws a controller, and its outline keeps the beat |
| Terminal | A terminal checks the screen, the buttons and the games. It doesn't find a bedtime, and the cursor waits |

![All six, side by side](media/01-six-animations.gif)

State: Landing Tested at a real start of a Hammer Pro U, version 1.1.0-beta.1, 27 December 2026. The other five Bench only, in an Android 15 emulator

## Add your own

Choose "Add your own" and press A. Android's file chooser opens, and it can see the console and the card. Whatever you pick is copied, so you can delete the original.

| You pick | You get | Limits |
|---|---|---|
| A picture | It fades in from black and stays | None worth naming |
| A GIF | The whole GIF, over and over | Up to 45 pictures. Longer GIFs skip some, at the same speed |
| A boot animation, the `.zip` kind | Its parts and its speed, as they were | 300 pictures in all, 60 in a part that repeats, 64 MB |

Everything is made as large as it fits on 1024 x 768, on black. Small pixel pictures grow in whole steps, so a square stays a square.

![A pixel cat that somebody added](media/03-add-your-own.png)

To get rid of it, stand on it and press Y twice. If it was the one in use, the console goes back to TrimUI's animation.

State: Tested on a Hammer Pro U, where an added animation played at a real start, version 1.1.0-beta.1, 27 December 2026. Making other sizes fit and deleting Bench only, in an Android 15 emulator

## Random

With Random on, the app wakes up for a moment after every start and picks the animation for the next one. It never picks the one that has just played. Choose any other row to switch it off.

![The Random row](media/04-random.png)

State: Tested on a Hammer Pro U, version 1.0.0, 27 December 2026

## TrimUI Original

The last row gives the console its waves back. The app stays, and so do the animations.

State: Bench only, in an Android 15 emulator, version 1.1.0-beta.1, 27 December 2026
