#!/usr/bin/env python3
"""Build the unsigned MeemLoad shortcut. Usage: python3 build.py OUTPUT"""
import plistlib
import sys
import uuid

ACTIONS = []
FMT = {
    "mp4": '-f "b[ext=mp4]/b"',
    "m4a": '-f "ba[ext=m4a]"',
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


def condition(value, code):
    group = str(uuid.uuid4()).upper()
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=0, WFCondition=code,
        WFInput={"Type": "Variable", "Variable": attach(value)})
    return group


def alert(title, message):
    add("alert", WFAlertActionTitle=title, WFAlertActionMessage=message, WFAlertActionCancelButtonShown=False)


def download(b64, ext):
    name = "meemload." + ext
    add("AsheKube.app.a-Shell.ExecuteCommandIntent", ShowWhenRun=False, keepGoing=True, openWindow="open", command=[text(
        "rm -f meemload.mp4 meemload.m4a meemload.txt\n"
        "python3 -m pip install --upgrade --no-deps yt-dlp\n"
        "python3 -c \"import base64;open('meemload.txt','w').write(base64.b64decode('", out(b64, "Base64 Encoded"),
        "').decode())\"\n"
        "python3 -m yt_dlp --no-playlist " + FMT[ext] + " -o " + name + " -a meemload.txt\n"
        "open shortcuts://")])
    add("waittoreturn")
    # copyFile: iOS 27.2 stops the shortcut without it (holzschu/a-shell issue 1138)
    got = out(add("AsheKube.app.a-Shell.GetFileIntent", ShowWhenRun=False, fileName=name, errorIfNotFound=False, copyFile=True), "File")
    group = condition(got, 100)
    if ext == "mp4":
        add("savetocameraroll", WFInput=attach(got))
        done = "تم حفظ الفيديو في الصور | Saved to Photos"
    else:
        add("documentpicker.save", WFInput=attach(got), WFAskWhereToSave=True)
        done = "تم حفظ الصوت | Audio saved"
    add("notification", WFNotificationActionTitle="MeemLoad", WFNotificationActionBody=done)
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=1)
    alert("ميم لود | MeemLoad", "لم يكتمل التحميل. افتح a-Shell لترى السبب.\nThe download did not finish. Open a-Shell to see why.")
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)


def build():
    links = out(add("detect.link", WFInput=attach({"Type": "ExtensionInput"})), "URLs")
    group = condition(links, 101)
    alert("ميم لود | MeemLoad", "انسخ رابط الفيديو أولًا، ثم شغّل الاختصار.\nCopy a video link first, then run the shortcut.")
    add("exit")
    add("conditional", GroupingIdentifier=group, WFControlFlowMode=2)
    first = out(add("getitemfromlist", WFInput=attach(links), WFItemSpecifier="First Item"), "Item from List")
    plain = out(add("gettext", WFTextActionText=text(first)), "Text")
    b64 = add("base64encode", WFInput=attach(plain), WFBase64LineBreakMode="None")
    menu = str(uuid.uuid4()).upper()
    items = {"فيديو | Video": "mp4", "صوت | Audio": "m4a"}
    add("choosefrommenu", GroupingIdentifier=menu, WFControlFlowMode=0, WFMenuPrompt="ميم لود | MeemLoad", WFMenuItems=list(items))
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
        "WFWorkflowInputContentItemClasses": ["WFURLContentItem", "WFStringContentItem", "WFSafariWebPageContentItem"],
        "WFWorkflowOutputContentItemClasses": [],
        "WFWorkflowHasShortcutInputVariables": True,
        "WFWorkflowNoInputBehavior": {"Name": "WFWorkflowNoInputBehaviorGetClipboard", "Parameters": {}},
        "WFWorkflowImportQuestions": [],
        "WFQuickActionSurfaces": [],
    }


if __name__ == "__main__":
    with open(sys.argv[1], "wb") as f:
        plistlib.dump(build(), f, fmt=plistlib.FMT_BINARY)
