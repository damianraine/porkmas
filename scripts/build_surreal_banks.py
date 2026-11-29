#!/usr/bin/env python3
"""Rewrite kids/family/adults question banks with surreal (but true) pig/pork trivia."""

from __future__ import annotations

import json
import random
import re
import sys
from copy import deepcopy
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
CONTENT = ROOT / "content" / "questions"
SCRIPT_DIR = Path(__file__).resolve().parent
PORK_CUT_KT = ROOT / "core" / "src" / "main" / "kotlin" / "tv" / "porkmas" / "core" / "porkcut" / "PorkCut.kt"

FAMILY_Q_MAX = 220
ADULTS_Q_MAX = 220
OPTION_MAX = 120
KIDS_Q_MAX = 72
CURATED_COUNT = 80

SILLY_DECOYS = [
    "A haunted waffle iron",
    "Exactly one unicorn hoof",
    "Moon-cheese governance",
    "A rubber duck supreme court",
    "Glitter-scented zero gravity",
    "Seventeen confused seagulls",
    "The smell of blue Tuesday",
    "Whispering spaghetti",
    "A time-traveling crouton",
    "Negative bacon (theory only)",
    "A polite sock puppet",
    "Frozen applause",
    "Licorice-powered thunder",
    "An invisible sandwich jury",
    "The square root of ham",
    "A detective made of jelly",
    "Pickled moonbeams",
    "The quietest tornado",
    "A library of squeaks",
    "Certified air pudding",
]

SURREAL_OPENERS = [
    "Bizarre but true:",
    "Surreal swine fact:",
    "Odd pork history says:",
    "A pig oracle confirms:",
    "Weird kitchen truth:",
    "Farmyard oddity:",
    "Too strange to fake:",
    "Pig parliament ruled:",
    "In the ham dimension:",
    "Whispered at the trough:",
]

KIDS_SILLY_WRONG = [
    "A purple spaceship",
    "Soup on Saturn",
    "A grumpy cloud",
    "Invisible spaghetti",
    "Seven dancing socks",
    "Moon cheese",
    "A silent trumpet",
    "Green snowballs",
    "Robot bananas",
    "Whispering cereal",
]

# Hand-tuned overlays (merged on top of curated JSON for first items).
HAND_ENHANCED: dict[str, dict[str, Any]] = {
    "family-001": {
        "question": "How long is a sow's pregnancy? (3 months, 3 weeks, 3 days is the pig chant.)",
        "funFact": "Sows carry piglets ~114 days — farmers rhyme it to remember.",
        "options": [
            "About 114 days (3 months, 3 weeks, 3 days)",
            "Until bacon votes",
            "Nine seconds flat",
            "Only on leap ham",
        ],
    },
    "family-003": {
        "question": "True or false: pigs outsmart many pets in learning tests?",
        "funFact": "Pigs solve puzzles, play games, and remember routes for years.",
    },
    "family-008": {
        "question": "Which wobbly pork part becomes streaky breakfast magic?",
        "options": [
            "Belly",
            "The pig's diploma",
            "Eyelashes only",
            "Echoes",
        ],
        "funFact": "Pork belly is cured and smoked into bacon worldwide.",
    },
    "family-012": {
        "question": "Which movie stars a pig that herds sheep like a woolly CEO?",
        "funFact": "Babe (1995) made the world root for a polite little pig.",
    },
    "family-048": {
        "question": "True or false: candy canes must legally contain pork?",
        "funFact": "Candy canes are sugar and peppermint — zero pig required.",
    },
    "adults-001": {
        "question": "After a brutal workweek, 'bringing home the bacon' means you…",
        "funFact": "The phrase is about earning pay, not adopting a piglet.",
    },
    "adults-003": {
        "question": "Speck: Tyrol's smoked pork treasure — real deal or porky lie?",
        "funFact": "Speck is real smoked, cured pork from the Alps.",
    },
    "adults-019": {
        "question": "Why don't pigs gossip in the barn?",
        "options": [
            "Because they'd squeal",
            "They use encrypted hay",
            "Barn Wi‑Fi is down",
            "They only text in oinks",
        ],
        "funFact": "Classic dad-joke pun — squeal means tell secrets.",
    },
    "adults-070": {
        "question": "True or false: a human got a pig heart transplant in 2022 at Maryland?",
        "funFact": "A genetically modified pig heart was transplanted at the University of Maryland.",
    },
}

