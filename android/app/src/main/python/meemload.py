"""Downloads one link with yt-dlp. Called from DownloadService."""
import glob
import hashlib
import json
import os
import re
import sys
import urllib.request

FORMATS = {
    "video": "b[ext=mp4]/b",
    # Sites such as TikTok have no separate audio: the app then takes it out of the video.
    "audio": "ba[ext=m4a]/b[ext=mp4]/b",
}


def _version(text):
    return tuple(int(n) for n in re.findall(r"\d+", text))


def _wheels(folder):
    return sorted(glob.glob(os.path.join(folder, "yt_dlp-*.whl")), key=lambda f: _version(os.path.basename(f)))


def _prepare(folder):
    """Put a newer yt-dlp, if update() saved one, ahead of the one built into the app."""
    if "yt_dlp" not in sys.modules:
        saved = _wheels(folder)
        if saved:
            sys.path.insert(0, saved[-1])
    import yt_dlp
    return yt_dlp


def version(folder):
    return _prepare(folder).version.__version__


def update(folder):
    """Save the newest yt-dlp from PyPI. It is used from the next start of the app."""
    current = version(folder)
    with urllib.request.urlopen("https://pypi.org/pypi/yt-dlp/json", timeout=20) as r:
        info = json.load(r)
    newest = info["info"]["version"]
    if _version(newest) <= _version(current):
        return ""
    wheel = next(f for f in info["urls"] if f["packagetype"] == "bdist_wheel")
    with urllib.request.urlopen(wheel["url"], timeout=60) as r:
        data = r.read()
    if hashlib.sha256(data).hexdigest() != wheel["digests"]["sha256"]:
        raise ValueError("The yt-dlp update did not match its checksum")
    os.makedirs(folder, exist_ok=True)
    old = _wheels(folder)
    target = os.path.join(folder, f"yt_dlp-{newest}.whl")
    with open(target + ".part", "wb") as f:
        f.write(data)
    os.replace(target + ".part", target)
    for f in old[:-1]:
        os.remove(f)
    return newest


class Cancelled(Exception):
    pass


def find_link(text):
    found = re.search(r"https?://\S+", text or "")
    return found.group(0) if found else ""


def download(link, kind, work, updates, listener):
    """Download into the folder work and return the file. listener.onProgress(percent) returns False to stop."""
    yt_dlp = _prepare(updates)
    for f in glob.glob(os.path.join(glob.escape(work), "*")):
        os.remove(f)
    last = [-1]

    def progress(d):
        total = d.get("total_bytes") or d.get("total_bytes_estimate") or 0
        percent = int(100 * (d.get("downloaded_bytes") or 0) / total) if total else 0
        if not listener.onProgress(min(percent, 100)):
            raise Cancelled()
        last[0] = percent

    options = {
        "format": FORMATS[kind],
        "outtmpl": os.path.join(work.replace("%", "%%"), "media.%(ext)s"),
        "noplaylist": True,
        "playlist_items": "1",
        "quiet": True,
        "noprogress": True,
        "color": "never",
        "cachedir": False,
        "fixup": "never",  # needs ffmpeg, which the app does not carry
        "progress_hooks": [progress],
    }
    try:
        with yt_dlp.YoutubeDL(options) as ydl:
            ydl.download([link])
    except yt_dlp.utils.DownloadError as e:
        cause = e.exc_info[1] if e.exc_info else None
        if isinstance(cause, Cancelled):
            return ""
        raise RuntimeError(re.sub(r"^ERROR: ", "", str(e)).split("; please report")[0]) from None
    except Cancelled:
        return ""
    files = [f for f in glob.glob(os.path.join(glob.escape(work), "media.*")) if not f.endswith((".part", ".ytdl"))]
    if not files:
        raise RuntimeError("No file was downloaded")
    return files[0]
