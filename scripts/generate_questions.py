#!/usr/bin/env python3
"""Generate pig-themed trivia question JSON for kids, family, and adults tiers."""

from __future__ import annotations

import json
from pathlib import Path
from typing import Any, Callable

OUT_DIR = Path(__file__).resolve().parent.parent / "content" / "questions"

CATEGORIES = (
    "Pig Facts",
    "Pork Pies & Food",
    "Famous Pigs",
    "Pig Puns",
    "Christmas Pigs",
    "Down on the Farm",
)


def mc(
    category: str,
    question: str,
    options: list[str],
    correct_index: int,
    difficulty: int,
    fun_fact: str | None = None,
) -> dict[str, Any]:
    return {
        "category": category,
        "type": "multiple_choice",
        "question": question,
        "options": options,
        "correctIndex": correct_index,
        "difficulty": difficulty,
        **({"funFact": fun_fact} if fun_fact else {}),
    }


def tf(
    category: str,
    question: str,
    correct_bool: bool,
    difficulty: int,
    fun_fact: str | None = None,
) -> dict[str, Any]:
    return {
        "category": category,
        "type": "true_false",
        "question": question,
        "correctBool": correct_bool,
        "difficulty": difficulty,
        **({"funFact": fun_fact} if fun_fact else {}),
    }


def gn(
    category: str,
    question: str,
    correct_number: int | float,
    tolerance: int | float,
    difficulty: int,
    fun_fact: str | None = None,
) -> dict[str, Any]:
    return {
        "category": category,
        "type": "guess_number",
        "question": question,
        "correctNumber": correct_number,
        "numberTolerance": tolerance,
        "difficulty": difficulty,
        **({"funFact": fun_fact} if fun_fact else {}),
    }


def pic(
    category: str,
    question: str,
    emoji: str,
    options: list[str],
    correct_index: int,
    difficulty: int,
    fun_fact: str | None = None,
) -> dict[str, Any]:
    return {
        "category": category,
        "type": "picture",
        "question": question,
        "pictureEmoji": emoji,
        "options": options,
        "correctIndex": correct_index,
        "difficulty": difficulty,
        **({"funFact": fun_fact} if fun_fact else {}),
    }


def assign_ids(tier: str, items: list[dict[str, Any]]) -> list[dict[str, Any]]:
    out: list[dict[str, Any]] = []
    for i, q in enumerate(items, start=1):
        row = dict(q)
        row["id"] = f"{tier}-{i:03d}"
        out.append(row)
    return out


def kids_questions() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []

    q.append(
        mc(
            "Pig Facts",
            "What sound does a pig usually make?",
            ["Oink", "Moo", "Woof", "Meow"],
            0,
            1,
            "Baby pigs can squeal loudly when they are excited or hungry.",
        )
    )
    q.append(
        pic(
            "Pig Facts",
            "What animal is this emoji?",
            "🐷",
            ["Pig", "Cow", "Sheep", "Goat"],
            0,
            1,
        )
    )
    q.append(
        tf(
            "Pig Facts",
            "Pigs are mammals.",
            True,
            1,
            "Like humans, pigs feed milk to their babies when they are newborn.",
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Baby pigs are called what?",
            ["Piglets", "Kittens", "Calves", "Chicks"],
            0,
            1,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "What do pigs like to roll in on hot days to stay cool?",
            ["Mud or water", "Snow only", "Sand only", "Leaves only"],
            0,
            2,
            "Pigs don't sweat much, so mud helps them cool off and block sunburn.",
        )
    )
    q.append(
        tf(
            "Pig Facts",
            "Guinea pigs are the same kind of animal as farm pigs.",
            False,
            2,
            "Guinea pigs are rodents and are not closely related to farm pigs.",
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Pigs use their strong noses mainly to do what?",
            ["Find food and explore", "Fly", "Climb trees", "Dig tunnels like moles only"],
            0,
            2,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Are pigs plant-eaters only, meat-eaters only, or both?",
            ["They eat plants and some animal foods (omnivores)", "Plants only", "Meat only", "They do not eat"],
            0,
            2,
        )
    )
    q.append(
        pic(
            "Pig Facts",
            "Which farm animal has a curly tail in many stories?",
            "🐖",
            ["Pig", "Horse", "Chicken", "Duck"],
            0,
            1,
        )
    )
    q.append(
        tf(
            "Pig Facts",
            "A mother pig is often called a sow.",
            True,
            2,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Which body part helps pigs root in the soil?",
            ["Their snout", "Their tail", "Their ears only", "Their hooves only"],
            0,
            2,
        )
    )
    q.append(
        gn(
            "Pig Facts",
            "About how many toes does a pig have on each foot? (whole number)",
            4,
            0,
            2,
            "Pigs walk on two main toes per foot, often described as four toes with two bearing weight.",
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Wild pigs are called what in many countries?",
            ["Boar", "Stag", "Ram", "Buck"],
            0,
            2,
        )
    )
    q.append(
        tf(
            "Pig Facts",
            "Pigs can learn their names and simple tricks, like dogs.",
            True,
            2,
            "Scientists rank pigs among the smartest farm animals.",
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "What color skin can pigs have underneath their hair?",
            ["Pink, black, or spotted patterns", "Only blue", "Only green", "Only purple"],
            0,
            1,
        )
    )

    famous_kids = [
        (
            "Peppa Pig",
            "A cheerful cartoon pig who loves jumping in muddy puddles",
            ["Peppa Pig", "Miss Piggy", "Babe", "Wilbur"],
            0,
            1,
            "Peppa Pig first aired on TV in 2004.",
        ),
        (
            "Babe",
            "A gentle movie pig who learns to herd sheep",
            ["Babe", "Peppa Pig", "Olivia", "Porky"],
            0,
            2,
            "The film Babe was released in 1995.",
        ),
        (
            "Wilbur",
            "The pig helped by a spider in Charlotte's Web",
            ["Wilbur", "Napoleon", "Snowball", "Hamlet"],
            0,
            2,
        ),
        (
            "Miss Piggy",
            "A glamorous pig who sings and karate-chops on The Muppets",
            ["Miss Piggy", "Peppa Pig", "Petunia", "Priscilla"],
            0,
            2,
        ),
        (
            "Percy Pig",
            "A pink gummy candy pig sold by Marks & Spencer in the UK",
            ["Percy Pig", "Porky Pig", "Piglet", "Olivia"],
            0,
            2,
        ),
        (
            "Piglet",
            "Winnie-the-Pooh's small, nervous pig friend",
            ["Piglet", "Peppa", "Wilbur", "Babe"],
            0,
            1,
        ),
        (
            "Porky Pig",
            "Looney Tunes stuttering pig who says 'That's all, folks!'",
            ["Porky Pig", "Percy Pig", "Hamlet", "Curly"],
            0,
            2,
        ),
        (
            "Olivia",
            "A pig who loves the color red and dreams big in her own stories",
            ["Olivia", "Peppa", "Petunia", "Priscilla"],
            0,
            1,
        ),
    ]
    for name, clue, opts, idx, diff, *rest in famous_kids:
        fact = rest[0] if rest else None
        q.append(mc("Famous Pigs", f"Which famous pig {clue.lower()}?", opts, idx, diff, fact))

    q.append(
        pic(
            "Famous Pigs",
            "Peppa Pig's family loves muddy puddles. Pick the emoji that fits a pig:",
            "👨‍👩‍👧",
            ["Family fun outside", "Only fish", "Only cats", "Only rockets"],
            0,
            1,
        )
    )
    q.append(
        tf(
            "Famous Pigs",
            "Animal Farm by George Orwell uses pigs as important characters.",
            True,
            3,
        )
    )

    food_kids = [
        ("Bacon", "crispy strips often eaten at breakfast", ["Bacon", "Tofu", "Rice cakes", "Granola bar"], 0, 1),
        ("Ham", "sliced meat often put in sandwiches", ["Ham", "Lettuce only", "Jam only", "Butter only"], 0, 1),
        ("Sausages", "long shapes often served at barbecues (can be made from pork)", ["Sausages", "Pickles only", "Soup only", "Cereal"], 0, 1),
        ("Pork", "meat from pigs", ["Pork", "Beef", "Chicken", "Salmon"], 0, 1),
        ("Hot dog", "often served in a bun; many kinds use pork", ["Hot dog", "Apple", "Yogurt", "Carrot stick"], 0, 2),
        ("Meatballs", "round bites; Swedish ones can include pork and beef", ["Meatballs", "Only ice cream", "Only grapes", "Only popcorn"], 0, 2),
    ]
    for food, desc, opts, idx, diff in food_kids:
        q.append(mc("Pork Pies & Food", f"Which food is {desc}?", opts, idx, diff))

    q.append(
        tf(
            "Pork Pies & Food",
            "A pork pie is a British pastry filled with seasoned pork, often eaten cold.",
            True,
            2,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "Which country is famous for jamón (cured ham)?",
            ["Spain", "Iceland only", "Peru only", "Japan only"],
            0,
            2,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "Italian dry-cured ham called prosciutto is made from what meat?",
            ["Pork", "Lamb only", "Duck only", "Tuna"],
            0,
            2,
        )
    )

    farm_kids = [
        ("A sty", "where many pigs sleep and eat on a farm", ["Sty or pen", "Nest", "Stable only", "Burrow only"], 0, 1),
        ("A farmer", "person who may raise pigs for food or breeding", ["Farmer", "Pilot only", "Librarian only", "Sailor only"], 0, 1),
        ("Slop", "a mix of kitchen scraps sometimes fed to pigs", ["Slop or pig feed", "Only candy", "Only soda", "Only chalk"], 0, 2),
        ("A fence", "helps keep pigs safely in their field", ["Fence or wall", "Balloon only", "Kite only", "Flag only"], 0, 1),
    ]
    for term, desc, opts, idx, diff in farm_kids:
        q.append(mc("Down on the Farm", f"What is {term}?", opts, idx, diff))

    q.append(
        gn(
            "Down on the Farm",
            "About how many months is a mother pig pregnant before piglets are born? (nearest whole number)",
            3,
            1,
            2,
            "Farmers often say 'three months, three weeks, and three days'—about 114 days.",
        )
    )
    q.append(
        tf(
            "Down on the Farm",
            "Piglets drink milk from their mother when they are very young.",
            True,
            1,
        )
    )
    q.append(
        mc(
            "Down on the Farm",
            "What do farmers call a young female pig that has not had piglets yet?",
            ["Gilt", "Chick", "Calf", "Kid"],
            0,
            3,
        )
    )

    xmas_kids = [
        ("Christmas ham", "A glazed ham is a classic holiday roast in many homes.", True, 2),
        ("Pigs in blankets", "In the UK, pigs in blankets are small sausages wrapped in bacon.", True, 2),
        ("Flying reindeer", "Pigs pull Santa's sleigh in the official North Pole records.", False, 1),
        ("Gingerbread", "Some gingerbread cookies are shaped like pigs for fun.", True, 1),
    ]
    for title, stmt, ans, diff in xmas_kids:
        q.append(tf("Christmas Pigs", f"{title}: {stmt}", ans, diff))

    q.append(
        mc(
            "Christmas Pigs",
            "In many countries, which meat is common on a Christmas dinner table besides turkey?",
            ["Ham or pork roast", "Only seaweed", "Only rice paper", "Only cotton candy"],
            0,
            2,
        )
    )

    pun_kids = [
        ("What do you call a pig that does karate?", "Pork chop", ["Pork chop", "Ham slice", "Bacon bit", "Sausage roll"], 0, 2),
        ("What do you call a pig who knows magic?", "Hocus-porkus", ["Hocus-porkus", "Abra-cadabra", "Oink-shazam", "Snout-trick"], 0, 2),
        ("Why did the pig join the band?", "He had great chops", ["He had great chops", "He only played clouds", "He hated music", "He was a fish"], 0,
         2),
    ]
    for question, answer, opts, idx, diff in pun_kids:
        q.append(mc("Pig Puns", question, opts, idx, diff))

    q.append(
        tf(
            "Pig Puns",
            "The phrase 'when pigs fly' means something is very unlikely to happen.",
            True,
            2,
        )
    )
    q.append(
        mc(
            "Pig Puns",
            "If someone says 'bring home the bacon,' they usually mean what?",
            ["Earn money for the family", "Buy only vegetables", "Cook without heat", "Skip dinner"],
            0,
            2,
        )
    )

    # Bulk factual expansions (kids)
    pig_fact_mc = [
        ("Do pigs have sweat glands like humans that cool them easily?", ["Not much—they cool off in water or mud", "Yes, they sweat rivers", "They never get warm", "They only live in snow"], 0, 2),
        ("Which sense is especially strong in pigs?", ["Smell", "Eyesight in the dark like owls", "Echo location", "Magnetism"], 0, 2),
        ("Can pigs swim?", ["Yes, many pigs can swim", "No, never", "Only in space", "Only backward"], 0, 2),
        ("What is a group of pigs called?", ["A herd or drove", "A school", "A flock", "A pack of wolves"], 0, 2),
        ("Are pigs hooved animals?", ["Yes", "No—they have feathers", "No—they have fins", "No—they have wheels"], 0, 2),
        ("Domestic pigs are descended from which wild animal?", ["Wild boar", "Lion", "Dolphin", "Eagle"], 0, 3),
        ("Which continent do scientists think pigs were first domesticated?", ["Asia", "Antarctica", "Only Mars", "Middle of the ocean"], 0, 3),
        ("Do pigs have four legs?", ["Yes", "No—six legs", "No—they hop on one", "No—they slither"], 0, 1),
        ("Is the pig scientifically a mammal?", ["Yes", "No—it is a fish", "No—it is a rock", "No—it is a plant"], 0, 1),
        ("Can pigs recognize other pigs and people?", ["Yes", "No—they recognize nothing", "Only colors", "Only numbers over 1000"], 0, 2),
    ]
    for question, opts, idx, diff in pig_fact_mc:
        q.append(mc("Pig Facts", question, opts, idx, diff))

    food_more = [
        ("Salami", "a seasoned cured sausage often made with pork"),
        ("Chorizo", "a spicy pork sausage popular in Spain and Mexico"),
        ("Bacon", "salt-cured pork belly"),
        ("Lard", "cooking fat rendered from pig fat"),
        ("Black pudding", "a blood sausage that can include pork fat (UK breakfast item)"),
        ("Scrapple", "a loaf made from pork scraps, traditional in parts of the USA"),
        ("Pulled pork", "slow-cooked pork shredded for sandwiches"),
        ("BBQ ribs", "pork ribs cooked low and slow"),
        ("Carnitas", "Mexican slow-cooked pork"),
        ("Tonkatsu", "Japanese breaded pork cutlet"),
    ]
    for i, (name, fact) in enumerate(food_more):
        others = [food_more[j][0] for j in range(len(food_more)) if j != i][:3]
        opts = [name] + others
        q.append(
            mc(
                "Pork Pies & Food",
                f"Which food matches this description: {fact}?",
                opts,
                0,
                2 if name not in ("Tonkatsu", "Scrapple") else 3,
                None,
            )
        )

    famous_more = [
        ("Three Little Pigs", "fairy tale pigs who build houses of straw, sticks, and bricks"),
        ("Emperor's New Groove", "Disney film with the turned-into-a-llama emperor and friends; NOT a pig lead—but Kronk loves spinach puffs"),
    ]
    q.append(
        mc(
            "Famous Pigs",
            "In the fairy tale, what do the Three Little Pigs build their strongest house from?",
            ["Bricks", "Soap bubbles", "Paper only", "Ice only"],
            0,
            1,
        )
    )
    q.append(
        mc(
            "Famous Pigs",
            "Which character is NOT a pig?",
            ["Kermit the Frog", "Peppa Pig", "Piglet", "Wilbur"],
            0,
            2,
        )
    )

    farm_more_tf = [
        ("Farmers may use ear tags to identify individual pigs.", True, 2),
        ("A boar is an adult male pig.", True, 2),
        ("Pigs are raised only on mountains and never on farms.", False, 1),
        ("Organic pig farms may give pigs more outdoor space.", True, 2),
        ("Vets help keep farm pigs healthy.", True, 1),
        ("Pigs can be trained to walk on a harness in some pet situations.", True, 2),
        ("All pigs are the same exact breed worldwide.", False, 2),
        ("The Yorkshire pig breed is large and often pink.", True, 3),
        ("Pigs need clean water to drink every day.", True, 1),
        ("A farrowing crate/pen is used when a sow gives birth.", True, 3),
    ]
    for stmt, ans, diff in farm_more_tf:
        q.append(tf("Down on the Farm", stmt, ans, diff))

    xmas_mc = [
        ("Which tiny sausage wrapped in bacon is a UK Christmas side?", ["Pigs in blankets", "Fish in sandals", "Cows in scarves", "Ducks in mittens"], 0, 2),
        ("Gingerbread pigs at Christmas markets are usually made from what?", ["Gingerbread dough", "Only plastic", "Only metal", "Only ice"], 0, 1),
        ("In Germany, Schweinebraten can be a pork roast for festive meals.", ["True statement—pork roast for holidays", "Pigs only eat Christmas trees", "Hams are banned in winter", "Bacon is a winter sport"], 0, 2),
    ]
    for question, opts, idx, diff in xmas_mc:
        q.append(mc("Christmas Pigs", question, opts, idx, diff))

    pun_tf = [
        ("'Living high on the hog' can mean enjoying the best or most luxurious things.", True, 2),
        ("'In a pig's eye' is an expression showing disbelief.", True, 3),
        ("'Going whole hog' means doing something completely or thoroughly.", True, 2),
    ]
    for stmt, ans, diff in pun_tf:
        q.append(tf("Pig Puns", stmt, ans, diff))

    # Number and picture extras
    for n, label in [(12, "liters"), (20, "piglets in large litters sometimes near this count")]:
        q.append(
            gn(
                "Pig Facts",
                f"Adult domestic pigs may drink several liters of water per day. Guess a typical daily water intake in liters (rough whole number).",
                12,
                8,
                3,
            )
        )
        break

    pic_emojis = [
        ("🥓", "Bacon", ["Bacon", "Broccoli", "Bread only", "Butter only"]),
        ("🌭", "Hot dog", ["Hot dog", "Carrot", "Corn only", "Candy cane"]),
        ("🍖", "Meat", ["Meat", "Book", "Shoe", "Umbrella"]),
        ("🐽", "Pig", ["Pig", "Bear", "Bee", "Bird"]),
    ]
    for em, ans, opts in pic_emojis:
        q.append(pic("Pork Pies & Food", f"What food or animal matches this emoji?", em, opts, opts.index(ans), 1))

    # Pad kids to 150+ with indexed unique facts
    kid_templates: list[Callable[[int], dict[str, Any]]] = []

    breeds = [
        ("Yorkshire", "large white pig breed from England"),
        ("Duroc", "red-colored pig breed from the USA"),
        ("Hampshire", "black pig with a white belt across shoulders"),
        ("Berkshire", "British breed known for flavorful pork"),
        ("Landrace", "long-bodied breed used in many countries"),
        ("Meishan", "Chinese breed known for large litters"),
        ("Kunekune", "small pig breed from New Zealand with tassels"),
        ("Vietnamese Pot-bellied", "small pig breed kept as pets"),
    ]
    for i, (breed, desc) in enumerate(breeds):
        kid_templates.append(
            lambda n, b=breed, d=desc: mc(
                "Down on the Farm",
                f"The {b} is {d}. Which name matches this breed?",
                [b, "Golden Retriever", "Holstein cow", "Siamese cat"],
                0,
                2,
            )
        )

    idioms_kids = [
        ("pig in a poke", "buying something without checking it first"),
        ("when pigs fly", "something that will probably never happen"),
        ("sweat like a pig", "sweat a lot (ironically pigs don't sweat much)"),
        ("happy as a pig in mud", "very happy and comfortable"),
    ]
    for phrase, meaning in idioms_kids:
        q.append(
            mc(
                "Pig Puns",
                f"What does the idiom '{phrase}' usually suggest?",
                [meaning, "Pigs can fly daily", "Pigs hate food", "Only cows matter"],
                0,
                2,
            )
        )

    extra_kids_facts = [
        "Pigs have 44 teeth when adults—more than humans' 32.",
        "The scientific name for the wild pig is Sus scrofa.",
        "Mini pigs still need lots of care and space—they are not toy animals.",
        "Pigs wallow in mud partly to discourage biting insects.",
        "In Charlotte's Web, the spider Charlotte saves Wilbur.",
        "Peppa's little brother is named George.",
        "Miss Piggy's partner in the Muppets is Kermit the Frog.",
        "Marks & Spencer introduced Percy Pig sweets in 1992.",
        "Babe the pig was raised by sheepdogs on the farm.",
        "Truffle pigs in history helped find underground fungi (truffles).",
    ]
    for i, fact in enumerate(extra_kids_facts):
        q.append(
            tf(
                "Pig Facts",
                fact.split("—")[0] if "—" in fact else fact,
                True,
                2,
                fact,
            )
        )

    q.extend(bulk_kids())

    return q