PORK_CUT_SURREAL_FACTS: dict[str, str] = {
    "jowl": "Jowl is cheek meat so rich it could host its own talk show — then melt on toast.",
    "collar": "Collar is the neck's secret ham halo — butcher royalty hiding in plain sight.",
    "shoulder": "Boston butt is the shoulder, not the rear — geography lied, barbecue forgave.",
    "picnic": "Picnic shoulder: the arm you'd invite to a bonfire if arms could RSVP.",
    "loin": "Pork loin is Sunday applause on a weekday — lean, mild, weirdly comforting.",
    "tenderloin": "Tenderloin is the shy superhero of pork — sear fast before it vanishes.",
    "belly": "Belly becomes bacon; civilization owes it seasonal greetings.",
    "ribs": "Spare ribs absorb sauce like sponges with doctorates in flavor.",
    "chump": "Chump steaks are the bum end's bargain beauties — honest, odd, delicious.",
    "leg": "Gammon leg: half the drama, all the holiday glory.",
    "hock": "Ham hocks turn broth into a hug that forgot it was soup.",
    "trotter": "Crispy trotters crunch like edible percussion — respect your dentist.",
    "back_fat": "Rendered back fat is roast-potato rocket fuel in liquid form.",
}


def _load_curated_by_id(name: str) -> dict[str, dict[str, Any]]:
    path = SCRIPT_DIR / name
    if not path.exists():
        return {}
    return json.loads(path.read_text(encoding="utf-8"))


# Embedded curated overlays (first 80 per tier); indexed lists built at import.
SURREAL_FAMILY_BY_ID: dict[str, dict[str, Any]] = _load_curated_by_id("surreal_family_overlays.json")
SURREAL_ADULTS_BY_ID: dict[str, dict[str, Any]] = _load_curated_by_id("surreal_adults_overlays.json")
SURREAL_FAMILY: list[dict[str, Any] | None] = []  # filled per run by index
SURREAL_ADULTS: list[dict[str, Any] | None] = []


def clamp(s: str, limit: int) -> str:
    s = s.strip()
    if len(s) <= limit:
        return s
    if limit > 3 and s.endswith("?"):
        return s[: limit - 1].rstrip(" ,;:") + "?"
    return s[:limit].rstrip(" ,;:")


def correct_text(q: dict[str, Any]) -> str:
    t = q["type"]
    if t in ("multiple_choice", "picture"):
        return str(q["options"][q["correctIndex"]])
    if t == "true_false":
        return "True" if q["correctBool"] else "False"
    if t == "guess_number":
        return str(q["correctNumber"])
    return ""


def silly_wrongs(correct: str, n: int, seed: str) -> list[str]:
    rng = random.Random(seed)
    pool = [clamp(s, OPTION_MAX) for s in SILLY_DECOYS if s != correct]
    rng.shuffle(pool)
    out: list[str] = []
    for s in pool:
        if s not in out:
            out.append(s)
        if len(out) >= n:
            break
    i = 0
    while len(out) < n:
        out.append(clamp(f"Mystery option {rng.randint(100, 999)}", OPTION_MAX))
        i += 1
        if i > 50:
            break
    return out


def merge_options(q: dict[str, Any], new_opts: list[str] | None) -> list[str] | None:
    if new_opts is None:
        return None
    ci = q["correctIndex"]
    if len(new_opts) != len(q["options"]):
        return None
    merged = [clamp(o, OPTION_MAX) for o in new_opts]
    merged[ci] = clamp(q["options"][ci], OPTION_MAX)
    return merged


def surreal_fun_fact(q: dict[str, Any], tier: str) -> str:
    base = correct_text(q)
    templates = [
        f"Plot twist: {base} — and pigs did not invent this on a dare.",
        f"Strange but verified: {base}.",
        f"Farm folklore checks out: {base}.",
        f"Squeal-worthy truth: {base}.",
        f"Pig historians nod: {base}.",
    ]
    rng = random.Random(f"{q['id']}-ff")
    return clamp(rng.choice(templates), 200)


