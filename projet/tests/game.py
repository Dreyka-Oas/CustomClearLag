"""The game of this session in mcweb."""
import json
import os
import pathlib
import re
import subprocess
import time

from cells import ROOT

SHOTS = ROOT / "build/shots"


class Game:
    def run(self, *arguments):
        return subprocess.run(["mcweb", *map(str, arguments)], capture_output=True, text=True, timeout=420,
                              env={**os.environ, "MCWEB_SIZE": "1920x1080", "MCWEB_GUI_SCALE": "3"})

    def key(self, name, pause=0.5):
        self.run("key", name)
        time.sleep(pause)

    def click(self, x, y, pause=0.5):
        self.run("click", x, y)
        time.sleep(pause)

    def type(self, text, pause=0.5):
        self.run("type", text)
        time.sleep(pause)

    def command(self, text):
        self.key("KeyT", 1)
        self.type(text, 0.3)
        self.key("Enter", 0.3)

    def shot(self, name):
        SHOTS.mkdir(parents=True, exist_ok=True)
        self.run("shot", SHOTS / f"{name}.png")

    def log(self):
        status = json.loads(re.search(r"\{.*\}", self.run("status").stdout)[0])
        return pathlib.Path(status["log"]).read_text(errors="replace")

    def pick(self, row, name):
        """Opens the grid of a setting and clicks the first thing found, just under the name typed."""
        self.click(1500, row, 1)
        self.type(name, 0.8)
        self.click(434, self.place(name) + 72)

    def place(self, text):
        """The height of a writing. The window of a grid is as tall as what it holds, which changes with the version."""
        for _ in range(5):
            texts = self.run("texts").stdout
            line = next((line for line in texts.splitlines() if text in line.lower()), None)
            if line:
                return int(line.split()[1])
            time.sleep(1)
        raise RuntimeError(f"{text} not on the screen: {texts[:300]}")
