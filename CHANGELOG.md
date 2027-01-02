# Changelog

## 2027-01-01 21:08 EST

- Android app that opens the news brief full screen, built, tested on an emulator and published by GitHub Actions.

## 2027-01-01 20:18 EST

- ESPN and NPR work on Streamlit: ESPN through its news API for six leagues, NPR through the member station KOSU.
- The page footer says why a feed isn't responding.

## 2027-01-01 20:14 EST

- On phones, the filters sit in a bar at the bottom of the screen.
- Reading times are labeled "Time to read" and every choice says "min".
- AI research is now AI news & research: AI stories from every non-sports feed, plus eight more AI sources.
- New topic: Trending on X, through X's official API. It stays empty until an API key is added.
- Breaking news ranks higher, and coverage of one big event is grouped far better.

## 2027-01-01 17:18 EST

- Fixed: longer briefs could not be scrolled on Streamlit, which hid AI research, Economy and Sports.

## 2027-01-01 17:06 EST

- Runs on Streamlit (`app.py`) with the same page, ready for Streamlit Community Cloud and a phone home screen.
- Moved the page to `web/index.html`.

## 2027-01-01 16:54 EST

- New design: a white topic board with a color for each topic. A 15-minute brief fits on one laptop screen.
- Clicking a story opens a side panel with its summary and left, center and right coverage.
- Controls moved into one bar at the top. Organizing by topic is now the default.

## 2027-01-01 16:48 EST

- AI research now alternates company and lab news with papers. AI stories from tech outlets are filed there instead of under Tech & business.

## 2027-01-01 16:46 EST

- Reading time is split equally across topics. Every topic now has an article to open in briefs over 5 minutes, with its time sized to fit.

## 2027-01-01 16:43 EST

- Fewer stories for the same reading time: 15 minutes now gives about 15 instead of 21.

## 2027-01-01 16:43 EST

- First prototype: 38 feeds, story grouping, reading-time budget, sorting and leaning filters, ask box.
