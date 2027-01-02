#!/usr/bin/env bash
# Runs the app on a connected phone or emulator and saves screenshots to out/.
set -euo pipefail
cd "$(dirname "$0")"
app=io.github.gserfaty.newsbrief
shot() { adb exec-out screencap -p > "out/$1.png"; }
front() { adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity' || true; }
timeout 60 sh -c 'until adb shell ping -c1 -W2 serfatynews.streamlit.app >/dev/null 2>&1 || adb shell dumpsys connectivity | grep -q "VALIDATED"; do sleep 2; done'
adb install -r out/serfaty-news.apk
adb logcat -c
adb shell am start -W -n $app/.MainActivity
sleep 45; shot 1-home; front
adb logcat -d | grep -E "NewsBrief|chromium|AndroidRuntime" > out/log.txt || true
if grep "page failed" out/log.txt; then exit 1; fi
size=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); w=${size%x*}; h=${size#*x}
adb shell input swipe $((w/2)) $((h*7/10)) $((w/2)) $((h*3/10)) 400; sleep 2; shot 2-scrolled
adb shell input swipe $((w/2)) $((h*3/10)) $((w/2)) $((h*9/10)) 400; sleep 2
adb shell input tap $((w/3)) $((h*26/100)); sleep 3; shot 3-story
# "Read at ..." must leave the app for the phone's browser
adb shell uiautomator dump /sdcard/ui.xml > /dev/null; adb exec-out cat /sdcard/ui.xml > out/ui.txt
read -r x1 y1 x2 y2 < <(grep -oE '"Read at [^>]*bounds="[^"]*"' out/ui.txt | head -1 | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | tr -cs '0-9' ' ' | sed 's/^ //'; echo)
adb shell input tap $(((x1+x2)/2)) $(((y1+y2)/2)); sleep 8; shot 5-article; front | tee out/article.txt
if grep -q $app out/article.txt; then exit 1; fi
adb shell am start -W -n $app/.MainActivity > /dev/null; sleep 3
adb shell input keyevent BACK; sleep 2; shot 4-after-back; front | tee out/after-back.txt
grep -q $app out/after-back.txt
adb logcat -d -s AndroidRuntime:E | tee out/crashes.txt
if grep -q $app out/crashes.txt; then exit 1; fi
