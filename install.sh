#!/bin/bash
# Installs Boot Animation on a TrimUI Brick Hammer Pro U over a USB cable, without root. Nothing restarts.
#   bash install.sh              make the folder and install or update the app (the APK sits next to this script)
#   bash install.sh status       what is on the console and what plays at the next start
#   bash install.sh add FILE...  copy finished boot animation zips from this computer (1024x768, nothing compressed)
#   bash install.sh use NAME     choose one from this computer, by the name of its zip
#   bash install.sh off          TrimUI's own animation again (the app and the files stay)
#   bash install.sh remove       undo everything: TrimUI's animation, no app, no files
# With more than one device on the cable, put DEVICE=serial in front. ADB=/path/to/adb if adb isn't in the PATH.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
ADB="${ADB:-adb}"; PROP=persist.sys.customanim.boot; DIR=/data/local/tmp/nx-boot; APP=com.nxextras.bootanim
# The folder is open to all on purpose: Android sees a reinstalled app as a new user, and it has to be able to delete
# what the old one added.
say() { echo "$*"; }
die() { echo "$*" >&2; exit 1; }
command -v "$ADB" >/dev/null || die "adb is missing. It comes with Android's platform tools."
if [ -z "${DEVICE:-}" ]; then
  list="$("$ADB" devices </dev/null | awk 'NR > 1 && NF == 2')"
  [ -n "$list" ] || die "No device found. Is USB debugging on, and does the cable carry data?"
  [ "$(wc -l <<<"$list")" -eq 1 ] || die "More than one device. Put DEVICE=serial in front:
$list"
  case "$list" in *unauthorized) die "The console is asking for permission. Say Allow there, then run this again." ;; esac
  DEVICE="$(awk '{print $1}' <<<"$list")"
fi
on() { "$ADB" -s "$DEVICE" shell "$1" </dev/null | tr -d '\r'; }
model="$(on 'getprop ro.product.model')"
case "$model" in TG4070 | sdk_gphone*) ;; *) die "This is a $model, not a Hammer Pro U (TG4070). Nothing was changed." ;; esac

copy() {   # checked on arrival, and it only gets its real name when it's complete
  local n s; n="$(basename "$1")"; s="$( (sha1sum "$1" 2>/dev/null || shasum "$1") | cut -d' ' -f1)"
  case "$n" in *[!A-Za-z0-9._-]*) die "Letters, digits, dots, - and _ only, please: $n" ;; *.zip) ;; *) die "Not a zip: $n" ;; esac
  [ "$(on "sha1sum $DIR/$n 2>/dev/null" | cut -d' ' -f1)" = "$s" ] && return
  "$ADB" -s "$DEVICE" push "$1" "$DIR/$n.part" >/dev/null 2>&1 </dev/null || die "Couldn't copy $n"
  [ "$(on "sha1sum $DIR/$n.part" | cut -d' ' -f1)" = "$s" ] || die "$n arrived broken"
  on "chmod 644 $DIR/$n.part && mv $DIR/$n.part $DIR/$n"; say "Copied $n"
}
status() {
  local now v; now="$(on "getprop $PROP")"; v="$(on "dumpsys package $APP" | sed -n 's/^ *versionName=//p' | head -1)"
  say "App:        ${v:-not installed}"
  say "Animations: $(on "ls $DIR 2>/dev/null" | grep -c '\.zip$' || true)"
  [ -n "$now" ] || now="TrimUI's own"
  say "Next start: $now"
}

case "${1:-install}" in
  install)
    apk="$(ls -t "$here"/*.apk 2>/dev/null | head -1)"; [ -n "$apk" ] || die "There's no APK next to install.sh"
    on "mkdir -p $DIR && chmod 777 $DIR"
    out="$("$ADB" -s "$DEVICE" install -r "$apk" 2>&1 </dev/null)" || case "$out" in
      *UPDATE_INCOMPATIBLE*) die "There's a Boot Animation on it that was signed with another key. Remove that one first: adb uninstall $APP" ;;
      *) die "$out" ;; esac
    say "Installed $(basename "$apk"). Open Boot Animation on the console, choose one and press A." ;;
  status) status ;;
  add) shift; [ $# -gt 0 ] || die "Which files?"; on "mkdir -p $DIR && chmod 777 $DIR"; for f in "$@"; do copy "$f"; done; status ;;
  use)
    n="${2:-}"; n="${n%.zip}"; case "$n" in "" | *[!A-Za-z0-9._-]*) die "Which one? $(on "ls $DIR" | tr '\n' ' ')" ;; esac
    [ -n "$(on "ls $DIR/$n.zip 2>/dev/null")" ] || die "Not there. These are: $(on "ls $DIR" | tr '\n' ' ')"
    on "setprop $PROP $DIR/$n.zip"; status ;;
  off) on "setprop $PROP ''"; status ;;
  remove)
    on "setprop $PROP ''; rm -rf ${DIR:?}"; "$ADB" -s "$DEVICE" uninstall "$APP" >/dev/null 2>&1 </dev/null || true; status ;;
  *) sed -n '2,9s/^# \{0,1\}//p' "$0"; exit 1 ;;
esac
