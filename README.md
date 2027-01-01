# News brief

A daily news brief that fits the time you have. Pick 5 to 60 minutes and it chooses how many stories to show across world news, US politics, tech and business, AI research, the economy and sports.

- Splits your time equally across the topics you pick
- Shows every topic on one board, sized to avoid scrolling
- Merges coverage of the same event: click a story to compare left, center and right headlines
- Organizes by trending, topic, political leaning or newest
- Shows only left, center or right outlets, or only stories both left and right covered
- Checks its feeds every 30 minutes while running
- Answers questions about the current brief using Claude

## Run it

Needs Python 3.11 or newer. There is nothing to install.

```bash
python3 news.py
```

Then open http://localhost:8765. The ask box also needs the [Claude Code](https://claude.com/claude-code) command, signed in with `claude auth login`.

Check the logic with `python3 news.py test`.

## Change it

Feeds, outlet leanings, refresh interval and reading speed are all at the top of `news.py`. To see fewer stories for the same time, raise `PAUSE_MIN`.

## Limits

- X (Twitter) is not connected. It needs a paid API key.
- It runs on your own computer only. Phone use needs hosting and a login first.
- Leanings are rough labels for each outlet, not for each article.
- Reading times are estimates. Articles to open are given 1 to 5 minutes each, depending on your time, not their real length.

See [ARCHITECTURE.md](ARCHITECTURE.md) for how it works and [CHANGELOG.md](CHANGELOG.md) for history.