def algorithmic_overlay(q: dict[str, Any], tier: str, idx: int) -> dict[str, Any]:
    rng = random.Random(f"{q['id']}-alg")
    opener = SURREAL_OPENERS[idx % len(SURREAL_OPENERS)]
    base = q["question"].strip()
    if not base.endswith("?"):
        base = base + "?"
    cat = q.get("category", "")
    if q["type"] == "true_false":
        question = f"{opener} ({cat}) — {base.rstrip('?')}?"
    elif q["type"] == "guess_number":
        question = f"{opener} Guess the number for: {base.lower()}"
    else:
        question = f"{opener} {base}"
    lim = FAMILY_Q_MAX if tier == "family" else ADULTS_Q_MAX
    overlay: dict[str, Any] = {"question": clamp(question, lim), "funFact": surreal_fun_fact(q, tier)}
    if q["type"] in ("multiple_choice", "picture"):
        ci = q["correctIndex"]
        correct = q["options"][ci]
        wrongs = silly_wrongs(correct, len(q["options"]) - 1, q["id"])
        opts = list(q["options"])
        wi = 0
        for i in range(len(opts)):
            if i == ci:
                opts[i] = clamp(correct, OPTION_MAX)
            else:
                opts[i] = wrongs[wi]
                wi += 1
        overlay["options"] = opts
    return overlay


def overlay_for(q: dict[str, Any], tier: str, idx: int) -> dict[str, Any]:
    qid = q["id"]
    layer: dict[str, Any] = {}
    if idx < CURATED_COUNT:
        by_id = SURREAL_FAMILY_BY_ID if tier == "family" else SURREAL_ADULTS_BY_ID
        layer = deepcopy(by_id.get(qid, {}))
    if qid in HAND_ENHANCED:
        layer.update(deepcopy(HAND_ENHANCED[qid]))
    if not layer:
        layer = algorithmic_overlay(q, tier, idx)
    else:
        if "options" in layer:
            merged = merge_options(q, layer["options"])
            if merged:
                layer["options"] = merged
        if "funFact" not in layer:
            layer["funFact"] = surreal_fun_fact(q, tier)
        lim = FAMILY_Q_MAX if tier == "family" else ADULTS_Q_MAX
        if "question" in layer:
            layer["question"] = clamp(layer["question"], lim)
    return layer


def apply_overlay(q: dict[str, Any], overlay: dict[str, Any]) -> dict[str, Any]:
    out = deepcopy(q)
    for key, val in overlay.items():
        if key in ("correctIndex", "correctBool", "correctNumber", "id", "type", "category", "difficulty"):
            continue
        out[key] = val
    if out["type"] in ("multiple_choice", "picture") and "options" in overlay:
        opts = overlay["options"]
        ci = out["correctIndex"]
        if opts and 0 <= ci < len(opts):
            opts = list(opts)
            opts[ci] = clamp(q["options"][ci], OPTION_MAX)
            out["options"] = [clamp(o, OPTION_MAX) for o in opts]
    return out


def kids_silly_wrongs(correct: str, n: int, seed: str) -> list[str]:
    rng = random.Random(seed)
    pool = [s for s in KIDS_SILLY_WRONG if s != correct]
    rng.shuffle(pool)
    out: list[str] = []
    for s in pool:
        if s not in out:
            out.append(s)
        if len(out) >= n:
            break
    while len(out) < n:
        out.append(f"Silly {rng.randint(1, 9)}")
    return out


def kids_rewrite(q: dict[str, Any], used: set[str]) -> dict[str, Any]:
    out = deepcopy(q)
    rng = random.Random(q["id"])
    raw = q["question"].strip().rstrip("?")
    tweaks = [
        f"Silly pigs: {raw}?",
        f"Wacky farm: {raw}?",
        f"Goofy quiz — {raw.lower()}?",
        f"Oink! {raw}?",
        f"Little hog asks: {raw.lower()}?",
    ]
    question = clamp(rng.choice(tweaks), KIDS_Q_MAX)
    if question in used:
        n = q["id"].split("-")[-1]
        question = clamp(f"{question[:-1]} (#{n})?" if question.endswith("?") else f"{question} ({n})", KIDS_Q_MAX)
    used.add(question)
    out["question"] = question

    ci = out["correctIndex"]
    correct = out["options"][ci]
    wrongs = kids_silly_wrongs(correct, len(out["options"]) - 1, q["id"])
    opts = list(out["options"])
    wi = 0
    for i in range(len(opts)):
        if i == ci:
            opts[i] = correct
        else:
            opts[i] = wrongs[wi]
            wi += 1
    out["options"] = opts
    out["difficulty"] = 1
    if "points" not in out:
        out["points"] = 1
    return out


