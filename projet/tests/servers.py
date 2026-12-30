"""Starts each built jar on a real dedicated server and checks the mod through the console. usage: servers.py [-j N] [cell...]"""
import json
import re
import shutil
import sys
import time
from concurrent.futures import ThreadPoolExecutor

from cells import all_cells, built_jar, properties, report, until
from dedicated import SERVERS, Server, prepare

FIRST_PORT = 25700
CLEANING = {"time": 5, "itemMode": "only_listed", "items": [], "creatures": [], "command": ""}
MESSAGES = {"showMessages": True, "warningSeconds": 60}
# Old settings file -> what differs from the defaults once taken over.
OLD_FILES = [
    ({"time": 7, "command": "kill @e"}, {"time": 7}),
    ({"time": 8, "command": "kill @e[type=cow]"}, {"time": 8, "command": "kill @e[type=cow]", "itemMode": "none"}),
    ({"time": 9, "entities0": "item", "entities1": "minecraft:zombie"}, {"time": 9, "creatures": ["minecraft:zombie"]}),
]


class Check:
    """One cell being tested: its server, its settings file and what went wrong."""

    def __init__(self, cell):
        self.cell, self.problems, self.server, self.minutes = cell, [], None, CLEANING["time"]
        self.version = tuple(map(int, properties(cell)["minecraft_version"].split(".")))
        self.settings = SERVERS / cell / "config/oas/custom_clear_lag/custom_clear_lag.json"

    def that(self, name, result):
        if not result:
            self.problems.append(name)

    def edit(self, cleaning, messages=None):
        self.minutes = cleaning.get("time", self.minutes + 1)
        content = {"cleaning": {**CLEANING, **cleaning, "time": self.minutes}, "messages": {**MESSAGES, **(messages or {})}}
        self.settings.write_text(json.dumps(content))
        self.that(f"hand edit read: {cleaning}", until(self.minutes_shown, 15))

    def minutes_shown(self):
        answer = self.server.ask("cclearlag status", r"Every \d+ min")
        return answer is not None and f"Every {self.minutes} min" in answer

    def there(self, kind):
        answer = self.server.ask(f"execute if entity @e[type=minecraft:{kind}]", r"Test (passed|failed)")
        return answer is not None and "passed" in answer

    def summon(self, kind, data=""):
        self.server.say(f"summon minecraft:{kind} 0 100 0 {{NoGravity:1b{data}}}")
        # Put in a place still loading, it is only seen once the loading ends.
        self.that(f"{kind} put down", until(lambda: self.there(kind)))

    def drop_stone(self):
        count = "Count:1b" if self.version < (1, 20, 5) else "count:1"
        self.summon("item", f',Item:{{id:"minecraft:stone",{count}}}')

    def clean_up(self, removed):
        self.that(f"now removes {removed}", self.server.ask("cclearlag now", f"Clean-up done, {removed} removed"))


def defaults(check):
    check.that("default file", json.loads(check.settings.read_text()) == {"cleaning": CLEANING, "messages": MESSAGES})
    check.that("status in English", check.server.ask("cclearlag status", r"Clear lag: next in \d+ min"))
    check.server.say("forceload add 0 0")
    check.summon("armor_stand")
    check.summon("cow", ",NoAI:1b,PersistenceRequired:1b")
    check.drop_stone()
    check.clean_up(1)
    check.that("item removed", not check.there("item"))
    check.that("armour stand and cow kept", check.there("armor_stand") and check.there("cow"))


def item_modes(check):
    stone, dirt = ["minecraft:stone"], ["minecraft:dirt"]
    for mode, items, removed in (("only_listed", dirt, 0), ("only_listed", stone, 1), ("all_but_listed", stone, 0),
                                 ("all_but_listed", dirt, 1), ("none", [], 0)):
        if not check.there("item"):
            check.drop_stone()
        check.edit({"itemMode": mode, "items": items})
        check.clean_up(removed)
        check.that(f"stone after {mode} {items}", check.there("item") != bool(removed))


