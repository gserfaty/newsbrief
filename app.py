"""The news brief on Streamlit. Run: streamlit run app.py"""
from pathlib import Path

import streamlit as st
import streamlit.components.v1 as components

import news

st.set_page_config(page_title="News brief", page_icon="📰", layout="wide")
# Give the whole screen to the page; it scrolls itself, so its side panels stay in view.
st.markdown("""<style>
[data-testid="stHeader"], [data-testid="stToolbar"], footer { display: none; }
.stApp, [data-testid="stMain"] { overflow: hidden; }
.stMainBlockContainer, .block-container { padding: 0 !important; max-width: none !important; }
[data-testid="stVerticalBlock"] { gap: 0; }
[data-testid="stElementContainer"]:has(style) { display: none; }
iframe { display: block; height: 100vh !important; height: 100dvh !important; }
</style>""", unsafe_allow_html=True)


@st.cache_data(ttl=news.REFRESH_MINUTES * 60, show_spinner=False)
def collect():
    """Collect all the news: one copy shared by every visitor, refreshed on the first visit after it expires."""
    news.refresh()
    return news.stories, news.updated, news.failed_outlets()


# A key saved in Streamlit's secrets becomes an environment variable, which news.py reads.
st.secrets.load_if_toml_exists()

page = components.declare_component("brief", path=str(Path(__file__).with_name("web")))

# The page sends the reader's choices; the script reruns and sends back the matching brief.
asked = st.session_state.get("page")
data = None
if isinstance(asked, dict):
    try:
        args = news.choices(asked)
    except (ValueError, TypeError, AttributeError):
        args = None
    if args:
        data = {**news.payload(*collect(), args), "id": asked.get("id")}
page(data=data, key="page", default=None)