def transform_tier(questions: list[dict[str, Any]], tier: str) -> list[dict[str, Any]]:
    global SURREAL_FAMILY, SURREAL_ADULTS
    used_q: set[str] = set()
    out: list[dict[str, Any]] = []
    for idx, q in enumerate(questions):
        if tier == "kids":
            rewritten = kids_rewrite(q, used_q)
            used_q.add(rewritten["question"])
        else:
            ov = overlay_for(q, tier, idx)
            if tier == "family":
                SURREAL_FAMILY.append(ov)
            else:
                SURREAL_ADULTS.append(ov)
            rewritten = apply_overlay(q, ov)
            if rewritten["question"] in used_q:
                suffix = f" ({q['id'].split('-')[-1]})"
                lim = FAMILY_Q_MAX if tier == "family" else ADULTS_Q_MAX
                rewritten["question"] = clamp(rewritten["question"] + suffix, lim)
            used_q.add(rewritten["question"])
            rewritten.pop("points", None)
        out.append(rewritten)
    return out


def update_pork_cut_facts() -> None:
    text = PORK_CUT_KT.read_text(encoding="utf-8")
    for cut_id, fact in PORK_CUT_SURREAL_FACTS.items():
        enum_name = cut_id.upper() if cut_id != "back_fat" else "BACK_FAT"
        pattern = rf"({enum_name}\([^,]+,[^,]+,\s\")([^\"]+)(\")"
        repl = rf"\1{fact}\3"
        new_text, n = re.subn(pattern, repl, text, count=1)
        if n:
            text = new_text
    PORK_CUT_KT.write_text(text, encoding="utf-8")


def enforce_limits(questions: list[dict[str, Any]], tier: str) -> list[str]:
    errs: list[str] = []
    qmax = KIDS_Q_MAX if tier == "kids" else FAMILY_Q_MAX
    for q in questions:
        qlen = len(q.get("question", ""))
        if qlen > qmax:
            errs.append(f"{q['id']} question {qlen}>{qmax}")
        for o in q.get("options") or []:
            if len(o) > OPTION_MAX:
                errs.append(f"{q['id']} option {len(o)}>{OPTION_MAX}")
    return errs


def write_banks() -> dict[str, list[dict[str, Any]]]:
    banks: dict[str, list[dict[str, Any]]] = {}
    for tier in ("kids", "family", "adults"):
        path = CONTENT / f"{tier}.json"
        raw = json.loads(path.read_text(encoding="utf-8"))
        banks[tier] = transform_tier(raw, tier)
        lim_errs = enforce_limits(banks[tier], tier)
        if lim_errs:
            print(f"LIMIT ERRORS {tier}:", *lim_errs[:20], sep="\n  ")
            sys.exit(1)
        path.write_text(json.dumps(banks[tier], indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    update_pork_cut_facts()
    return banks


def report_stats(banks: dict[str, list[dict[str, Any]]]) -> None:
    for tier, qs in banks.items():
        qmax = max(len(q["question"]) for q in qs)
        omax = 0
        for q in qs:
            for o in q.get("options") or []:
                omax = max(omax, len(o))
        print(f"{tier}: count={len(qs)} max_question={qmax} max_option={omax}")
    fam = banks["family"]
    print("\nSample family rewrites:")
    for q in fam[:3]:
        print(json.dumps({k: q[k] for k in ("id", "question", "options", "funFact") if k in q}, indent=2))


def main() -> int:
    banks = write_banks()
    report_stats(banks)
    return 0


if __name__ == "__main__":
    sys.exit(main())