# What it can't do, and what was tested

## Limits

1. The TrimUI logo right after switching on stays. It's in the bootloader, and this app keeps away from it.
2. Between the animation and your home screen, Android shows its wallpaper for two or three seconds.
3. A start shows a boot animation for about five seconds. Whatever comes later in a long one, you won't see.
4. It depends on a hook and on a relaxed guard in TrimUI's firmware. An update can take away either.
5. A factory reset deletes the folder and the setting. Run the installer again.
6. An added loop can have 60 pictures at most, an added GIF is cut down to 45, and a zip can't be larger than 64 MB.
7. Every app on the console can change the setting. That's how this firmware is, with or without this app. The folder is open too, so any app can add, replace or delete an animation.
8. No sound, and no shutdown animation.

## Tested where

"Tested" means it ran on the real thing. "Bench only" means something stood in for the real thing. "Not tested yet" means nobody has run it.

The console was a TrimUI Brick Hammer Pro U, model TG4070, with Android 15 and firmware `TG4070_B15_EN_U_02_20261207`. The emulator was Android 15 with a screen of 1024 x 768 and its guard set the way the console has it.

| Feature | State | On what | Version and day |
|---|---|---|---|
| An animation chosen in the app plays at the next start | Tested | Hammer Pro U, with two animations that aren't in this repository | 1.0.0, 27 December 2026 |
| Random picks another one after a start | Tested | Hammer Pro U | 1.0.0, 27 December 2026 |
| The list, the preview, the full screen and the buttons | Tested | Hammer Pro U | 1.0.0, 27 December 2026 |
| Landing, chosen in the app and played at a real start | Tested | Hammer Pro U | 1.1.0-beta.1, 27 December 2026 |
| The other five, at a real start | Not tested yet | They run in the preview | |
| A black wallpaper between the animation and the home screen | Tested | Hammer Pro U | 27 December 2026 |
| Adding a GIF and a boot animation that already have the size of the screen | Tested | Hammer Pro U | 1.1.0-beta.1, 27 December 2026 |
| Adding a picture, a GIF and a boot animation of another size | Bench only | Emulator | 1.1.0-beta.1, 27 December 2026 |
| An added animation, at a real start | Tested | Hammer Pro U, with one that already had the size of the screen | 1.1.0-beta.1, 27 December 2026 |
| Saying no to a loop that's too long, a zip without an animation and a file that isn't a picture | Bench only | Emulator | 1.1.0-beta.1, 27 December 2026 |
| Deleting an added one, also while it's in use | Bench only | Emulator | 1.1.0-beta.1, 27 December 2026 |
| TrimUI Original | Bench only | Emulator, where only the setting could be checked | 1.1.0-beta.1, 27 December 2026 |
| The message when the firmware refuses | Bench only | Emulator with its guard switched on | 1.1.0-beta.1, 27 December 2026 |
| The installer, with the signed 1.1.0 on a console whose test version had been removed. The animations and the choice stayed | Tested | A Mac and the Hammer Pro U | 1.1.0, 27 December 2026 |
| The installer, as an update over 1.0.0, and its `status` | Tested | A Mac and the Hammer Pro U | 1.1.0-beta.1, 27 December 2026 |
| Its other extras: `add`, `use`, `off` and `remove` | Bench only | A Mac and the emulator | 1.1.0-beta.1, 27 December 2026 |
| The installer on Linux | Not tested yet | | |
| After a firmware update from TrimUI | Not tested yet | | |
| Any other console | Not tested yet | The installer stops on them | |
