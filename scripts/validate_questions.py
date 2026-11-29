#!/usr/bin/env python3
"""Validate Porkmas question banks (counts, schema, integer fields)."""

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any

MIN_COUNT = 40

# Obvious combinatorial / surreal-generator junk — must never appear in copy.
ARTIFACT_PHRASES = (
    "underpants",
    "bacon votes",
    "bacon vote",
    "leap ham",
    "parallel barn",
    "surreal swine fact",
    "cosmic pig",
    "pigs insist math",
    "until bacon",
    "nine seconds flat",
    "only on leap",
    "variant ",
    "spare universe",
)

# If the same junk phrase appears in many questions, the bank was templated.
FILLER_WATCHLIST = (
    "weird but true:",
    "in a parallel",
    "squeal bulletin",
    "oink yes!",
)
KIDS_MAX_QUESTION_CHARS = 72
CATEGORIES = {
    "Pig Facts",
    "Pork Pies & Food",
    "Famous Pigs",
    "Pig Puns",
    "Christmas Pigs",
    "Down on the Farm",
}
TYPES = {"multiple_choice", "true_false", "guess_number", "picture"}
TIERS = ("kids", "family", "adults")
CONTENT_DIR = Path(__file__).resolve().parent.parent / "content" / "questions"


def validate_mc_picture(q: dict[str, Any], tier: str, qtype: str, errors: list[str]) -> None:
    opts = q.get("options")
    if not isinstance(opts, list) or not all(isinstance(o, str) for o in opts):
        errors.append(f"{qtype} requires options list of strings")
        return
    if tier == "kids":
        if len(opts) < 2 or len(opts) > 3:
            errors.append("kids questions require 2-3 options")
    elif len(opts) != 4:
        errors.append(f"{qtype} requires exactly 4 options for {tier}")

    if "correctIndex" not in q or not isinstance(q["correctIndex"], int):
        errors.append(f"{qtype} requires correctIndex int")
    elif opts and not (0 <= q["correctIndex"] < len(opts)):
        errors.append("correctIndex out of range for options")


def validate_question(q: dict[str, Any], tier: str, seen_ids: set[str]) -> list[str]:
    errors: list[str] = []
    qid = q.get("id")
    if not isinstance(qid, str) or not qid:
        errors.append("missing or invalid id")
    elif qid in seen_ids:
        errors.append(f"duplicate id: {qid}")
    else:
        seen_ids.add(qid)
        if not qid.startswith(f"{tier}-"):
            errors.append(f"id {qid} should start with {tier}-")

    for field in ("category", "type", "question", "difficulty"):
        if field not in q:
            errors.append(f"missing field: {field}")

    cat = q.get("category")
    if cat not in CATEGORIES:
        errors.append(f"invalid category: {cat}")

    qtype = q.get("type")
    if qtype not in TYPES:
        errors.append(f"invalid type: {qtype}")

    question = q.get("question")
    if not isinstance(question, str) or not question.strip():
        errors.append("question must be non-empty string")
    elif tier == "kids" and len(question) > KIDS_MAX_QUESTION_CHARS:
        errors.append(f"kids question longer than {KIDS_MAX_QUESTION_CHARS} chars")

    diff = q.get("difficulty")
    if not isinstance(diff, int) or diff < 1 or diff > 5:
        errors.append(f"difficulty must be int 1-5, got {diff}")
    elif tier == "kids" and diff != 1:
        errors.append("kids difficulty must be 1")

    if tier == "kids" and qtype == "guess_number":
        errors.append("kids tier must not use guess_number")

    if qtype == "multiple_choice":
        validate_mc_picture(q, tier, "multiple_choice", errors)

    elif qtype == "true_false":
        if not isinstance(q.get("correctBool"), bool):
            errors.append("true_false requires correctBool bool")
        if tier == "kids" and qtype == "true_false":
            pass  # allowed (two choices)

    elif qtype == "guess_number":
        if not isinstance(q.get("correctNumber"), (int, float)):
            errors.append("guess_number requires correctNumber")
        tol = q.get("numberTolerance")
        if tol is not None and not isinstance(tol, (int, float)):
            errors.append("numberTolerance must be number")

    elif qtype == "picture":
        if not isinstance(q.get("pictureEmoji"), str) or not q["pictureEmoji"]:
            errors.append("picture requires pictureEmoji string")
        if q.get("options"):
            validate_mc_picture(q, tier, "picture", errors)

    if "funFact" in q and q["funFact"] is not None and not isinstance(q["funFact"], str):
        errors.append("funFact must be string or omitted")

    return errors


def validate_file(path: Path, tier: str) -> tuple[bool, int, list[str]]:
    if not path.exists():
        return False, 0, [f"file not found: {path}"]
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as e:
        return False, 0, [f"invalid JSON: {e}"]

    if not isinstance(data, list):
        return False, 0, ["root must be a JSON array"]

    seen_ids: set[str] = set()
    all_errors: list[str] = []
    for i, q in enumerate(data):
        if not isinstance(q, dict):
            all_errors.append(f"[{i}] entry is not an object")
            continue
        errs = validate_question(q, tier, seen_ids)
        for e in errs:
            all_errors.append(f"[{q.get('id', i)}] {e}")

    count = len(data)
    if count < MIN_COUNT:
        all_errors.append(f"count {count} < minimum {MIN_COUNT}")

    questions = [q.get("question", "") for q in data if isinstance(q, dict)]
    if len(questions) != len(set(questions)):
        all_errors.append("duplicate question text found in file")

    all_errors.extend(check_template_artifacts(data, tier))

    return len(all_errors) == 0, count, all_errors


def collect_text_fields(q: dict[str, Any]) -> list[str]:
    texts = [q.get("question", "")]
    if isinstance(q.get("funFact"), str):
        texts.append(q["funFact"])
    for opt in q.get("options") or []:
        if isinstance(opt, str):
            texts.append(opt)
    return [t for t in texts if isinstance(t, str) and t.strip()]


def check_template_artifacts(data: list[dict[str, Any]], tier: str) -> list[str]:
    errors: list[str] = []
    filler_hits: dict[str, int] = {p: 0 for p in FILLER_WATCHLIST}
    for q in data:
        if not isinstance(q, dict):
            continue
        qid = q.get("id", "?")
        blob = " ".join(collect_text_fields(q)).lower()
        for phrase in ARTIFACT_PHRASES:
            if phrase in blob:
                errors.append(f"[{qid}] template artifact phrase: {phrase!r}")
        for phrase in FILLER_WATCHLIST:
            if phrase in blob:
                filler_hits[phrase] += 1
    for phrase, hits in filler_hits.items():
        if hits >= 3:
            errors.append(f"[{tier}] filler phrase {phrase!r} repeated {hits} times")
    return errors


def main() -> int:
    ok = True
    counts: dict[str, int] = {}
    for tier in TIERS:
        path = CONTENT_DIR / f"{tier}.json"
        valid, count, errors = validate_file(path, tier)
        counts[tier] = count
        print(f"=== {tier}.json ===")
        print(f"  count: {count}")
        if errors:
            ok = False
            for e in errors[:50]:
                print(f"  ERROR: {e}")
            if len(errors) > 50:
                print(f"  ... and {len(errors) - 50} more errors")
        else:
            print("  OK")

    print("\nSummary:")
    for tier in TIERS:
        print(f"  {tier}: {counts.get(tier, 0)} questions")

    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())