def creatures(check):
    name = "'{\"text\":\"Rex\"}'" if check.version < (1, 21, 5) else '"Rex"'
    check.summon("pig", f",NoAI:1b,PersistenceRequired:1b,CustomName:{name}")
    check.edit({"creatures": ["minecraft:cow", "minecraft:pig", "gone:beast"]})
    check.clean_up(2)
    check.that("cow removed", not check.there("cow"))
    check.that("named pig and armour stand kept", check.there("pig") and check.there("armor_stand"))


def mistakes(check):
    check.server.forget()
    check.settings.write_text("{oops")
    check.that("half edit told", check.server.wait(check.settings.name, 15))
    check.that("settings kept after a half edit", check.minutes_shown())
    check.edit({"command": "kil @e"})
    check.that("refused command told", until(lambda: any("The game refuses the command" in line for line in check.server.lines)))


def countdown(check):
    server = check.server
    check.edit({"time": 1, "command": "/say CCL_FIRST && say CCL_SECOND"}, {"warningSeconds": 30})
    check.that("hand edit used", server.ask("cclearlag status", "Every 1 min"))
    check.drop_stone()
    check.that("reset", server.ask("cclearlag reset", "Countdown started again"))
    started = time.time()
    server.forget()
    sprint = check.version >= (1, 20, 3)
    if sprint:
        server.say("tick sprint 1210")
    for text in ("Clear lag will begin in 30 seconds", "Clear lag in progress", "CCL_FIRST", "CCL_SECOND"):
        check.that(f"told: {text}", server.wait(text, 60))
    if not sprint:
        check.that("a minute lasts a minute", 57 < time.time() - started < 66)
    check.that("item removed by the countdown", not check.there("item"))


def stop_and_old_form(check):
    for command, answer in (("stop true", "Automatic clean-up stopped"), ("status", "Clear lag: stopped"),
                            ("false", "Automatic clean-up started"), ("false true", "Countdown started again"),
                            ("stop true", "Automatic clean-up stopped")):
        check.that(command, check.server.ask(f"cclearlag {command}", answer))


def old_files(check):
    old = SERVERS / check.cell / "config/oas_work/clear_lag.json"
    old.parent.mkdir(parents=True)
    for number, (before, after) in enumerate(OLD_FILES):
        shutil.rmtree(check.settings.parent)
        old.write_text(json.dumps(before))
        with Server(check.cell, f"old-file-{number}.log"):
            now = json.loads(check.settings.read_text())
        check.that(f"{before} gave {now}", now == {"cleaning": {**CLEANING, **after}, "messages": MESSAGES})


def test(cell, port):
    check, folder = Check(cell), SERVERS / cell
    prepare(cell, port, built_jar(cell))
    with Server(cell, "first-start.log") as check.server:
        for part in (defaults, item_modes, creatures, mistakes, countdown, stop_and_old_form):
            part(check)
        lines = check.server.lines
    with Server(cell, "second-start.log") as check.server:
        check.that("stop and minutes kept", check.server.ask("cclearlag status", "Clear lag: stopped.*Every 1 min"))
        lines += check.server.lines
    if cell == "neoforge-1.21.1":
        old_files(check)
    check.problems += [f"log: {line[:200]}" for line in lines
                       if re.search("custom_?clear_?lag", line) and re.search("ERROR|Exception|Mixin.*fail", line)]
    check.that("no crash report", not list(folder.glob("crash-reports/*")))
    return check.problems


def run(numbered_cell):
    number, cell = numbered_cell
    try:
        problems = test(cell, FIRST_PORT + number)
    except Exception as error:
        problems = [repr(error)]
    return report(cell, problems)


if __name__ == "__main__":
    arguments, jobs = sys.argv[1:], 2
    if arguments[:1] == ["-j"]:
        jobs, arguments = int(arguments[1]), arguments[2:]
    with ThreadPoolExecutor(jobs) as pool:
        passed = list(pool.map(run, enumerate(arguments or all_cells())))
    print(f"{sum(passed)}/{len(passed)}")
    sys.exit(not all(passed))
