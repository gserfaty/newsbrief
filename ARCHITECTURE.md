# Architecture

- `news.py`: collecting, ranking and the local web server, standard library only
- `web/index.html`: the page
- `app.py`: the same page on Streamlit
- `android/`: an app that shows the Streamlit page in a web view and opens articles in the browser. `build.sh` uses the plain SDK tools, `try.sh` checks it on an emulator, and the signing key is a GitHub secret.

On Streamlit, the page is a custom component. It sends your choices to `app.py`, which reruns and sends back the brief with the same request id. One collection is cached for 30 minutes and shared by all visitors, and refreshes on the next visit after that. Only the `web` folder is served to browsers. Streamlit turns off scrolling for the frame, so the page's body scrolls itself there.

1. **Collect.** A background thread fetches every entry in `FEEDS` at startup and every 30 minutes. Articles are held in memory. A feed that fails keeps its last good articles and is named in the page footer.
2. **Group.** `cluster` compares the words in each article with those of every group so far, giving rare words more weight, and merges articles about the same event. `SAME_STORY` sets how alike they must be.
3. **Rank.** A story's trending score adds up the outlets covering it, each counting half as much for every `HALF_LIFE` hours since it reported.
4. **Budget.** `brief` splits the minutes equally: the topic with the least time so far always gets the next story. Above 5 minutes, 60% of each topic's share goes to articles to open, with the time for each sized to fit. If a topic runs out of stories, the others use its time. AI shows two news stories per paper; `AI_NEWS` decides which headlines from other topics count as AI. Each summary costs its reading time plus `PAUSE_MIN`.
5. **X.** If `X_BEARER_TOKEN` is set, `refresh_x` gets the current US trends, then searches for popular posts about them. It runs at most every `X_MINUTES`, counting failures, to limit cost.
6. **Ask.** `ask` sends the current brief and the question to the `claude` command.

## Page

`web/index.html` asks for stories whenever a control changes. By topic or leaning, it draws one section per group; by trending or newest, one flat grid. Briefs over 15 stories show summaries only for lead stories. Story details and the ask box are native `<dialog>` side panels. Your choices are remembered in the browser.

## Safety

- The server listens on 127.0.0.1 and rejects other Host headers. Questions must be sent as JSON, so other websites can't submit them.
- Feed text is untrusted. The page inserts it as text, never HTML, and accepts only http and https links.
- Claude runs with no tools, settings or plugins, so text in a news story can't make it act.
