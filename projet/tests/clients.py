"""Plays each built jar in mcweb: opens the screen, changes values, cleans up. usage: clients.py [cell...]

Pictures land in build/shots."""
import json
import pathlib
import re
import shutil
import subprocess
import sys
import time

from cells import all_cells, built_jar, report, until
from game import SHOTS, Game

INSTANCES = pathlib.Path.home() / ".local/share/mcweb/instances"
# Where the settings stand on the screen.
ITEM_MODE_ROW, ITEMS_ROW, CREATURES_ROW = 389, 461, 533


class Check(Game):
    """One cell being played, and what went wrong."""

    def __init__(self, cell):
        self.cell, self.problems = cell, []
        self.loader, self.version = cell.split("-", 1)
        self.folders = f"{self.version}-{self.loader}*/config/oas"

    def start(self):
        for old in INSTANCES.glob(f"{self.folders}/custom_clear_lag"):
            shutil.rmtree(old)
        for _ in range(2):
            answer = self.run("play", self.version, self.loader, built_jar(self.cell), "--lock", "--new", "--world", "flat")
            if "in the world" in answer.stdout:
                return
        raise RuntimeError("not in the world: " + (answer.stdout + answer.stderr)[-300:])

    def settings(self):
        files = INSTANCES.glob(f"{self.folders}/custom_clear_lag/custom_clear_lag.json")
        return json.loads(max(files, key=lambda file: file.stat().st_mtime).read_text())["cleaning"]

    def saved(self, name, value):
        if not until(lambda: self.settings()[name] == value, 5):
            self.problems.append(f"{name} is {self.settings()[name]}")

    def answered(self, command, pattern):
        before = len(self.log())
        self.command(command)
        return until(lambda: re.search(pattern, self.log()[before:]), 6)

    def there(self, kind, tag, wanted):
        answer = "Test réussi" if wanted else "Test échoué"
        if not self.answered(f"/execute if entity @e[type={kind},tag={tag}]", answer):
            self.problems.append(f"{tag} should be {'there' if wanted else 'gone'}")

    # Nothing falls or wanders off before it is counted.
    def drop(self, item):
        count = "Count:1b" if self.version == "1.20.1" else "count:1"
        self.command(f'/summon item ~ ~1 ~3 {{Item:{{id:"minecraft:{item}",{count}}},PickupDelay:32767,NoGravity:1b,Tags:["{item}"]}}')

    def summon(self, animal):
        self.command(f'/summon {animal} ~2 ~ ~4 {{NoGravity:1b,NoAI:1b,Invulnerable:1b,Tags:["{animal}"]}}')

    def title(self, text):
        self.command(f'/title @s actionbar {{"text":"{text}","color":"gold"}}')

    def open_screen(self):
        self.command("/oas custom_clear_lag")
        time.sleep(1.2)


def choose(game):
    game.title("Test 1 : je choisis un objet et une creature")
    game.open_screen()
    game.click(1500, 317, 0)
    for key in ("End", "Backspace"):
        game.key(key, 0)
    game.type("7", 0)
    game.key("Enter", 0)
    game.saved("time", 7)
    game.pick(ITEMS_ROW, "minerai de diamant")
    game.shot(f"{game.cell}-1")
    game.key("Escape")
    game.saved("items", ["minecraft:diamond_ore"])
    game.pick(CREATURES_ROW, "vache")
    game.key("Escape")
    game.saved("creatures", ["minecraft:cow"])
    game.shot(f"{game.cell}-2")
    game.key("Escape")


def clean_listed(game):
    game.title("Test 2 : minerai et vache partent, terre et cochon restent")
    game.drop("diamond_ore")
    game.drop("dirt")
    game.summon("cow")
    game.summon("pig")
    everything = (("item", "diamond_ore"), ("item", "dirt"), ("cow", "cow"), ("pig", "pig"))
    for kind, tag in everything:
        game.there(kind, tag, True)
    if not game.answered("/cclearlag now", "Nettoyage terminé, [0-9]+ supprimés"):
        game.problems.append("no French answer to now")
    for kind, tag in everything:
        game.there(kind, tag, tag in ("dirt", "pig"))
    game.shot(f"{game.cell}-3")


def clean_all_but_listed(game):
    game.title("Test 3 : tous sauf la liste")
    game.open_screen()
    game.click(1500, ITEM_MODE_ROW, 0.8)
    game.click(1500, 491)
    game.saved("itemMode", "all_but_listed")
    game.key("Escape")
    game.drop("diamond_ore")
    game.answered("/cclearlag now", "Nettoyage terminé")
    game.there("item", "diamond_ore", True)
    game.there("item", "dirt", False)
    for kind in ("item", "pig"):
        game.command(f"/kill @e[type={kind}]")


def join_pictures(cell):
    pictures = [part for number in (1, 2, 3) for part in ("-i", SHOTS / f"{cell}-{number}.png")]
    subprocess.run(["ffmpeg", "-v", "error", "-y", *pictures, "-filter_complex", "hstack=3,scale=1920:-1", SHOTS / f"{cell}.jpg"])


def test(cell):
    game = Check(cell)
    game.start()
    if not until(lambda: game.settings()["time"] == 5, 15):
        game.problems.append("no default file")
    time.sleep(3)
    for part in (choose, clean_listed, clean_all_but_listed):
        part(game)
    join_pictures(cell)
    game.problems += [line[:200] for line in game.log().splitlines()
                      if re.search("custom_?clear_?lag|oascore", line, re.I) and re.search("ERROR|Exception", line)][:3]
    return game.problems


if __name__ == "__main__":
    cells, passed = sys.argv[1:] or all_cells(), []
    for cell in cells:
        try:
            problems = test(cell)
        except Exception as error:
            problems = [repr(error)]
        passed.append(report(cell, problems))
        # The last game stays open, to be looked at.
        if cell != cells[-1]:
            Game().run("stop")
    print(f"{sum(passed)}/{len(passed)}")
    sys.exit(not all(passed))