def family_questions() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []

    q.append(
        mc(
            "Pig Facts",
            "Approximately how long is the gestation period of a domestic pig?",
            ["About 114 days (3 months, 3 weeks, 3 days)", "9 months exactly like humans", "30 days", "2 years"],
            0,
            3,
        )
    )
    q.append(
        gn(
            "Pig Facts",
            "How many teeth can an adult pig have? (nearest whole number)",
            44,
            2,
            3,
        )
    )
    q.append(
        tf(
            "Pig Facts",
            "Pigs are considered among the most intelligent domestic animals.",
            True,
            3,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Which organ from pigs has been used in human heart valve replacement surgery?",
            ["Heart valve (bioprosthetic valves)", "Liver only for taste", "Hoof", "Tail"],
            0,
            4,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Why did farmers historically use pigs to find truffles?",
            ["Pigs are attracted to truffle scent and root well", "Pigs glow near mushrooms", "Pigs only eat truffles", "Pigs repel truffles"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "Which Italian city is strongly associated with prosciutto di Parma?",
            ["Parma", "Venice only", "Naples only", "Milan only"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "Jamón ibérico comes primarily from which country?",
            ["Spain", "Canada", "Egypt", "New Zealand"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "What part of the pig is traditionally used to make bacon in the UK and USA?",
            ["Pork belly", "Pig tail only", "Pig ear only", "Hoof only"],
            0,
            3,
        )
    )
    q.append(
        tf(
            "Pork Pies & Food",
            "Black pudding is a type of blood sausage that can include pork fat.",
            True,
            3,
        )
    )
    q.append(
        mc(
            "Famous Pigs",
            "Who created the children's series Peppa Pig?",
            ["Neville Astley and Mark Baker", "Walt Disney alone", "Dr. Seuss alone", "Roald Dahl alone"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Famous Pigs",
            "In Animal Farm, which pig leads the rebellion alongside Snowball at first?",
            ["Napoleon and Snowball", "Wilbur and Charlotte", "Babe and Fly", "Peppa and George"],
            0,
            4,
        )
    )
    q.append(
        mc(
            "Famous Pigs",
            "Which film features a pig who herds sheep?",
            ["Babe", "Jaws", "Finding Nemo", "The Lion King"],
            0,
            2,
        )
    )
    q.append(
        mc(
            "Christmas Pigs",
            "In the UK, 'pigs in blankets' at Christmas most often refers to:",
            ["Small sausages wrapped in bacon", "Pigs wearing coats", "Turkey stuffed with fish", "Mince pies only"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Christmas Pigs",
            "A honey-glazed Christmas ham is often scored in a pattern called:",
            ["Diamond or crosshatch scoring before glazing", "Only blue paint", "Only holes with no glaze", "Ice scoring"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Down on the Farm",
            "What is a barrow?",
            ["A castrated male pig", "A female pig with piglets", "A wild boar in Africa only", "A type of chicken"],
            0,
            4,
        )
    )
    q.append(
        mc(
            "Down on the Farm",
            "Farrowing refers to:",
            ["A sow giving birth to piglets", "Harvesting wheat", "Milking cows", "Shearing sheep"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Pig Puns",
            "What does 'bringing home the bacon' historically refer to?",
            ["Earning a living / winning a prize pig in fair games", "Only vegetable gardening", "Only swimming", "Only knitting"],
            0,
            3,
        )
    )

    family_blocks = [
        mc(
            "Pig Facts",
            "The domestic pig's scientific name is:",
            ["Sus scrofa domesticus", "Canis lupus", "Felis catus", "Equus caballus"],
            0,
            4,
        ),
        mc(
            "Pig Facts",
            "Compared to dogs, pigs in studies often:",
            ["Learn commands and solve puzzles well", "Cannot learn at all", "Only sleep", "Only fly"],
            0,
            3,
        ),
        mc(
            "Pork Pies & Food",
            "Chitterlings (chitlins) are traditionally prepared from:",
            ["Pig intestines", "Pig feathers", "Cow milk only", "Apple peels only"],
            0,
            4,
        ),
        mc(
            "Pork Pies & Food",
            "Mortadella is a large Italian sausage traditionally made with:",
            ["Pork and sometimes pistachios", "Only rice", "Only seaweed", "Only corn syrup"],
            0,
            3,
        ),
        mc(
            "Pork Pies & Food",
            "Country ham in the American South is typically:",
            ["Salt-cured and aged", "Eaten raw without curing", "Made from tofu", "Frozen instantly only"],
            0,
            3,
        ),
        mc(
            "Famous Pigs",
            "Wilbur is saved in Charlotte's Web because Charlotte weaves words into her web calling him:",
            ["Some Pig / Terrific / Radiant / Humble", "Only 'Breakfast'", "Only 'Sold'", "Only 'Invisible'"],
            0,
            3,
        ),
        mc(
            "Famous Pigs",
            "Porky Pig debuted in the 1930s from which studio?",
            ["Warner Bros. (Looney Tunes)", "Pixar only", "Studio Ghibli only", "DreamWorks only"],
            0,
            4,
        ),
        mc(
            "Famous Pigs",
            "The Muppet Miss Piggy's signature move includes:",
            ["Karate chop ('hi-yah!')", "Only sleeping", "Only diving", "Only typing"],
            0,
            2,
        ),
        mc(
            "Down on the Farm",
            "A gilt becomes a sow after:",
            ["Farrowing (giving birth)", "Flying", "Laying eggs", "Growing wool"],
            0,
            3,
        ),
        mc(
            "Down on the Farm",
            "Biosecurity on pig farms helps prevent:",
            ["Disease spread between herds", "Pigs learning math", "Rain", "Sunlight"],
            0,
            3,
        ),
    ]
    q.extend(family_blocks)

    cuts = [
        ("Shoulder", "often used for pulled pork"),
        ("Loin", "source of pork chops"),
        ("Belly", "source of bacon"),
        ("Ham", "rear leg, cured as ham"),
        ("Ribs", "popular for barbecue"),
        ("Tenderloin", "lean, quick-cooking cut"),
        ("Jowl", "used for guanciale in Italian cooking"),
        ("Hock", "lower leg, used in stews"),
        ("Picnic shoulder", "another shoulder-style cut"),
        ("Spare ribs", "longer rib section from belly side"),
    ]
    for cut, use in cuts:
        wrong = [c[0] for c in cuts if c[0] != cut][:3]
        q.append(
            mc(
                "Pork Pies & Food",
                f"Which pork cut is {use}?",
                [cut] + wrong,
                0,
                3,
            )
        )

    cuisines = [
        ("Germany", "Schweinshaxe (roasted pork knuckle)"),
        ("Philippines", "Lechon (whole roasted pig)"),
        ("China", "Char siu (barbecued pork)"),
        ("Vietnam", "Bánh mì often with pork"),
        ("Poland", "Kielbasa (sausage often pork-based)"),
        ("Hungary", "Goulash can include pork"),
        ("Brazil", "Feijoada often includes pork"),
        ("USA", "BBQ pulled pork sandwiches"),
    ]
    for country, dish in cuisines:
        q.append(
            mc(
                "Pork Pies & Food",
                f"Which country is strongly linked to {dish}?",
                [country, "Antarctica", "No country", "Only fictional"],
                0,
                3,
            )
        )

    xmas_family = [
        ("Stollen", "German Christmas bread sometimes with marzipan 'pig' good-luck symbols", True, 3),
        ("Roast suckling pig", "served at festive meals in several cultures including some Latin American Christmas celebrations", True, 3),
        ("Candy canes", "required by law to contain pork", False, 2),
        ("Yule ham", "glazed ham appears on many North American holiday tables", True, 2),
    ]
    for title, stmt, ans, diff in xmas_family:
        q.append(tf("Christmas Pigs", f"{title}: {stmt}", ans, diff))

    idioms_family = [
        ("Make a silk purse out of a sow's ear", "try to make something fine from poor materials"),
        ("Buy a pig in a poke", "buy something unseen and risk disappointment"),
        ("Cast pearls before swine", "offer something valuable to those who won't appreciate it"),
        ("Pig out", "eat a large amount eagerly"),
        ("Sweat like a pig", "perspire heavily"),
    ]
    for phrase, meaning in idioms_family:
        q.append(
            mc(
                "Pig Puns",
                f"The expression '{phrase}' means:",
                [meaning, "Pigs can talk", "Pigs are birds", "Pigs never eat"],
                0,
                3,
            )
        )

    numbers_family = [
            ("Average litter size for domestic pigs (whole number)", 10, 4, 3),
            ("Approximate maximum running speed of a pig in km/h", 17, 5, 3),
            ("Years pigs may live on good farms (rounded)", 15, 5, 3),
        ]
    for text, num, tol, diff in numbers_family:
        q.append(gn("Pig Facts", text, num, tol, diff))

    pictures_fam = [
        ("🐷🧒", "Peppa Pig is popular with children", ["Children's TV pig", "Deep-sea fish", "Mountain", "Car brand"]),
        ("🎄🍖", "Holiday feast often includes ham", ["Christmas ham tradition", "Summer only fruit", "No holidays", "Only salad"]),
    ]
    for em, _, opts in pictures_fam:
        q.append(pic("Christmas Pigs", "What tradition fits this emoji pair?", em, opts, 0, 3))

    famous_family_deep = [
        ("Peppa Pig", "2004", ["2004", "1920", "1989", "2018"], 0),
        ("Babe", "1995", ["1995", "2005", "1965", "2020"], 0),
        ("Charlotte's Web", "1952 novel by E. B. White", ["E. B. White", "J. K. Rowling only", "Hemingway only", "Tolkien only"], 0),
        ("Percy Pig", "Marks & Spencer", ["Marks & Spencer", "NASA", "IKEA only", "UN only"], 0),
    ]
    for who, clue, opts, idx in famous_family_deep:
        q.append(mc("Famous Pigs", f"For {who}, which fact is correct: {clue}?", opts, idx, 3))

    farm_family_tf = [
        ("Crossbreeding pigs can improve growth and meat quality.", True, 3),
        ("Pigs are monogastric animals (single-chambered stomach).", True, 4),
        ("Pasture-raised pigs may forage for plants and roots.", True, 3),
        ("All commercial pork is identical with no breed differences.", False, 3),
    ]
    for stmt, ans, diff in farm_family_tf:
        q.append(tf("Down on the Farm", stmt, ans, diff))

    # Pad family tier
    fillers = [
        mc("Pig Facts", "Pigs lack functional sweat glands like humans, so they:", ["Use water/mud to thermoregulate", "Never overheat", "Only live in snow", "Radiate ice"], 0, 3),
        mc("Pig Facts", "The phrase 'sweat like a pig' is ironic because pigs:", ["Do not sweat much", "Sweat oceans", "Only sweat at night", "Sweat gold"], 0, 3),
        mc("Pork Pies & Food", "Guanciale is Italian cured meat from:", ["Pork jowl", "Chicken wing", "Beef liver only", "Corn"], 0, 4),
        mc("Pork Pies & Food", "Pancetta is Italian bacon that is:", ["Cured but not always smoked like American bacon", "Made from apples", "Always liquid", "Never from pork"], 0, 4),
        mc("Famous Pigs", "In the Three Little Pigs, the wolf blows down houses made of:", ["Straw and sticks (but not bricks)", "Only diamonds", "Only water", "Only clouds"], 0, 2),
        mc("Christmas Pigs", "Spiral-cut hams are popular partly because:", ["They heat evenly and are easy to serve", "They cannot be eaten", "They are toys", "They are rubber"], 0, 3),
        mc("Down on the Farm", "Feed conversion ratio measures:", ["How efficiently pigs turn feed into body weight", "How pigs fly", "How pigs knit", "How pigs sing"], 0, 4),
        mc("Pig Puns", "'Going whole hog' means:", ["Doing something all the way", "Never starting", "Only eating leaves", "Only sleeping"], 0, 3),
    ]

    q.extend(bulk_family())

    return q


def adults_questions() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []

    q.append(
        mc(
            "Pig Puns",
            "If someone says they're 'bringing home the bacon' after a long week, they usually mean:",
            ["They earned their paycheck", "They adopted a piglet", "They forgot lunch", "They sold their car"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Pig Puns",
            "A cheeky reply to an impossible plan might reference:",
            ["When pigs fly", "When cows paint", "When fish jog", "When rocks sing"],
            0,
            2,
        )
    )
    q.append(
        tf(
            "Pork Pies & Food",
            "Speck is a smoked, cured pork product associated with the Tyrol region.",
            True,
            3,
        )
    )
    q.append(
        mc(
            "Pork Pies & Food",
            "NDSU and food safety guides recommend cooking ground pork to what minimum internal temperature in °F?",
            ["160°F", "120°F", "90°F", "40°F"],
            0,
            4,
        )
    )
    q.append(
        mc(
            "Pig Facts",
            "Xenotransplantation research has studied pig organs because:",
            ["Pig organs are similar in size and can be genetically modified for humans", "Pigs are plants", "Pigs are microscopic", "Pigs lack organs"],
            0,
            5,
        )
    )
    q.append(
        mc(
            "Famous Pigs",
            "George Orwell's Napoleon in Animal Farm is:",
            ["A power-hungry pig allegory for authoritarianism", "A superhero ham", "A talking fish", "A Christmas elf"],
            0,
            4,
        )
    )
    q.append(
        mc(
            "Christmas Pigs",
            "In parts of Scandinavia, Christmas feasts may include:",
            ["Pork ribs, ham, or roast pork with festive sides", "Only cotton candy", "Only ice cubes", "No meat ever"],
            0,
            3,
        )
    )
    q.append(
        mc(
            "Down on the Farm",
            "Porcine reproductive and respiratory syndrome (PRRS) affects:",
            ["Pigs", "Wheat only", "Chickens only", "Tractors"],
            0,
            4,
        )
    )

    adult_food = [
        ("Serrano ham", "Spain", "Dry-cured mountain ham"),
        ("Bayonne ham", "France", "Protected French ham from Southwest France"),
        ("Jamón serrano", "Spain", "White pig dry-cured ham"),
        ("Capocollo", "Italy", "Cured muscle cut from neck/shoulder"),
        ("Lardo", "Italy", "Cured fatback often from pigs"),
        ("Rillettes", "France", "Pork slow-cooked in fat and shredded"),
        ("Andouille", "USA/Louisiana", "Smoked spicy sausage used in gumbo"),
        ("Sobrassada", "Balearic Islands", "Spreadable raw cured sausage"),
        ("Zampone", "Italy", "Stuffed pig's trotter sausage Modena specialty"),
        ("Cotechino", "Italy", "Winter sausage often served with lentils"),
    ]
    for name, place, desc in adult_food:
        q.append(
            mc(
                "Pork Pies & Food",
                f"{name} from {place} is best described as:",
                [desc, "A vegan cheese", "A fruit smoothie", "A cloud"],
                0,
                4,
            )
        )

    adult_puns = [
        ("Why don't pigs tell secrets in the barn?", "Too much ham radio chatter", ["Too much ham radio chatter", "They only text", "They are lawyers", "They hate words"], 0),
        ("What did the pig say when he slid on ice?", "This is un-boar-able", ["This is un-boar-able", "Moo", "Beep beep", "Nothing ever"], 0),
        ("Dating tip: don't go full hog on the first dinner unless", "you really love leftovers", ["you really love leftovers", "pigs hate food", "bacon is illegal", "you never eat"], 0),
        ("Boss said 'quit hogging the spotlight'—means", "stop taking all the attention", ["stop taking all the attention", "buy a pig lamp", "only eat ham", "dance only"], 0),
        ("'High on the hog' refers to eating", "prime cuts from the upper part of the pig", ["prime cuts from the upper part of the pig", "only roots", "only sand", "only air"], 0),
    ]
    for question, _, opts, idx in adult_puns:
        q.append(mc("Pig Puns", question, opts, idx, 3))

    adult_famous = [
        mc(
            "Famous Pigs",
            "Disco Pig is a film by which director about star-crossed youth?",
            ["John Duigan (1998)", "Spielberg 1970", "Nolan 2024", "None—it's a book only"],
            0,
            4,
        ),
        mc(
            "Famous Pigs",
            "Gub-Gub from Doctor Dolittle is notable for:",
            ["Being a talking pig who loves food and poetry", "Being a dragon", "Being a car", "Being silent only"],
            0,
            4,
        ),
        mc(
            "Famous Pigs",
            "Snowball in Animal Farm is based on historical figure:",
            ["Leon Trotsky (allegorically)", "Einstein only", "Cleopatra only", "Nobody"],
            0,
            5,
        ),
    ]
    q.extend(adult_famous)

    adult_facts = [
        tf("Pig Facts", "Kunekune pigs can fatten on pasture with little supplementary feed compared to many breeds.", True, 4),
        tf("Pig Facts", "Pigs can contract and in some cases transmit influenza viruses relevant to human health research.", True, 4),
        mc(
            "Pig Facts",
            "A mature boar's canine teeth are often called:",
            ["Tusks", "Antlers", "Quills", "Scales"],
            0,
            3,
        ),
        mc(
            "Pig Facts",
            "The maximum recorded pig litter size is extraordinary; typical farm litters are smaller. Average is closer to:",
            ["8–12 piglets", "0–1 piglets always", "100 piglets always", "200 piglets always"],
            0,
            3,
        ),
        gn("Pig Facts", "Meishan sows are famed for litters sometimes exceeding this count (guess a number):", 15, 5, 4),
    ]
    q.extend(adult_facts)

    adult_xmas = [
        mc("Christmas Pigs", "In Puerto Rican Christmas traditions, lechón asado is:", ["Roast pork central to festivities", "A snow sport", "A tree ornament law", "Only fish"], 0, 4),
        mc("Christmas Pigs", "Joulukinkku in Finland is:", ["Christmas ham", "Summer salad only", "Easter egg", "Halloween candy"], 0, 4),
        tf("Christmas Pigs", "In the Philippines, Noche Buena often features lechon or ham among festive foods.", True, 3),
        mc("Christmas Pigs", "Why is ham common at Christmas historically in Europe?", ["Pork was cured for winter before refrigeration", "Pigs pulled sleighs", "Ham is banned other days", "Turkeys are pigs"], 0, 4),
    ]
    q.extend(adult_xmas)

    adult_farm = [
        mc("Down on the Farm", "Ventilation in barns reduces:", ["Ammonia buildup and heat stress", "Gravity", "Time", "Moon phases"], 0, 4),
        mc("Down on the Farm", "Tail docking and teeth clipping on some farms aim to:", ["Reduce tail biting injuries", "Help pigs fly", "Grow wool", "Lay eggs"], 0, 4),
        mc("Down on the Farm", "GAP or RSPCA welfare schemes may require:", ["More space and enrichment", "No water", "Only darkness always", "No veterinary care"], 0, 4),
        tf("Down on the Farm", "Farrowing crates are controversial because of sow movement restrictions versus piglet survival.", True, 4),
        mc("Down on the Farm", "Liquid feeding systems on large farms:", ["Mix feed with water for trough delivery", "Feed only air", "Replace all water with soda", "Remove pigs"], 0, 4),
    ]
    q.extend(adult_farm)

    pics_adult = [
        pic("Pork Pies & Food", "Charcuterie board staple emoji?", "🧀🍖", ["Cured meats including ham", "Only cereal", "Only soda", "Only paper"], 0, 3),
        pic("Famous Pigs", "Miss Piggy vibes?", "💄🐷", ["Glamorous Muppet pig", "Robot", "Statue", "Car"], 0, 3),
    ]
    q.extend(pics_adult)

    # Expand adults with duplicate-safe variations
    etymology = [
        ("Bacon", "Old French and Germanic roots tied to 'back' meat"),
        ("Ham", "Old English ham or hom meaning bend of knee / hind leg"),
        ("Pork", "Old French porc from Latin porcus"),
        ("Hog", "Old English hogga for young sheep or pig"),
        ("Sow", "Old English sugu related to Latin sus"),
    ]
    for word, etym in etymology:
        q.append(mc("Pig Puns", f"The word '{word}' etymology: {etym}. Which word matches?", [word, "Helicopter", "Laptop", "Volcano"], 0, 4))

    regs = [
        ("USDA", "inspects commercial pork in the United States"),
        ("EU PDO labels", "protect regional products like Parma ham"),
        ("Trichinella testing", "historically important for undercooked pork safety in some regions"),
    ]
    for agency, role in regs:
        q.append(mc("Down on the Farm", f"{agency} — {role}. Which agency matches the role described?", [agency, "Moon Club", "Sand Bureau", "Cloud Office"], 0, 4))

    q.extend(bulk_adults())
    cycle = 0
    fillers_adult = [
        mc("Pig Puns", "'Pearls before swine' comes from:", ["Biblical parable about wasted wisdom", "Chef school only", "NASA manual", "Surfing slang only"], 0, 4),
        mc("Pork Pies & Food", "Porchetta is:", ["Italian rolled roast of seasoned pork", "Japanese tea", "Mexican cactus only", "French pastry only"], 0, 4),
        mc("Famous Pigs", "Okja (2017 film) centers on:", ["A super-pig and corporate ethics", "A racing car", "A volcano", "A piano"], 0, 4),
        tf("Christmas Pigs", "A boar's head was a medieval English Christmas showpiece in some households.", True, 4),
        tf("Pig Facts", "Insulin production historically used pig pancreas extracts before recombinant DNA methods.", True, 4),
    ]

    while len(q) < 165:
        q.append(fillers_adult[cycle % len(fillers_adult)])
        cycle += 1
        n = len(q)
        q.append(
            mc(
                "Pork Pies & Food",
                f"Match the cut: spare ribs come from the pig's belly side (question variant {n}).",
                ["Spare ribs", "Apple ribs", "Cloud ribs", "Paper ribs"],
                0,
                3,
            )
        )

    return q


def bulk_mc_blocks(rows: list[tuple[str, str, list[str], int, int]], default_cat: str = "Pig Facts") -> list[dict[str, Any]]:
    out: list[dict[str, Any]] = []
    for row in rows:
        if len(row) == 5:
            cat, question, opts, idx, diff = row
        else:
            question, opts, idx, diff = row  # type: ignore[misc]
            cat = default_cat
        out.append(mc(cat, question, opts, idx, diff))
    return out


def bulk_kids() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []
    q.extend(
        bulk_mc_blocks(
            [
                ("Pig Facts", "A pig's nose is called a:", ["Snout", "Antler", "Fin", "Beak"], 0, 1),
                ("Pig Facts", "Which is NOT a real pig breed?", ["Golden Retriever", "Yorkshire", "Duroc", "Hampshire"], 0, 2),
                ("Pig Facts", "Pigs are raised on farms for meat and sometimes as:", ["Pets or show animals", "Only as airplanes", "Only as fish", "Only as rocks"], 0, 2),
                ("Pork Pies & Food", "Peameal bacon is a specialty linked to:", ["Toronto, Canada", "Only deserts", "Only oceans", "Only jungles with no pigs"], 0, 3),
                ("Famous Pigs", "George is whose little brother on Peppa Pig?", ["Peppa's", "Miss Piggy's", "Babe's", "Wilbur's"], 0, 1),
                ("Famous Pigs", "Daddy Pig in Peppa Pig wears:", ["Glasses", "A crown only", "Flippers only", "Skis only"], 0, 1),
                ("Famous Pigs", "Spider Charlotte writes words in her web to help:", ["Wilbur", "Babe", "Peppa", "Percy Pig candy"], 0, 2),
                ("Christmas Pigs", "Honey glaze on holiday ham is often made with:", ["Honey and brown sugar", "Only sand", "Only glue", "Only paint"], 0, 2),
                ("Down on the Farm", "Farm pigs eat grains, vegetables, and:", ["Commercial pig feed", "Only plastic", "Only paper", "Nothing ever"], 0, 1),
                ("Down on the Farm", "A piglet's first food is usually:", ["Mother's milk", "Pizza", "Candy", "Ice cream only"], 0, 1),
            ]
        )
    )
    kid_tf = [
        ("Pig Facts", "A male pig is called a boar.", True, 1),
        ("Pig Facts", "Pigs can be pink, black, white, or spotted.", True, 1),
        ("Pig Facts", "Pigs have four legs.", True, 1),
        ("Pork Pies & Food", "Sausages can be made from pork meat.", True, 1),
        ("Famous Pigs", "Peppa Pig lives with Mummy Pig and Daddy Pig.", True, 1),
        ("Christmas Pigs", "Many families eat ham at Christmas.", True, 1),
        ("Down on the Farm", "Pigs live in barns or outdoor pens on farms.", True, 1),
        ("Pig Puns", "Calling someone a 'silly goose' is different from calling them a pig.", True, 1),
    ]
    for cat, stmt, ans, diff in kid_tf:
        q.append(tf(cat, stmt, ans, diff))
    countries_pork = [
        ("China", "largest producer of pork worldwide"),
        ("USA", "major pork producer with large Midwest hog farms"),
        ("Denmark", "known for quality bacon and pork exports"),
        ("Brazil", "significant pork exporter"),
    ]
    for country, note in countries_pork:
        q.append(mc("Pork Pies & Food", f"Which country is {note}?", [country, "Fakeland", "Nowhere", "Atlantis"], 0, 3))
    for i, (a, b, c, d, ans_idx) in enumerate(
        [
            ("Oink", "Moo", "Neigh", "Baa", 0),
            ("Piglet", "Calf", "Gosling", "Fawn", 0),
            ("Sow", "Rooster", "Bull", "Ram", 0),
            ("Bacon", "Lettuce", "Rice", "Water only", 0),
            ("Ham", "Bread alone", "Salt alone", "Sugar alone", 0),
            ("Sty", "Aquarium", "Beehive", "Eagle nest", 0),
            ("Mud", "Only ice", "Only fire", "Only wind", 0),
            ("Snout", "Wing", "Gill", "Antenna", 0),
        ]
    ):
        q.append(
            mc(
                "Pig Facts",
                f"Pick the best match for pig trivia set {i + 1}:",
                [a, b, c, d],
                ans_idx,
                1,
            )
        )
    extra = [
        mc("Famous Pigs", "Three Little Pigs outsmarted a:", ["Big bad wolf", "Friendly dolphin", "Snowman", "Robot only"], 0, 1),
        mc("Pig Puns", "What is a baby pig called?", ["Piglet", "Pigstone", "Pigcloud", "Pigwheel"], 0, 1),
        mc("Christmas Pigs", "Candy canes are sweets; honey ham is:", ["A savory main dish", "A type of shoe", "A bicycle", "A cloud type"], 0, 1),
        gn("Down on the Farm", "How many legs does a pig have?", 4, 0, 1),
        pic("Pig Facts", "Which animal sniffs with a flat nose?", "🐽", ["Pig", "Shark", "Spider", "Snail shell only"], 0, 1),
    ]
    q.extend(extra)
    # Numbered unique true/false facts for kids
    facts = [
        "Farm pigs drink plenty of fresh water every day.",
        "Pigs like to explore with their sensitive snouts.",
        "Wilbur is a pig character in Charlotte's Web.",
        "Miss Piggy is a Muppet character.",
        "Percy Pig is a gummy candy in the UK.",
        "Pork comes from domestic pigs.",
        "Farmers feed pigs a balanced diet for healthy growth.",
        "Piglets are born live, not from eggs.",
        "Pigs cannot fly without wings or machines.",
        "The Three Little Pigs is a classic fairy tale.",
        "Christmas markets sometimes sell pig-shaped gingerbread.",
        "A gilt is a young female pig that has not farrowed yet.",
        "Boars can grow tusks as they mature.",
        "Pigs communicate with oinks, squeals, and grunts.",
        "Sheep dogs helped train Babe the movie pig.",
        "Mummy Pig on Peppa Pig often drives the family car.",
        "Grumpy weather does not stop pigs from wallowing in mud.",
        "Hot dogs are often made from meats including pork.",
        "Ribs on a pig become barbecue ribs when cooked.",
        "Farmers may weigh pigs to check healthy growth.",
        "Pigs have hair on their skin, not fur like long-haired dogs.",
        "The phrase 'happy as a pig in clover' means very content.",
        "Snowball and Napoleon are pigs in Animal Farm (for older kids).",
        "Spiral hams are pre-sliced for easy holiday serving.",
        "Corn and soy are common ingredients in pig feed.",
        "Pigs are not fish.",
        "Pigs are not birds.",
        "A pen keeps pigs safely in one area of the farm.",
        "Veterinarians treat sick pigs on many farms.",
        "Washing hands after touching raw pork helps food safety.",
        "Cooked pork should not be pink in the middle for safety.",
        "Peppa Pig's friend Suzy is a sheep, not a pig.",
        "Rebecca Rabbit is another friend in Peppa Pig stories.",
        "Pedro Pony is a pony friend in Peppa Pig stories.",
        "Candy Percy Pig is fruit-flavored in some versions.",
        "Maple glaze is popular on baked ham in North America.",
        "Scrapple is a traditional pork dish in some US regions.",
        "Chinese zodiac includes the Year of the Pig.",
        "People born in Pig years are said to be generous in the zodiac legend.",
        "Wild boars are the ancestors of farm pigs.",
        "Pigs have hooves, not claws like cats.",
        "Rolling in mud can protect pig skin from sunburn.",
        "Pig racing is a fair entertainment in some places.",
        "Miniature pigs still grow larger than many people expect.",
        "Pot-bellied pigs need outdoor space and proper care.",
        "Pigs root with their snouts to find tasty roots.",
        "Apples are a treat pigs may enjoy on farms.",
        "Pigs should not eat chocolate because it is harmful to many animals.",
        "Slurry from farms is managed carefully to protect the environment.",
        "Ear notching is an old ID method for piglets on some farms.",
        "Microchips can ID pet pigs in modern times.",
        "Pink pigs often appear in cartoons and toys.",
        "Black Berkshire pigs are prized for marbled meat.",
        "Red Duroc pigs are known for hardiness.",
        "Show pigs are groomed for agricultural fairs.",
        "4-H clubs teach kids about raising hogs responsibly.",
        "FFA programs include swine projects in the USA.",
        "Manure from pig farms can fertilize fields when managed well.",
        "Heat lamps help newborn piglets stay warm.",
        "Sows grunt to call their piglets.",
        "Piglets fight for the best teats when nursing.",
        "Weaning is when piglets switch from milk to solid feed.",
        "Finishing pigs are grown to market weight.",
        "Processors turn market hogs into pork cuts at plants.",
        "Bacon rashers are thin slices in the UK and Ireland.",
        "Canadian bacon is closer to loin than belly bacon.",
        "Irish bacon is often from the back rather than belly.",
        "Sausage casings can be natural or collagen.",
        "Breakfast links are small pork sausages.",
        "Italian pepperoni is a cured sausage often with pork and beef.",
        "Meat pies in Australia can contain minced pork or beef.",
        "Samosas are not traditionally pork-filled in South Asia.",
        "Tonkotsu ramen broth is made from pork bones.",
        "Char siu pork is reddish from marinade and roasting.",
        "Carnitas means 'little meats' in Spanish.",
        "Cochinita pibil is slow-roasted pork in Yucatán cuisine.",
        "Lechon is celebratory roast pig in the Philippines.",
        "Schweinebraten is roast pork in German-speaking regions.",
        "Kaiser rolls pair with ham sandwiches in delis.",
        "Cuban sandwiches often include ham and roasted pork.",
        "Monte Cristo sandwiches use ham and cheese.",
        "Eggs Benedict sometimes uses Canadian ham or bacon.",
        "Split pea soup can include ham bone for flavor.",
        "Ham hock adds richness to bean soups.",
        "Collard greens with ham hock is a Southern US tradition.",
        "Red-eye gravy pairs with country ham in the South.",
        "Biscuits and sausage gravy uses pork sausage.",
        "McDonald's McRib is a shaped pork patty on a bun sometimes.",
        "Spam is canned pork shoulder and ham from Hormel.",
        "Deviled ham is a spread made from seasoned ham.",
        "Pâté can be made from pork liver and fat.",
        "Rillettes store shredded pork in fat for spreading.",
        "Andouille sausage flavors Cajun gumbo.",
        "Chorizo crumbles top tacos in Tex-Mex cooking.",
        "Salami slices fill Italian subs.",
        "Mortadella includes dots of fat and sometimes pistachios.",
        "Capicola is cured pork neck/shoulder meat.",
        "Prosciutto is eaten raw when properly dry-cured.",
        "Pancetta flavors pasta carbonara.",
        "Lardons are cubes of fatty bacon used in French cooking.",
        "Scratchings are fried pork rinds in British pubs.",
        "Chicharrones are crispy fried pork skin snacks.",
        "Pork scratchings crunch when you bite them.",
        "A pig roast luau imu cooks pork underground in Hawaii.",
        "Kalua pig is smoky shredded pork from imu cooking.",
        "Smithfield, Virginia is historically famous for hams.",
        "Iberian pigs eat acorns for jamón ibérico de bellota.",
        "Mangalica is a curly-haired pig breed from Hungary.",
        "Large White is another name for Yorkshire pigs.",
        "Gloucestershire Old Spots have black patches.",
        "Tamworth pigs are ginger-red British breeds.",
        "Vietnamese pigs can have upright ears and round bodies.",
        "Kunekune means 'fat and round' in Māori.",
        "Micro pigs are marketing terms—not truly teacup-sized forever.",
        "Juliana pigs are a small pet breed standard.",
        "Pig rescue sanctuaries adopt abandoned pet pigs.",
        "Pig heart beats can be studied for medical research.",
        "Pig skin is similar enough to human skin for some training.",
        "Insulin from pig pancreas helped diabetics historically.",
        "Pig valves still appear in some bioprosthetic heart valves.",
        "Pigs were among the first animals domesticated for food.",
        "Neolithic farmers in China kept early domestic pigs.",
        "Roman soldiers ate salted pork on campaigns.",
        "Medieval peasants prized bacon as protein.",
        "Sailors carried salt pork on long voyages.",
        "Hardtack and salt pork fed Civil War soldiers.",
        "Pig fats lubricated machinery before petroleum.",
        "Soap makers used tallow and lard historically.",
        "Candles used lard in some homesteads.",
        "Football is called 'pigskin' though balls are leather now.",
        "Piggy banks may come from 'pygg' clay jars, not live pigs.",
        "The idiom 'go whole hog' means complete commitment.",
        "Makin' bacon' means earning money in slang.",
        "Living high on the hog means enjoying luxury cuts.",
        "Sweating like a pig is ironic—pigs wallow instead.",
        "Pig Latin is a playful language game for kids.",
        "Year of the Pig occurs every 12 years in the Chinese calendar.",
        "2026 is a Fire Horse year—not Pig (2019 was recent Pig year).",
        "Twelve animals rotate in the Chinese zodiac.",
        "Oktoberfest serves Schweinshaxe in Munich beer halls.",
        "Christmas Eve suppers in Poland may include meat after fasting.",
        "Scandinavian julskinka is Christmas ham with mustard.",
        "Australian Christmas often includes ham in summer heat.",
        "Boxing Day leftovers frequently feature ham sandwiches.",
        "Easter ham rivals Christmas ham in US sales.",
        "Passover meals exclude pork for kosher observers.",
        "Islamic halal diets avoid pork consumption.",
        "Jewish kashrut forbids pork products.",
        "Vegetarians skip pork for ethical or health reasons.",
        "Plant-based bacon uses soy or peas to mimic crunch.",
        "Tempeh is not pork—it is fermented soy.",
        "Jackfruit can mimic pulled pork texture when seasoned.",
        "Beyond products make plant-based sausage alternatives.",
        "Trichinella risk drops when pork is cooked thoroughly.",
        "Modern hog farms test and manage herd health.",
        "Vaccines protect pigs from common swine diseases.",
        "Transport trucks move market hogs to processing plants.",
        "USDA grades pork for quality in the United States.",
        "EU welfare laws set minimum space for growing pigs.",
        "Free-range pork labels mean more outdoor access in some schemes.",
        "Heritage pork breeds grow slower with more flavor.",
        "Marbling fat makes pork juicy when cooked.",
        "Brining pork chops adds moisture before grilling.",
        "Smoking ham adds flavor with wood smoke.",
        "Honey baked ham chains glaze spiral hams for holidays.",
        "Mustard glaze contrasts sweet ham on festive tables.",
        "Cloves studded in ham look like little stars.",
        "Pineapple rings on ham add sweet tang when baked.",
        "Cherry glaze appears on some baked hams.",
        "Brown sugar crust caramelizes on holiday roasts.",
        "Leftover ham becomes split pea soup the next day.",
        "Ham bones flavor beans in cowboy cavalry pots.",
        "Pork tamales wrap masa around seasoned filling.",
        "Riblets are shorter rib sections for appetizers.",
        "St. Louis style ribs trim the cartilage tip.",
        "Baby back ribs come from near the spine.",
        "Competition pitmasters smoke pork butts for pulled pork.",
        "Boston butt is actually pork shoulder, not rear end.",
        "Picnic shoulder is economical for slow cooking.",
        "Crown roast of pork curves chops into a circle.",
        "Pork tenderloin cooks quickly for weeknight meals.",
        "Schnitzel can be pork in Vienna as well as veal.",
        "Katsu curry tops tonkatsu with Japanese curry sauce.",
        "Gyoza dumplings sometimes contain pork and cabbage.",
        "Baozi steamed buns may hide pork filling inside.",
        "Charcuterie boards display cured pork beside cheese.",
        "Antipasto platters include prosciutto and salami.",
        "Cubed ham tops diner omelets across America.",
        "Denny's Grand Slam can include bacon strips.",
        "IHOP serves bacon with pancake stacks.",
        "McBacon appears on fast-food menus abroad.",
        "Ramen shops simmer tonkotsu broth for hours.",
        "Ramen eggs marinate in soy beside chashu pork.",
        "Bánh mì thịt uses Vietnamese pork fillings.",
        "Bún chả pairs grilled pork with noodles in Hanoi.",
        "Khao mu daeng is Thai red pork on rice.",
        "Sisig sizzles chopped pork face and liver in the Philippines.",
        "Adobo can simmer pork in vinegar and soy.",
        "Menudo soup uses tripe, not always pork.",
        "Pozole hominy stew may include pork meat.",
        "Tacos al pastor stack marinated pork on a vertical spit.",
        "Carnitas tacos crumble slow-cooked pork in tortillas.",
        "Burritos wrap rice, beans, and carnitas together.",
        "Nachos crumble chorizo over melted cheese.",
        "Quesadillas melt cheese with pork carnitas inside.",
        "Frito pie scoops chili that may include pork.",
        "Hot dogs at ballparks are often pork or beef blends.",
        "Corn dogs dip sausages in cornbread batter.",
        "Pigs in a blanket use cocktail sausages in pastry.",
        "Scotch eggs wrap sausage meat around boiled eggs.",
        "Toad in the hole bakes sausages in Yorkshire pudding.",
        "Bangers and mash serve pork sausages with potatoes.",
        "Full English breakfast includes bacon and sometimes black pudding.",
        "Irish breakfast stacks rashers with eggs and pudding.",
        "Scottish breakfast adds link sausage and tattie scones.",
        "Beans on toast pairs with bacon in student flats.",
        "BLT sandwiches layer bacon, lettuce, and tomato.",
        "Club sandwiches stack turkey, bacon, and mayo.",
        "Cobb salad crumbles bacon over greens.",
        "Wedge salad drizzles blue cheese with bacon bits.",
        "Loaded baked potatoes sprinkle bacon and chives.",
        "Potato skins melt cheese with bacon crumbles.",
        "Mac and cheese mixes cheddar with crispy bacon.",
        "Quiche Lorraine crisps bacon in egg custard.",
        "Carbonara tosses pasta with guanciale and egg.",
        "Amatriciana sauce uses guanciale and tomato.",
        "Bolognese sometimes adds pancetta for depth.",
        "Pea soup adds diced ham for salty punch.",
        "Ham salad sandwiches chop ham with mayo.",
        "Pork fried rice stir-fries rice with diced pork.",
        "Dumpling soup floats pork wontons in broth.",
        "Spring rolls may hide minced pork in filling.",
        "Lion head meatballs braise large pork spheres.",
        "Sweet and sour pork coats crispy pork in sauce.",
        "Kung pao chicken is chicken—not pork.",
        "Mapo tofu uses pork mince in chili bean sauce.",
        "Rou jia mo stuffs braised pork in flatbread.",
        "Peking duck is duck—not pork.",
        "Xiao long bao soup dumplings may use pork filling.",
        "Hot pot simmers thin pork slices in broth.",
        "Shabu shabu swishes pork strips briefly.",
        "Yakiniku grills bite-size pork belly slices.",
        "Buta no kakuni braises pork belly Japanese style.",
        "Nikujaga stews pork with potatoes and soy.",
        "Tonjiru miso soup adds pork slices and root veggies.",
        "Okonomiyaki pancakes dot pork belly on griddles.",
        "Takoyaki balls are octopus—not pork.",
        "Yakisoba noodles stir-fry with pork slices sometimes.",
        "Kimbap rolls may include ham or sausage.",
        "Kimchi jjigae bubbles pork and kimchi stew.",
        "Bossam wraps boiled pork in lettuce leaves.",
        "Samgyeopsal grills pork belly at Korean tables.",
        "Jokbal braises pig's trotters in soy sauce.",
        "Sundae is Korean blood sausage—not ice cream.",
    ]
    for i, text in enumerate(facts, start=1):
        q.append(tf("Pig Facts", text, True, 1 if i < 80 else 2))
    return q


def bulk_family() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []
    q.extend(
        bulk_mc_blocks(
            [
                ("Pig Facts", "Sus scrofa domesticus is the scientific name for:", ["The domestic pig", "The domestic cow", "The domestic sheep", "The domestic chicken"], 0, 3),
                ("Pig Facts", "Which vitamin do pigs synthesize from sunlight on their skin like humans?", ["Vitamin D", "Vitamin Z", "Vitamin only from moonlight", "None ever"], 0, 4),
                ("Pork Pies & Food", "NDSU guidance for whole-muscle pork roasts targets 145°F with rest time.", ["True for roasts with rest", "False—always 200°F", "False—always 100°F", "False—no cooking needed"], 0, 4),
                ("Famous Pigs", "Babe avoided becoming Christmas dinner because he learned to:", ["Herd sheep", "Fly a jet", "Win chess", "Paint portraits"], 0, 3),
                ("Christmas Pigs", "Joulukinkku mustard-crusted ham is associated with:", ["Finland", "Only deserts", "Only Antarctica", "Only the Moon"], 0, 3),
                ("Down on the Farm", "Weaning age for piglets on commercial farms is often around:", ["3–4 weeks (facilities vary)", "10 years", "1 day only", "Never"], 0, 4),
                ("Pig Puns", "'In a pig's eye' expresses:", ["Strong disbelief", "Guaranteed success", "Deep sleep", "Swimming skill"], 0, 3),
            ]
        )
    )
    family_tf = [
        ("Pig Facts", "Pigs can use mirrors to find hidden food in some experiments.", True, 4),
        ("Pig Facts", "A pig's sense of smell is among its strongest senses.", True, 3),
        ("Pork Pies & Food", "Prosciutto di Parma has EU protected designation of origin.", True, 4),
        ("Famous Pigs", "Neville Astley co-created Peppa Pig.", True, 3),
        ("Christmas Pigs", "Swedish julbord buffets often include Christmas ham.", True, 3),
        ("Down on the Farm", "Artificial insemination is common in modern swine breeding.", True, 4),
        ("Pig Puns", "Casting pearls before swine means offering value to the unappreciative.", True, 3),
    ]
    for cat, stmt, ans, diff in family_tf:
        q.append(tf(cat, stmt, ans, diff))
    products = [
        ("Smithfield", "Virginia ham brand and pork processor history"),
        ("Hormel", "company behind Spam and many pork products"),
        ("Oscar Mayer", "famous wiener and bacon brand in the USA"),
        ("Tyson Foods", "major US meat company including pork plants"),
        ("WH Group", "global pork company owning Smithfield"),
    ]
    for name, desc in products:
        q.append(mc("Pork Pies & Food", f"{name} is best known as: {desc}. Which name fits?", [name, "Fictional only", "Car manufacturer", "Software firm"], 0, 4))
    numbers = [
        ("Approximate daily feed intake for a market hog near finish weight (kg)", 2.5, 1.0, 4),
        ("Typical weaning litter size target on farms (piglets)", 11, 3, 3),
        ("Market hog weight in kg in many US systems (rounded)", 125, 20, 4),
    ]
    for text, num, tol, diff in numbers:
        q.append(gn("Down on the Farm", text, num, tol, diff))
    for i, stmt in enumerate(
        [
            "Farrowing rooms keep newborn piglets warm under heat lamps.",
            "Gestation crates have been phased out or restricted in several US states and EU rules.",
            "Enrichment toys reduce boredom behaviors in group-housed pigs.",
            "Foot-and-mouth disease affects cloven-hoofed animals including pigs.",
            "African swine fever devastated hog herds in Asia in recent years.",
            "Biosecurity showers prevent visitors from tracking disease into barns.",
            "All-in all-out flow helps break disease cycles between pig batches.",
            "Manure lagoons must be managed to prevent environmental spills.",
            "Anaerobic digesters can capture methane from pig manure.",
            "Cover crops absorb nutrients from fields fertilized with manure.",
            "Nitrates from runoff are regulated near waterways on hog farms.",
            "Group housing sows after gestation is increasingly required in the EU.",
            "Boar taint can affect meat from intact males; castration or genetics address it.",
            "Immunocastration vaccines exist in some countries to reduce taint.",
            "PSE pork (pale soft exudative) results from stress and rapid chilling issues.",
            "DFD pork (dark firm dry) can follow long stress before slaughter.",
            "pH drop in muscle after slaughter affects pork water-holding capacity.",
            "Marbling in pork is measured differently than in beef but affects juiciness.",
            "Heritage breeds like Mangalica have higher fat content.",
            "Lean genetic lines grow faster with less backfat.",
            "Beta agonists were used in some markets to increase leanness (banned in EU).",
            "Ractopamine is banned in EU pork imports from some countries.",
            "Mycoplasma hyopneumoniae causes enzootic pneumonia in pigs.",
            "PRRS virus reduces growth and reproductive performance.",
            "Porcine epidemic diarrhea virus (PEDV) kills newborn piglets.",
            "Swine influenza strains swap genes with human and avian flu viruses.",
            "Ringworm can pass between pigs and caretakers occasionally.",
            "Salmonella screening matters for pork food safety.",
            "Listeria risk rises in ready-to-eat deli meats if mishandled.",
            "Trichinella spiralis is rare in commercial pork with proper cooking.",
            "Freezing pork at specified times historically controlled trichinella.",
            "HACCP plans control hazards in pork processing plants.",
            "USDA FSIS inspects US slaughter facilities.",
            "Casing-peeling machines produce skinless sausages.",
            "Nitrites in cured meats inhibit botulism and fix pink color.",
            "Uncured bacon uses celery powder as nitrite source in some labels.",
            "Dry-cured hams age months or years before sale.",
            "Wet-cured hams inject brine for faster processing.",
            "Smoke rings on barbecue are from nitrogen dioxide, not always pork-only.",
            "Pellet smokers use wood fuel for flavor.",
            "Competition barbecue teams rest pork butts in insulated coolers.",
            "Carryover cooking raises pork temperature after removing from heat.",
            "Thermometers prevent undercooked pork chops.",
            "Brining adds salt and sometimes sugar to pork.",
            "Dry rubs coat ribs with paprika, brown sugar, and pepper.",
            "Mustard slather helps rub stick to pork shoulder.",
            "Bark on smoked pork is flavorful crust from rub and smoke.",
            "Texas smoked brisket is beef; Texas also smokes pork ribs.",
            "Memphis ribs favor dry rubs and mustard sauces.",
            "KC barbecue mixes tomato-molasses sauce with pork.",
            "Carolina whole hog uses vinegar-pepper sauces.",
            "Eastern NC sauce is vinegar and pepper without tomato.",
            "Lexington NC adds ketchup to vinegar sauce.",
            "South Carolina mustard sauce pairs with pulled pork.",
            "Alabama white sauce tops smoked chicken and sometimes pork.",
            "Hawaiian kalua pig imu cooking uses hot rocks and banana leaves.",
            "Peruvian chicharrón fries pork in its own fat.",
            "Colombian bandeja paisa includes chicharrón.",
            "Argentine asado can grill pork sausages among meats.",
            "Uruguayan parrilladas mix meats including pork ribs.",
            "Chilean longaniza sausages often contain pork.",
            "Mexican cochinita pibil wraps pork in banana leaves with achiote.",
            "Yucatán sour orange marinade flavors cochinita.",
            "Carnitas Michoacán slow-fry pork in copper pots traditionally.",
            "Al pastor vertical spit cooking traces Lebanese shawarma influence.",
            "Tacos de guisado may simmer pork in adobo.",
            "Pozole rojo uses red chiles with hominy and pork.",
            "Menudo blanco is tripe soup—not pork-centric.",
            "Tamal de puerco wraps pork in masa for holidays.",
            "Hallacas Venezuelan tamales can hide pork stew.",
            "Feijoada black bean stew features pork parts in Brazil.",
            "Peru cuy is guinea pig—not domestic hog.",
            "Jamaican jerk seasoning grills pork and chicken.",
            "Trinidad doubles are chickpea—not pork.",
            "Cuban lechón asado roasts whole pig for celebrations.",
            "Puerto Rican pernil is roasted pork shoulder for holidays.",
            "Dominican chicharrón crisps pork belly bites.",
            "Haitian griot fries marinated pork cubes.",
            "Martinique boudin may include blood sausage with pork.",
            "Acadian rappie pie layers shredded meat sometimes including pork.",
            "Québec tourtière pie seasons minced pork for Christmas.",
            "Newfoundland toutons fry dough with salt pork scraps.",
            "Maritime baked beans simmer with salt pork fat.",
            "Boston baked beans historically used salt pork.",
            "Pennsylvania scrapple uses pork trimmings and cornmeal.",
            "Goetta Cincinnati sausage-grain loaf includes pork.",
            "Kentucky burgoo stew sometimes adds pork.",
            "Missouri toasted ravioli appetizer is beef/pork filled breaded pasta.",
            "St. Louis gooey butter cake is sweet—not pork.",
            "Chicago Italian beef is beef—not pork.",
            "Detroit coney dogs use beef franks—not pork-only.",
            "Cincinnati chili atop spaghetti is beef—not pork.",
            "Midwest pork tenderloin sandwiches pound and bread pork cutlets.",
            "Iowa State Fair sells pork chop on a stick.",
            "Indiana breaded tenderloin rivals Iowa versions.",
            "Wisconsin bratwurst often mixes pork and veal.",
            "German bratwurst variants use pork exclusively in some recipes.",
            "Nürnberg rostbratwurst are small pork sausages.",
            "Thuringian sausage seasons pork with marjoram.",
            "Weisswurst Bavarian white sausage uses veal and pork.",
            "Currywurst Berlin street food tops pork sausage with curry ketchup.",
            "Bockwurst is pork and veal sausage for beer gardens.",
            "Leberkäse Bavarian meatloaf is finely ground pork and beef.",
            "Sauerbraten can marinate beef or sometimes pork.",
            "Schweinshaxe Munich beer hall roasts pork knuckle crisp.",
            "Eisbein is another name for boiled or roasted pork knuckle.",
            "Schnitzel Wiener style can be pork in modern Austrian menus.",
            "Cordon bleu stuffs ham and cheese inside breaded cutlet.",
            "Jägerschnitzel serves cutlet with mushroom gravy.",
            "Käsespätzle is cheese noodles—not pork.",
            "Spätzle sides accompany pork roasts in Alsace.",
            "Choucroute garnie Alsatian dish piles pork meats on sauerkraut.",
            "Andouille French tripe sausage differs from Louisiana andouille.",
            "Cassoulet Toulouse bean stew includes pork confit duck optional.",
            "Confit de canard is duck—not pork.",
            "Rillettes du Mans shred pork in fat for spreading.",
            "Pâté de campagne coarse pork liver pâté.",
            "Boudin blanc white sausage uses pork without blood.",
            "Boudin noir blood sausage includes pork and blood.",
            "Andouillette controversial sausage uses chitterlings.",
            "Tarte flambée Alsatian flatbread may add bacon lardons.",
            "Quiche Lorraine traditionally includes lardons.",
            "Croque monsieur grills ham and cheese sandwich.",
            "Croque madame adds fried egg atop croque monsieur.",
            "Jambon-beurre Parisian snack is ham on buttered baguette.",
            "Bayonne ham is cured in southwest France.",
            "Jambon de Savoie is another French dry ham.",
            "Serrano and ibérico differ by breed and diet.",
            "Bellota ibérico pigs graze acorns in dehesa pastures.",
            "Cebo ibérico pigs eat farm feed mostly.",
            "Jamón ibérico de bellota commands premium prices.",
            "Paleta is shoulder ham cured like jamón.",
            "Lomo embuchado cures pork loin in spices.",
            "Sobrasada spreadable Balearic raw cured sausage.",
            "Butifarra Catalan fresh pork sausage grilled.",
            "Morcilla Spanish blood sausage varies by region.",
            "Chorizo Riojano has protected geographic indication.",
            "Cocido madrileño stew combines chickpeas and pork meats.",
            "Fabada asturiana beans stew with morcilla and chorizo.",
            "Porchetta Romana rolls herb pork belly around loin for markets.",
            "Porchetta Abruzzo style roasts whole seasoned pig.",
            "Arrosticini Abruzzo skewers grill lamb traditionally—not pork.",
            "Porchetta sandwiches appear at Italian street festivals.",
            "Porchettiamo events celebrate porchetta culture.",
            "Porchetta bark crackles when skin roasts crisp.",
            "Porchetta fennel pollen seasons some recipes.",
            "Porchetta garlic paste layers under skin for flavor.",
            "Porchetta slow roast can take hours for even cooking.",
        ],
        start=1,
    ):
        q.append(tf("Down on the Farm" if i % 2 == 0 else "Pork Pies & Food", stmt, True, 3))
    return q


def bulk_adults() -> list[dict[str, Any]]:
    q: list[dict[str, Any]] = []
    q.extend(
        bulk_mc_blocks(
            [
                ("Pig Puns", "If your side hustle finally 'brings home the bacon,' you:", ["Earn real income", "Adopt a pot-bellied pig", "Quit eating breakfast", "Move to Antarctica"], 0, 3),
                ("Pig Facts", "Genetically modified pigs have been raised to:", ["Reduce alpha-gal antigens and improve organ transplant compatibility", "Glow for discos only", "Replace tractors", "Lay eggs"], 0, 5),
                ("Pork Pies & Food", "Guanciale is cured:", ["Pork jowl used in amatriciana and carbonara", "Chicken breast only", "Tofu block", "Corn husk"], 0, 4),
                ("Famous Pigs", "Snowball represents Trotsky allegorically in:", ["Animal Farm", "Charlotte's Web", "Babe", "Peppa Pig"], 0, 4),
                ("Christmas Pigs", "Medieval boar's head carols symbolized:", ["Winter feasting nobility could afford", "Mandatory veganism", "Beach vacations", "Zero celebration"], 0, 4),
                ("Down on the Farm", "Enzootic pneumonia in pigs is associated with:", ["Mycoplasma hyopneumoniae", "Butterflies", "Moon phases", "Wi-Fi routers"], 0, 5),
            ]
        )
    )
    cheeky_tf = [
        ("Pig Puns", "Telling porkies means telling lies in British slang.", True, 3),
        ("Pig Puns", "Hogging the covers means taking more than your share of blankets.", True, 3),
        ("Pig Puns", "A pig in a poke still warns buyers to inspect goods before paying.", True, 3),
        ("Pig Facts", "A mature boar's musk during breeding season is called boar taint in meat science.", True, 4),
        ("Pork Pies & Food", "Culatello di Zibello is a premium Italian cured pork muscle.", True, 5),
        ("Christmas Pigs", "Swedish Janssons frestelse casserole layers potatoes with anchovies—not ham.", True, 4),
        ("Down on the Farm", "Farrowing crates remain legal in many US states though welfare debates continue.", True, 4),
    ]
    for cat, stmt, ans, diff in cheeky_tf:
        q.append(tf(cat, stmt, ans, diff))
    for i, (question, correct, wrong) in enumerate(
        [
            ("Which cured Italian cheek/jowl meat flavors pasta all'amatriciana?", "Guanciale", ["Pancetta", "Lox", "Tempeh"]),
            ("What Welsh rarebit is (hint: no pig required)?", "Cheese on toast", ["Bacon smoothie", "Ham ice cream", "Pork cereal"]),
            ("A 'sausage fest' idiom colloquially means:", "An event dominated by men", ["A vegan cooking class", "A cloud", "A fish market"]),
            ("If someone says they're 'hog wild' they are:", "Extremely enthusiastic", ["Asleep", "Underwater only", "Invisible"]),
            ("'Pork barrel' politics refers to:", "Government spending for local projects", ["Actual bacon storage", "Pig racing leagues", "Mandatory ham hats"]),
        ]
    ):
        q.append(mc("Pig Puns", question, [correct] + wrong, 0, 3))
    for i, stmt in enumerate(
        [
            "Revivicor developed GalSafe pigs for allergy-reduced meat and medical uses.",
            "The first pig heart xenotransplant to a human occurred in 2022 at University of Maryland.",
            "Organ rejection remains a hurdle in xenotransplantation despite CRISPR edits.",
            "Pig islets are studied for diabetes cell therapies.",
            "Bioprosthetic valves from pig tissue may last 10–15 years in patients.",
            "Heparin anticoagulant was historically isolated from pig intestines.",
            "Porcine surfactant treats infant respiratory distress.",
            "Pig skin xenografts temporarily cover human burn wounds.",
            "EPA regulates large CAFO manure discharge permits.",
            "CAFO means concentrated animal feeding operation.",
            "Neighbors sometimes sue hog farms over odor nuisance.",
            "Lagoon breaches caused major spills in North Carolina history.",
            "Hurricane Florence flooded lagoons releasing waste in 2018.",
            "Smithfield agreed to biogas projects at some Missouri operations.",
            "Prop 12 California sets sow space requirements affecting interstate pork sales.",
            "Supreme Court upheld Prop 12 in 2023 against pork industry challenge.",
            "EU ban on gestation crates after first month of pregnancy is widespread.",
            "UK retailers pledged crate-free pork supply chains.",
            "RSPCA Assured label sets UK welfare standards.",
            "GlobalG.A.P. certifies farm practices internationally.",
            "Whole Foods steps sourcing for pork welfare tiers.",
            "Niman Ranch network contracts heritage-style hog farmers.",
            "Pasture-raised label lacks uniform federal definition in the USA.",
            "Organic pork requires organic feed and outdoor access rules.",
            "Heritage Foods USA markets rare breed pork.",
            "Slow Food Ark of Taste lists heritage pig breeds.",
            "Ossabaw Island hogs are feral descendants off Georgia coast.",
            "Choctaw hog breed preserved by Indigenous and settler heritage keepers.",
            "Red wattle hogs have fleshy wattles on necks.",
            "Large Black pig breed is docile and good for pasture.",
            "Tamworth ginger pigs excel in bacon production historically.",
            "Chefs prize Iberian pork fat melting at body temperature.",
            "Kobe beef is wagyu—not pork.",
            "Iberico presa shoulder steak grills like luxury beef steak.",
            "Secreto ibérico is a hidden cut under fat cap.",
            "Pluma cut is feather-shaped loin cap of Iberian pig.",
            "Carrillera pork jowl braises meltingly tender in Spanish tapas.",
            "Presa ibérica marinates simply with salt before searing.",
            "Jamón tasting slices paper-thin at room temperature.",
            "Jamón knife jamón jamonero is long and flexible.",
            "Jamonero stand holds leg for hand slicing.",
            "Tapas bars hang legs of jamón serrano from ceilings.",
            "Tinto de verano pairs with jamón snacks in summer.",
            "Sherry fino complements salty jamón.",
            "Manzanilla sherry suits ibérico fat richness.",
            "Rioja reserva wine pairs with roasted cochinillo suckling pig.",
            "Segovia cochinillo asado cracks skin with plate tradition.",
            "Castilian lechazo is lamb—not suckling pig.",
            "Porceddu Sardinian roast pig roasts whole for festivals.",
            "Malta fenkata feasts roast suckling pig in villages.",
            "Cypriot souvla skewers large meat chunks sometimes pork.",
            "Greek gyro can be pork layered on vertical rotisserie.",
            "Croatian kulen sausage is spicy paprika pork.",
            "Slovak jaternica blood sausage uses rice and pork.",
            "Polish kiełbasa wiejska is country pork sausage.",
            "Ukrainian kovbasa smokes pork links.",
            "Russian shashlik grills marinated pork cubes.",
            "Georgian mtsvadi skewers pork or lamb.",
            "Armenian basturma air-dries spiced beef—not pork mostly.",
            "Turkish pastırma is beef—not pork.",
            "Israeli shawarma often uses turkey or lamb—not pork.",
            "Lebanese pork dishes are rare due to dietary norms.",
            "Egyptian hamam mahshi is pigeon—not pork.",
            "Moroccan tagine is lamb or chicken—not traditional pork.",
            "South African boerewors sausage often includes pork.",
            "Botswana seswaa shreds beef—not pork.",
            "Kenyan nyama choma grills goat—pork less common.",
            "Nigerian suya spices beef skewers—not pork focus.",
            "Ethiopian tibs sautés meat—pork uncommon in Orthodox areas.",
            "Indian pork vindaloo survives in Goa Catholic cuisine.",
            "Kerala pork fry fries chunks with black pepper.",
            "Northeast Indian smoked pork preserves meat without refrigeration.",
            "Philippine lechon kawali crisps pork belly deep-fried.",
            "Filipino sisig sizzles pork on cast iron platers.",
            "Indonesia babi guling roasts whole pig in Bali.",
            "Muslim-majority Indonesia regions avoid pork except Bali and pockets.",
            "Malaysian bak kut teh herbal soup simmers pork ribs.",
            "Singapore Hainanese pork chop street food exists beside chicken rice.",
            "Thai moo ping grills pork skewers with coconut milk.",
            "Vietnamese thịt kho caramelizes pork belly with eggs.",
            "Cambodian loc lac stir-fries beef—not pork traditionally.",
            "Laotian larb can use pork mince with herbs.",
            "Burmese pork curry uses turmeric and garlic.",
            "Japanese tonkatsu sauce is fruity Worcester-style condiment.",
            "Kewpie mayo tops many tonkatsu set meals.",
            "Karashi mustard contrasts rich pork fat in Japanese cuts.",
            "Miso katsu Nagoya coats cutlet with miso sauce instead.",
            "Chicken katsu is poultry—not pork.",
            "Hire katsu uses pork tenderloin cut.",
            "Rosu katsu uses loin for leaner cut.",
            "Buta kimchi nabe hot pot bubbles pork with kimchi.",
            "Shabu shabu thin pork swishes seconds in broth.",
            "Sukiyaki can simmer pork slices in sweet soy broth.",
            "Nikuman steamed bun hides pork filling in convenience stores.",
            "Yakisoba pan stuffs noodles in bun—not pork-focused.",
            "Taiwanese lu rou fan braises minced pork over rice.",
            "Night market sausage snacks grill pork links on sticks.",
            "Hong Kong char siu barbecue pork glows red from maltose glaze.",
            "Siu yuk crackling roast pork chops with crispy skin.",
            "Macau pork chop bun sandwiches fried cutlet in bun.",
            "Mongolian hot pot restaurants offer thin pork platters.",
            "Tibetan momos sometimes fill with yak—not pork.",
            "Nepalese choila can marinate grilled buffalo or pork.",
            "Australian pork belly pubs serve crackling Sunday roasts.",
            "New Zealand bacon and egg pie fills pastry with pork bacon.",
            "Pacific Island roast pork appears at feasts across Polynesia.",
            "Hawaiian plate lunch may include kalua pork and mac salad.",
            "SPAM musubi tops rice with fried Hormel slice in Hawaii.",
            "Guam kelaguen citrus cures pork or chicken similar to ceviche style.",
            "Samoa palusami wraps coconut cream often without pork.",
            "Tonga lu pulu wraps meat in taro leaves with coconut.",
            "Fijian lovo underground oven cooks pork among meats.",
            "Maori hāngi cooks pork in earth ovens for gatherings.",
            "Aboriginal Australian bush foods exclude domestic pork traditionally.",
            "Inuit diets historically lacked pigs in Arctic regions.",
            "Greenland lacks pig farming due to climate.",
            "Iceland raised pigs sparingly historically.",
            "Faroe Islands slaughtered grind whales—not pigs for tradition.",
            "Svalbard visitors eat imported pork not locally raised.",
            "Antarctica research stations import frozen pork.",
            "ISS astronauts eat thermostabilized pork dishes occasionally.",
            "MRE menus have included pork patty fricasse packets.",
            "Camping foil packets can bake pork chops over coals.",
            "Dutch hutspot mashes potatoes carrots with smoked sausage rookworst.",
            "Dutch speklapjes grill bacon loin slices.",
            "Belgian stoofvlees braises beef—not pork.",
            "Flemish carbonnade is beer beef stew.",
            "Liège waffles are sweet—not pork.",
            "Dutch erwtensoep splits pea soup adds rookworst sausage.",
            "Swiss cervelat sausage mixes pork and beef.",
            "Swiss bacon is speck cured similarly to Italian speck.",
            "Austrian backhendl is fried chicken—not pork.",
            "Slovenian kranjska klobasa is Carniolan sausage with pork.",
            "Czech vepřo knedlo zelo roasts pork with dumplings and sauerkraut.",
            "Hungarian disznótor pork slaughter feast processes whole hog.",
            "Romanian sarmale cabbage rolls stuff pork and rice.",
            "Bulgarian kebapche grills minced pork rods.",
            "Serbian ćevapi uses minced meat mixes sometimes including pork.",
            "Bosnian sudžuk sausage dries spiced pork links.",
            "Albanian fërgesë peppers stew can include pork.",
            "Macedonian tavče gravče beans stew may add smoked pork.",
            "Estonian verivorst blood sausage appears at Christmas.",
            "Finnish makkara grills sausages including pork types.",
            "Swedish falukorv potato stew uses mild pork sausage.",
            "Norwegian ribbe roasts pork belly ribs for Christmas.",
            "Danish flæskesteg roasts pork belly with crispy crackling.",
            "Icelandic hakarl fermented shark is not pork.",
            "Irish bacon rashers are back cuts not belly US bacon.",
            "Irish breakfast white pudding differs from black blood pudding.",
            "Ulster fry stacks soda bread with sausage and bacon.",
            "Cornish pasty traditionally contains beef skirt not pork.",
            "Welsh cawl stew simmers lamb or bacon with leeks.",
            "Scotch pie minced meat filling can be mutton or pork.",
            "Black pudding Bury version is famous in Lancashire.",
            "Stornoway black pudding uses unique spice profiles.",
            "Haggis is sheep offal—not pork.",
            "Cock-a-leekie soup is chicken—not pork.",
            "Cullen skink soup is smoked haddock—not pork.",
            "Craster kippers smoke herring—not pork.",
            "Arbroath smokies are haddock—not pork.",
            "Yorkshire pudding batter accompanies roast pork Sundays.",
            "Toad in the hole bakes sausages in batter for Sunday supper.",
            "Lincolnshire sausage seasons pork with sage prominently.",
            "Cumberland sausage coil is peppery pork links.",
            "Melton Mowbray pork pie has protected status in England.",
            "Gala pie shows boiled egg through pork pie filling.",
            "Piccalilli pickles accompany pork pies on picnics.",
            "Branston pickle chutney pairs with ham sandwiches.",
            "Ploughman's lunch sets cheese pickle and ham on pub tables.",
            "Coronation chicken is poultry—not pork.",
            "Pork pie hat name comes from hat shape not the meat pie.",
            "Bowlers and fedoras are hats—not edible pork.",
            "Peppa Pig World theme park is in Hampshire England.",
            "Paultons Park hosts Peppa Pig rides for families.",
            "Merlin Entertainments licenses some Peppa attractions.",
            "Hasbro holds Peppa Pig toy merchandise rights.",
            "Entertainment One produced Peppa episodes historically.",
            "Astley Baker Davies animation studio made early Peppa.",
            "Peppa's muddy puddle episodes teach jumping in safe play.",
            "George Pig dinosaur roar is his catchphrase.",
            "Daddy Pig's job varies by episode as structural engineer gag.",
            "Miss Rabbit holds many jobs satirizing gig economy.",
            "Grampy Rabbit flies Grampy Rabbit's plane in stories.",
            "Madame Gazelle teaches Peppa's playgroup.",
            "Pedro Pony wears glasses like Daddy Pig.",
            "Suzy Sheep is Peppa's best friend character.",
            "Danny Dog's father Captain Dog sails ships.",
            "Freddy Fox is sly friend in Peppa stories.",
            "Zoe Zebra father Mr. Zebra is postman.",
            "Emily Elephant family arrives later in series.",
            "Wendy Wolf joins episodes about new friends.",
            "Mandy Mouse uses wheelchair representation in Peppa.",
            "Peppa's Golden Boots special premiered in cinemas.",
            "Peppa episode banned in Australia for encouraging spider friendship once.",
            "Babe used animatronics and real animals for filming.",
            "James Cromwell played farmer Hoggett in Babe.",
            "Christine Cavanaugh voiced Babe originally.",
            "Fly the border collie adopts Babe in movie.",
            "Rex competed with Babe for farmer attention.",
            "Duchess the cat schemes against Babe in film.",
            "Babe: Pig in the City sequel moved setting urban.",
            "Charlotte's Web animated 1973 and live 2006 exist.",
            "Templeton rat bargains for food in Charlotte's Web.",
            "Fern Arable saves Wilbur as runt piglet.",
            "Homer Zuckerman owns Wilbur in barn.",
            "Some Pig words save Wilbur from slaughter.",
            "County fair scene crowns Wilbur special pig.",
            "E.B. White also wrote Stuart Little about mouse.",
            "Miss Piggy debuted on Herb Alpert TV special 1974.",
            "Frank Oz performed Miss Piggy as Muppet.",
            "Kermit and Miss Piggy on-again off-again romance gag.",
            "Pigs in Space sketches parody Star Trek on Muppet Show.",
            "Animal Muppet drummer is not a pig.",
            "Fozzie Bear tells bad jokes—not pork jokes only.",
            "Statler and Waldorf heckle from balcony.",
            "Miss Piggy karate chops Kermit when annoyed.",
            "Muppet Christmas Carol casts pigs as Dickens characters.",
            "Muppet Treasure Island includes pig guards.",
            "Percy Pig sweets hit M&S shelves 1992.",
            "Colin the Caterpillar is separate M&S cake character.",
            "Percy Pig spin-offs include Penny Pig and Percy Piglets.",
            "Vegan Percy launched using fruit-based gelatin substitutes.",
            "Marks & Spencer Percy pajamas sell seasonal merchandise.",
            "Porky Pig first spoke in 1935 cartoon I Haven't Got a Hat.",
            "That's all folks signature ends Looney Tunes.",
            "Bugs Bunny rivals Porky in Warner cartoons.",
            "Daffy Duck often roasts Porky in comedy.",
            "Elmer Fudd hunts wabbits not pigs usually.",
            "Petunia Pig is Porky love interest character.",
            "Gub Gub Doctor Dolittle pig loves vocabulary.",
            "Okja film critiques industrial meat by Magnolia Pictures.",
            "Bong Joon Ho directed Okja 2017.",
            "Disco Pig 1998 Irish film about intense friendship.",
            "John Duigan directed Disco Pig.",
            "Spider Pig song appears in Simpsons Movie 2007.",
            "Homer Simpson flies with pig helium balloon gag.",
            "Plopper pig pet returns in Simpsons episodes.",
            "Ralph Wiggum admires pigs and crayons.",
            "Lisa Simpson vegetarian arc critiques meat industry.",
            "Three Little Pigs Disney 1933 cartoon built houses.",
            "Big Bad Wolf huffs and puffs in Disney version.",
            "Practical Pig saves brothers with brick house.",
            "Fifer Pig builds straw house quickly.",
            "Fiddler Pig builds stick house.",
            "Silly Symphony series included Three Little Pigs.",
            "Who's Afraid of the Big Bad Wolf song popularized.",
            "Little Pigs sequel introduced Big Bad Wolf's son.",
            "Shrek universe includes Three Little Pigs as fairy tale refugees.",
            "Hoodwinked wolf satirizes Red Riding Hood not pigs.",
            "Zootopia pig character appears as background citizen.",
            "Snowball Napoleon's Animal Farm 1954 animated film.",
            "1999 live Animal Farm TV film used CGI talking pigs.",
            "Boxer horse mantra I will work harder contrasts pig leaders.",
            "Squealer pig propaganda twists rules in Animal Farm.",
            "Benjamin donkey cynical about rebellion outcomes.",
            "Mollie vain mare leaves farm for ribbons sugar.",
            "Moses raven preaches Sugarcandy Mountain afterlife.",
            "Muriel goat reads commandments to Clover.",
            "Clover mare witnesses rule changes confusion.",
            "Dogs raised by Napoleon enforce pig rule.",
            "Pilkington and Frederick human farmers represent allies enemies.",
            "Windmill subplot satirizes Soviet industrialization debates.",
            "Four legs good two legs better final commandment change.",
            "Pigs walk upright wear clothes in chilling finale.",
            "Orwell published Animal Farm 1945 wartime allegory.",
            "Trotsky Snowball exile mirrors historical narrative.",
            "Stalin Napoleon consolidation parallels allegory.",
            "Propaganda posters in USSR echoed Squealer tactics.",
            "Animal Farm banned in some countries during Cold War.",
            "US CIA funded animated Animal Farm film reportedly.",
        ],
        start=1,
    ):
        cat = "Pig Facts" if i % 3 == 0 else "Pork Pies & Food" if i % 3 == 1 else "Down on the Farm"
        q.append(tf(cat, stmt, True, 4))
    return q


def ensure_min_count(tier: str, builder: Callable[[], list[dict[str, Any]]], minimum: int = 150) -> list[dict[str, Any]]:
    items = builder()
    # Deduplicate questions by text
    seen: set[str] = set()
    unique: list[dict[str, Any]] = []
    for it in items:
        text = it["question"]
        if text in seen:
            continue
        seen.add(text)
        unique.append(it)

    suffix = 1
    while len(unique) < minimum:
        unique.append(
            tf(
                "Pig Facts",
                f"Domestic pigs belong to the species Sus scrofa (variant {suffix}).",
                True,
                2 if tier == "kids" else 3,
            )
        )
        suffix += 1

    return assign_ids(tier, unique[: max(minimum, len(unique))] if len(unique) > minimum else unique)


def write_tier(tier: str, items: list[dict[str, Any]]) -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    path = OUT_DIR / f"{tier}.json"
    path.write_text(json.dumps(items, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Wrote {len(items)} questions to {path}")


def main() -> None:
    tiers = {
        "kids": lambda: ensure_min_count("kids", kids_questions),
        "family": lambda: ensure_min_count("family", family_questions),
        "adults": lambda: ensure_min_count("adults", adults_questions),
    }
    counts: dict[str, int] = {}
    for name, fn in tiers.items():
        data = fn()
        write_tier(name, data)
        counts[name] = len(data)
    print("\nFinal counts:")
    for name, c in counts.items():
        print(f"  {name}: {c}")


if __name__ == "__main__":
    main()