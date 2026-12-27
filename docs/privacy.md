# What stays, what leaves

Nothing leaves. The app has no permission to go online, so it couldn't if it wanted to.

| What | Where it is kept | Who can see it | How to delete it |
|---|---|---|---|
| The six animations, and the ones you added | `/data/local/tmp/nx-boot` on the console | Every app on the console, and a computer on the cable | Y twice for one you added, `bash install.sh remove` for all |
| Which one plays | The system setting `persist.sys.customanim.boot` | Every app on the console | Choose TrimUI Original |
| Whether Random is on | The app's private folder | The app | Remove the app |

## What the app can see

It can see its folder, and the one file that you pick in Android's file chooser. It has no permission for your pictures, your card or anything else. Its single permission lets it run once after a start, so that Random can pick.

An added picture is a copy, and other apps on the console can read, replace or delete it. Pick something you'd show around anyway, since it's on the screen at every start.

## What it never does

There's no account, no advert, no counting of what you do and no search for updates.
