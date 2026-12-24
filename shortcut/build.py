#!/usr/bin/env python3
"""Build an unsigned MeemLoad shortcut.

python3 build.py OUTPUT               iOS 15 to 26: a-Shell opens while it downloads
python3 build.py OUTPUT --background  iOS 27 and later: a-Shell stays out of sight
"""
import plistlib
import sys
import uuid

ACTIONS = []
VERSION = "1.4"
BACKGROUND = "--background" in sys.argv
# Sites such as TikTok have no separate audio, so audio falls back to the whole video.
FMT = {"mp4": "b[ext=mp4]/b", "m4a": "ba[ext=m4a]/ba/b[ext=mp4]/b"}
NOTE = "meemload.txt"

# One line of Python, because a-Shell runs each line as its own command. It avoids the
# characters that a shell could act on. It uses the full path of the Shortcuts folder,
# the only place where "Get File" looks, and leaves the last error in NOTE so that the
# shortcut can show it. "progress" is an a-Shell command: iOS can stop background work
# that reports none.
PY_START = (
    "import base64,datetime,os,shutil,subprocess,yt_dlp;p=os.environ['SHORTCUTS'];"
    "f=os.path.join(p,'{name}');n=os.path.join(p,'{note}');t=os.path.join(p,'{temp}');"
    "[os.remove(x) for x in (f,n,t) if os.path.exists(x)];g=[0];"
    "S=lambda q:(q-g[0]) and (g.__setitem__(0,q),os.system('progress '+str(q*5)+'/100'));"
    "H=lambda d:S(int(18*(d.get('downloaded_bytes') or 0)/(d.get('total_bytes') or d.get('total_bytes_estimate') or 1e12)));"
    "L=type('L',(),dict(debug=lambda s,m:print(m),warning=lambda s,m:print(m),"
    "error=lambda s,m:(print(m),open(n,'w').write(m))))();"
    "yt_dlp.YoutubeDL(dict(format='{fmt}',outtmpl=dict(default=t.replace(chr(37),chr(37)+chr(37))),noplaylist=True,"
    "ignoreerrors=True,overwrites=True,noprogress=True,color='never',logger=L,progress_hooks=[H])).download([(lambda s:s[s.index('http'):].split()[0])(base64.b64decode('"
)
PY_END = {
    "mp4": "').decode())]);os.path.exists(t) and os.replace(t,f)",
    # Photos takes no audio, so audio goes straight to a folder that the Files app shows.
    # f appears last: the shortcut reports success only once the copy is in that folder.
    "m4a": "').decode())]);c=f+'.tmp.m4a';"
           "os.path.exists(t) and (subprocess.call(['ffmpeg','-y','-loglevel','error','-i',t,'-vn',"
           "'-c:a','aac','-b:a','192k',c]),os.remove(t));"
           "d=os.path.join(os.path.expanduser('~'),'Documents','MeemLoad');"
           "os.path.exists(c) and (os.makedirs(d,exist_ok=True),"
           "shutil.copy(c,os.path.join(d,'MeemLoad '+str(datetime.datetime.now())[:19].replace(':','-')+'.m4a')),os.replace(c,f));"
           "os.path.exists(f) or os.path.exists(n) or open(n,'w').write('ffmpeg: no audio')",
}


def add(name, **params):
    ident = name if name.startswith("AsheKube") else "is.workflow.actions." + name
    params.setdefault("UUID", str(uuid.uuid4()).upper())
    ACTIONS.append({"WFWorkflowActionIdentifier": ident, "WFWorkflowActionParameters": params})
    return params["UUID"]


def out(uid, name):
    return {"Type": "ActionOutput", "OutputUUID": uid, "OutputName": name}


def attach(value):
    return {"Value": value, "WFSerializationType": "WFTextTokenAttachment"}


