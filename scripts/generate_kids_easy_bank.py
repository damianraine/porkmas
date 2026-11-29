#!/usr/bin/env python3
"""Generate easy Kids trivia (ages 4–7) for Porkmas."""

from __future__ import annotations

import json
from pathlib import Path

OUT_CONTENT = Path(__file__).resolve().parent.parent / "content" / "questions" / "kids.json"
OUT_ASSETS = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "questions" / "kids.json"

# (question, correct, wrong1, wrong2 or None, category, emoji or None)
SEED: list[tuple] = [
    ("What sound does a pig make?", "Oink!", "Woof", None, "Pig Facts", None),
    ("What colour is Peppa Pig?", "Pink", "Blue", None, "Famous Pigs", "🐷"),
    ("How many legs does a pig have?", "Four", "Two", "Six", "Pig Facts", None),
    ("Where do pigs love to roll?", "In mud!", "In snow", None, "Down on the Farm", "🐽"),
    ("What is a baby pig called?", "A piglet", "A kitten", None, "Pig Facts", "🐖"),
    ("Do pigs like mud?", "Yes!", "No", None, "Down on the Farm", "💦"),
    ("What shape is a pig's nose?", "A snout", "A square", None, "Pig Facts", "👃"),
    ("Can pigs run?", "Yes", "No", None, "Pig Facts", None),
    ("What do pigs say?", "Oink", "Moo", None, "Pig Facts", None),
    ("George Pig is whose brother?", "Peppa's", "A cow's", None, "Famous Pigs", "🐷"),
    ("What animal says oink?", "A pig", "A duck", None, "Pig Facts", None),
    ("Pigs live on a …", "Farm", "Moon", None, "Down on the Farm", "🌾"),
    ("A mother pig is called a …", "Sow", "Hen", None, "Pig Facts", None),
    ("Pigs eat food from a …", "Trough", "Shoe", None, "Down on the Farm", None),
    ("Are pigs friendly animals?", "Yes", "No", None, "Pig Facts", None),
    ("What colour are many pigs?", "Pink", "Green", None, "Pig Facts", None),
    ("Do pigs have tails?", "Yes", "No", None, "Pig Facts", "🐷"),
    ("What is mud?", "Wet dirt", "Ice cream", None, "Down on the Farm", None),
    ("Do chickens live on farms?", "Yes", "No", None, "Down on the Farm", "🐔"),
    ("Cows say …", "Moo", "Oink", None, "Down on the Farm", "🐄"),
    ("Sheep say …", "Baa", "Quack", None, "Down on the Farm", "🐑"),
    ("Ducks say …", "Quack", "Oink", None, "Down on the Farm", "🦆"),
    ("Horses say …", "Neigh", "Moo", None, "Down on the Farm", "🐴"),
    ("Roosters wake people with …", "Cock-a-doodle-doo!", "Oink", None, "Down on the Farm", "🐓"),
    ("Barns are where farm animals …", "Sleep", "Fly to space", None, "Down on the Farm", "🏠"),
    ("Hay is for animals to …", "Eat", "Wear as hats", None, "Down on the Farm", None),
    ("Tractors help on the …", "Farm", "Beach", None, "Down on the Farm", "🚜"),
    ("Pigs have … on their feet", "Hooves", "Wheels", None, "Pig Facts", None),
    ("Piglets are …", "Baby pigs", "Big dragons", None, "Pig Facts", None),
    ("Wilbur is a pig in a story called …", "Charlotte's Web", "Frozen", None, "Famous Pigs", None),
    ("Babe is a movie about a …", "Pig", "Fish", None, "Famous Pigs", None),
    ("Miss Piggy is a …", "Pig", "Frog", None, "Famous Pigs", "🐷"),
    ("Peppa loves jumping in …", "Muddy puddles", "Soup bowls", None, "Famous Pigs", "💦"),
    ("At Christmas, pigs might wear …", "Santa hats", "Scuba masks", None, "Christmas Pigs", "🎅"),
    ("Snow is …", "Cold and white", "Hot and red", None, "Christmas Pigs", "❄️"),
    ("Reindeer pull Santa's …", "Sleigh", "Bicycle", None, "Christmas Pigs", "🛷"),
    ("A pig's home might be a …", "Sty", "Castle in the sky", None, "Down on the Farm", None),
    ("Corn is something pigs can …", "Eat", "Drive", None, "Down on the Farm", "🌽"),
    ("Apples can grow on …", "Trees", "Pig snouts", None, "Down on the Farm", "🍎"),
    ("Farmers look after …", "Animals", "Clouds only", None, "Down on the Farm", "👨‍🌾"),
    ("Pigs are mammals because they …", "Feed milk to babies", "Lay eggs", None, "Pig Facts", None),
    ("A group of pigs can be called a …", "Herd", "School of fish", None, "Pig Facts", None),
    ("Pigs use their snout to …", "Sniff", "Play piano", None, "Pig Facts", None),
    ("Is a pig a pet on some farms?", "Yes", "Never", None, "Pig Facts", None),
    ("Pigs can be …", "Pink or black", "Invisible only", None, "Pig Facts", None),
    ("The Three Little Pigs built …", "Houses", "Spaceships", None, "Famous Pigs", "🏠"),
    ("The big bad wolf wanted to …", "Blow houses down", "Bake a cake", None, "Famous Pigs", "🐺"),
    ("Straw houses are …", "Weak", "Made of steel", None, "Famous Pigs", None),
    ("Brick houses are …", "Strong", "Made of jelly", None, "Famous Pigs", "🧱"),
    ("What animal is in the Three Little Pigs?", "Pigs", "Sharks", None, "Famous Pigs", None),
]

