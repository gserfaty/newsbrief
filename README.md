# News brief

A daily news brief that fits the time you have. Pick 5 to 60 minutes and it chooses how many stories to show across world news, US politics, tech and business, AI, the economy, sports and trending posts on X.

- Splits your time equally across the topics you pick
- Shows every topic on one board, sized to avoid scrolling
- Merges coverage of the same event: click a story to compare left, center and right headlines
- Organizes by trending, topic, political leaning or newest
- Shows only left, center or right outlets, or only stories both left and right covered
- Checks its feeds every 30 minutes while running
- Answers questions about the current brief using Claude (local version only)

## Run it

Needs Python 3.11 or newer. There is nothing to install.

```bash
python3 news.py
```

Then open http://localhost:8765. The ask box also needs the [Claude Code](https://claude.com/claude-code) command, signed in with `claude auth login`.

Check the logic with `python3 news.py test`.

## Put it online and on your phone

1. Go to [share.streamlit.io](https://share.streamlit.io) and choose **Create app**.
2. Pick the `gserfaty/newsbrief` repo, branch `main`, main file `app.py`. No secrets are needed.
3. On your phone, open the app's address with `/?embed=true` on the end, then choose **Add to Home Screen** from the browser's share or menu button.

To run that version on your computer first:

```bash
python3 -m venv .venv && .venv/bin/pip install -r requirements.txt && .venv/bin/streamlit run app.py
```

## Android app

Download it from the [latest release](https://github.com/gserfaty/newsbrief/releases/latest/download/serfaty-news.apk) and open it on a phone with Android 8 or newer. iPhones can't install shared app files, so use Add to Home Screen there.

The app shows the hosted brief, so changes to the brief reach it without an update. To publish a new version of the app itself, run the **Android app** workflow on GitHub with **publish** checked.

## Connect X

Trending on X uses X's official API, which charges per post. X bans scraping, so there is no free route.

1. Create an app at [console.x.com](https://console.x.com), add credit and set a **spending limit**.
2. Copy its bearer token. Never commit it or share it.
3. On Streamlit, open the app's **Settings → Secrets** and add `X_BEARER_TOKEN = "your token"`. Locally, set it as an environment variable.

Each collection costs about $0.16 (January 2027 prices) and happens at most every 2 hours, when someone opens the app. Change this with the `X_` settings at the top of `news.py`. The local version collects all the time it is running.

## Change it

Feeds, outlet leanings, refresh interval and reading speed are all at the top of `news.py`. To see fewer stories for the same time, raise `PAUSE_MIN`.

## Limits

- On Streamlit's free hosting, the app sleeps when nobody uses it for a while and takes a moment to wake.
- Ask Claude is hidden on Streamlit, because it uses the Claude command on your own computer.
- Leanings are rough labels for each outlet, not for each article.
- Reading times are estimates. Articles to open are given 1 to 5 minutes each, depending on your time, not their real length.

See [ARCHITECTURE.md](ARCHITECTURE.md) for how it works and [CHANGELOG.md](CHANGELOG.md) for history.