def text(*parts):
    s, ranges = "", {}
    for p in parts:
        if isinstance(p, dict):
            ranges["{%d, 1}" % (len(s.encode("utf-16-le")) // 2)] = p
            p = "\ufffc"
        s += p
    return {"Value": {"string": s, "attachmentsByRange": ranges}, "WFSerializationType": "WFTextTokenString"}


def condition(value, code, **extra):
    group = str(uuid.uuid4()).upper()
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=0, WFCondition=code,
        WFInput={"Type": "Variable", "Variable": attach(value)}, **extra)
    return group


def as_text(value):
    return out(add("gettext", WFTextActionText=text(value)), "Text")


def if_no_link(value):
    return condition(value, 999, WFConditionalActionString="http")  # 999: does not contain


def alert(title, message):
    add("alert", WFAlertActionTitle=title, WFAlertActionMessage=message, WFAlertActionCancelButtonShown=False)


def get_file(name):
    return out(add("AsheKube.app.a-Shell.GetFileIntent", ShowWhenRun=False, fileName=name,
                   errorIfNotFound=False, copyFile=True), "File")


def download(b64, ext):
    name = "meemload." + ext
    command = [
        "python3 -m pip install --upgrade --no-deps yt-dlp\n"
        "python3 -c \"" + PY_START.format(name=name, note=NOTE, temp="meemload.part.mp4", fmt=FMT[ext]), out(b64, "Base64 Encoded"), PY_END[ext] + "\""]
    if BACKGROUND:
        add("AsheKube.app.a-Shell.ExecuteLongCommandIntent", ShowWhenRun=False, keepGoing=True, command=text(*command),
            AppIntentDescriptor={"TeamIdentifier": "VG8Z23C8YL", "BundleIdentifier": "AsheKube.app.a-Shell",
                                 "Name": "a-Shell", "AppIntentIdentifier": "ExecuteLongCommandIntent"})
    else:
        add("AsheKube.app.a-Shell.ExecuteCommandIntent", ShowWhenRun=False, keepGoing=True, openWindow="open",
            command=[text(*command, "\nopen shortcuts://")])
        add("waittoreturn")
    # copyFile: iOS 27.2 stops the shortcut without it (holzschu/a-shell issue 1138)
    got = get_file(name)
    group = condition(got, 100)
    if ext == "mp4":
        add("savetocameraroll", WFInput=attach(got))
        done = "تم حفظ الفيديو في الصور | Saved to Photos"
    else:
        done = "تم حفظ الصوت: الملفات ← a-Shell ← MeemLoad\nAudio saved: Files, a-Shell, MeemLoad"
    add("notification", WFNotificationActionTitle="MeemLoad", WFNotificationActionBody=done)
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=1)
    reason = as_text(get_file(NOTE))
    alert("ميم لود | MeemLoad", text("لم يكتمل التحميل | The download did not finish\n\n", reason))
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)


def build():
    # Take the first of these that holds a link: what was shared, the clipboard, then what
    # the user pastes. "Get URLs from Input" is avoided: its input arrives empty on iOS 27.
    # The Python line picks the link out of the text.
    var = {"Type": "Variable", "VariableName": "MeemLoadInput"}
    shared = as_text({"Type": "ExtensionInput"})
    add("setvariable", WFVariableName="MeemLoadInput", WFInput=attach(shared))
    group = if_no_link(shared)
    add("setvariable", WFVariableName="MeemLoadInput", WFInput=attach(out(add("getclipboard"), "Clipboard")))
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)
    group = if_no_link(as_text(var))
    typed = out(add("ask", WFAskActionPrompt=f"الصق رابط الفيديو | Paste the video link ({VERSION})", WFInputType="Text"), "Provided Input")
    add("setvariable", WFVariableName="MeemLoadInput", WFInput=attach(typed))
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)
    plain = as_text(var)
    group = if_no_link(plain)
    alert("ميم لود | MeemLoad", "لم أجد رابطًا صحيحًا. انسخ رابط الفيديو وحاول مرة أخرى.\nNo valid link found. Copy the video link and try again.")
    add("exit")
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)
    b64 = add("base64encode", WFInput=attach(plain), WFBase64LineBreakMode="None")
    menu = str(uuid.uuid4()).upper()
    items = {"فيديو | Video": "mp4", "صوت | Audio": "m4a"}
    add("choosefrommenu", GroupingIdentifier=menu, WFControlFlowMode=0, WFMenuPrompt=f"ميم لود | MeemLoad {VERSION}", WFMenuItems=list(items))
    for title, ext in items.items():
        add("choosefrommenu", GroupingIdentifier=menu, WFControlFlowMode=1, WFMenuItemTitle=title)
        download(b64, ext)
    add("choosefrommenu", GroupingIdentifier=menu, WFControlFlowMode=2)
    return {
        "WFWorkflowName": "MeemLoad",
        "WFWorkflowActions": ACTIONS,
        "WFWorkflowClientVersion": "2605.0.5",
        "WFWorkflowMinimumClientVersion": 900,
        "WFWorkflowMinimumClientVersionString": "900",
        "WFWorkflowIcon": {"WFWorkflowIconStartColor": 463140863, "WFWorkflowIconGlyphNumber": 59511},
        "WFWorkflowTypes": ["ActionExtension"],
        "WFWorkflowInputContentItemClasses": ["WFURLContentItem", "WFStringContentItem"],
        "WFWorkflowOutputContentItemClasses": [],
        "WFWorkflowHasShortcutInputVariables": True,
        "WFWorkflowNoInputBehavior": {"Name": "WFWorkflowNoInputBehaviorGetClipboard", "Parameters": {}},
        "WFWorkflowImportQuestions": [],
        "WFQuickActionSurfaces": [],
    }


if __name__ == "__main__":
    with open(sys.argv[1], "wb") as f:
        plistlib.dump(build(), f, fmt=plistlib.FMT_BINARY)