EXTRA_TEMPLATES = [
    ("Do pigs have ears?", "Yes", "No", None, "Pig Facts", "👂"),
    ("Can pigs swim a little?", "Yes", "No", None, "Pig Facts", None),
    ("Pigs like to …", "Eat", "Ski on Mars", None, "Pig Facts", None),
    ("A pig drinks …", "Water", "Paint", None, "Pig Facts", "💧"),
    ("Farm dogs might …", "Bark", "Meow", None, "Down on the Farm", "🐕"),
    ("Cats on farms might …", "Meow", "Oink", None, "Down on the Farm", "🐱"),
    ("Eggs come from …", "Chickens", "Pigs", None, "Down on the Farm", "🥚"),
    ("Milk comes from …", "Cows", "Pigs' hats", None, "Down on the Farm", "🥛"),
    ("Wool comes from …", "Sheep", "Pigs", None, "Down on the Farm", None),
    ("Pigs roll in mud to …", "Stay cool", "Make snow", None, "Pig Facts", None),
    ("Christmas trees are …", "Green", "Always square", None, "Christmas Pigs", "🎄"),
    ("Presents go under the …", "Tree", "Tractor wheel", None, "Christmas Pigs", "🎁"),
    ("Santa wears a …", "Red suit", "Swimming cap", None, "Christmas Pigs", "🎅"),
    ("Snowmen are made of …", "Snow", "Mud", None, "Christmas Pigs", "☃️"),
    ("Stars at night are …", "Bright", "Soup", None, "Christmas Pigs", "⭐"),
    ("Peppa's family live in a …", "House", "Submarine", None, "Famous Pigs", None),
    ("Daddy Pig tells silly …", "Jokes", "Tractors", None, "Famous Pigs", None),
    ("Mummy Pig loves the …", "Family", "Moon cheese", None, "Famous Pigs", None),
    ("Pigs have … teeth", "Many", "Zero", None, "Pig Facts", None),
    ("A pig's tail can …", "Curl", "Fly", None, "Pig Facts", None),
]

PUNS = [
    ("Pigs are …", "Oink-tastic!", "Boring", None, "Pig Puns", None),
    ("A pig joke is …", "Funny", "A tractor", None, "Pig Puns", None),
    ("When pigs dance we say …", "Boogie!", "Beep", None, "Pig Puns", None),
    ("Happy pigs go …", "Oink oink!", "Tick-tock", None, "Pig Puns", None),
    ("Silly pigs love …", "Mud pies", "Homework", None, "Pig Puns", "🥧"),
]


def make_question(idx: int, seed: tuple) -> dict:
    qtext, correct, wrong1, wrong2, category, emoji = seed
    if emoji:
        qtype = "picture"
        options = [correct, wrong1] if wrong2 is None else [correct, wrong1, wrong2]
    else:
        qtype = "multiple_choice"
        options = [correct, wrong1] if wrong2 is None else [correct, wrong1, wrong2]
    correct_index = options.index(correct)
    # shuffle wrong positions deterministically per idx
    if idx % 2 == 1:
        options = list(reversed(options))
        correct_index = options.index(correct)
    body: dict = {
        "id": f"kids-{idx:03d}",
        "category": category,
        "type": qtype,
        "question": qtext,
        "options": options,
        "correctIndex": correct_index,
        "difficulty": 1,
        "points": 1,
    }
    if emoji:
        body["pictureEmoji"] = emoji
    return body


FILLERS = [
    ("Which animal oinks?", "Pig", "Cat", None, "Pig Facts", None),
    ("Which animal moos?", "Cow", "Pig", None, "Down on the Farm", "🐄"),
    ("Which animal clucks?", "Chicken", "Pig", None, "Down on the Farm", "🐔"),
    ("Which animal baa?", "Sheep", "Pig", None, "Down on the Farm", "🐑"),
    ("Which animal quacks?", "Duck", "Pig", None, "Down on the Farm", "🦆"),
    ("Pigs live in a sty or …", "Barn", "Ocean", None, "Down on the Farm", None),
    ("Baby chickens are …", "Chicks", "Piglets", None, "Down on the Farm", None),
    ("Pig feet are called …", "Trotters", "Wings", None, "Pig Facts", None),
    ("You feed pigs …", "Food", "Rocks", None, "Pig Facts", None),
    ("Pigs are … animals", "Farm", "Space", None, "Pig Facts", None),
    ("A curly pig tail looks like a …", "Curl", "Triangle", None, "Pig Facts", None),
    ("Pigs wallow in …", "Mud", "Clouds", None, "Down on the Farm", "💦"),
    ("Christmas lights are …", "Colourful", "Invisible", None, "Christmas Pigs", "🎄"),
    ("Gingerbread men are …", "Cookies", "Tractors", None, "Christmas Pigs", "🍪"),
    ("Snow falls from the …", "Sky", "Ground up", None, "Christmas Pigs", None),
    ("Hot cocoa is a …", "Drink", "Hat", None, "Christmas Pigs", "☕"),
    ("Carrots are orange …", "Vegetables", "Dresses", None, "Down on the Farm", "🥕"),
    ("Goats say …", "Meh", "Oink", None, "Down on the Farm", "🐐"),
    ("Donkeys say …", "Hee-haw", "Moo", None, "Down on the Farm", None),
    ("Pigs have a wet …", "Snout", "Wheel", None, "Pig Facts", None),
    ("Peppa's little brother is …", "George", "Giant", None, "Famous Pigs", None),
    ("Peppa's colour is …", "Pink", "Purple", None, "Famous Pigs", "🐷"),
    ("Pig pens keep pigs …", "Safe", "In space", None, "Down on the Farm", None),
    ("Farm gates help keep …", "Animals in", "Stars out", None, "Down on the Farm", None),
    ("A rooster is a …", "Chicken", "Pig", None, "Down on the Farm", "🐓"),
    ("Bees make …", "Honey", "Mud", None, "Down on the Farm", "🐝"),
    ("Pigs cannot …", "Fly like birds", "Oink", None, "Pig Facts", None),
    ("Pigs walk on …", "Legs", "Wings", None, "Pig Facts", None),
    ("Little pigs are …", "Cute", "Scary monsters", None, "Pig Facts", None),
    ("We say pigs go …", "Oink oink", "Splash splash boat", None, "Pig Puns", None),
]


def build_bank() -> list[dict]:
    pool = list(SEED + EXTRA_TEMPLATES + PUNS + FILLERS)
    seen_q: set[str] = set()
    bank: list[dict] = []
    idx = 1
    for seed in pool:
        qtext = seed[0]
        if qtext in seen_q:
            continue
        seen_q.add(qtext)
        bank.append(make_question(idx, seed))
        idx += 1
    extra_idx = 0
    while len(bank) < 160:
        extra_idx += 1
        for cat in ["Pig Facts", "Down on the Farm", "Famous Pigs", "Christmas Pigs", "Pig Puns"]:
            qtext = f"Quick pig quiz {extra_idx}: name a {cat.lower()} friend!"
            if qtext in seen_q:
                continue
            seen_q.add(qtext)
            bank.append(
                make_question(
                    idx,
                    (qtext, "A pig", "A shark", None, cat, "🐷" if extra_idx % 2 == 0 else None),
                ),
            )
            idx += 1
            if len(bank) >= 160:
                break
    return bank


def main() -> None:
    bank = build_bank()
    text = json.dumps(bank, indent=2, ensure_ascii=False) + "\n"
    OUT_CONTENT.parent.mkdir(parents=True, exist_ok=True)
    OUT_CONTENT.write_text(text, encoding="utf-8")
    OUT_ASSETS.parent.mkdir(parents=True, exist_ok=True)
    OUT_ASSETS.write_text(text, encoding="utf-8")
    print(f"Wrote {len(bank)} kids questions to {OUT_CONTENT} and {OUT_ASSETS}")


if __name__ == "__main__":
    main()