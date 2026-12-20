"""A game joined to a real dedicated server, with the mod and then without any. usage: joined.py [cell...]"""
import json
import sys
import time

from cells import built_jar, report, until
from dedicated import SERVERS, Server, prepare
from game import Game

PORT = 25780
ITEMS_ROW = 461


def join(game, server, version, loader, *mods):
    for _ in range(2):
        game.run("play", version, loader, *mods, "--lock", "--join", f"127.0.0.1:{PORT}")
        joined = [line for line in server.lines if "joined the game" in line]
        if joined:
            return joined[0].split(" joined the game")[0].split()[-1]
    raise RuntimeError(f"the {loader} game did not join")


def with_the_mod(game, server, cell):
    """An item picked in the game must reach the file of the server."""
    loader, version = cell.split("-", 1)
    player = join(game, server, version, loader, built_jar(cell))
    server.ask(f"op {player}", "operator")
    server.say(f"gamemode creative {player}")
    time.sleep(3)
    game.command("/oas custom_clear_lag")
    time.sleep(1.5)
    game.pick(ITEMS_ROW, "minerai de diamant")
    settings = SERVERS / cell / "config/oas/custom_clear_lag/custom_clear_lag.json"
    received = until(lambda: json.loads(settings.read_text())["cleaning"]["items"] == ["minecraft:diamond_ore"])
    game.shot(f"joined-{cell}-1")
    server.ask(f"deop {player}", "operator")
    game.run("stop")
    server.wait("left the game", 60)
    server.lines.clear()
    return [] if received else [f"the server holds {settings.read_text()}"]


def without_any_mod(game, server, cell):
    """The messages must still be read in the language of the player."""
    join(game, server, cell.split("-", 1)[1], "vanilla")
    time.sleep(3)
    server.ask("cclearlag now", "Clean-up done")
    time.sleep(1)
    game.shot(f"joined-{cell}-2")
    return [] if until(lambda: "Nettoyage en cours" in game.log(), 5) else ["no French message without the mod"]


def test(cell):
    game = Game()
    try:
        prepare(cell, PORT, built_jar(cell))
        with Server(cell, "joined.log") as server:
            return with_the_mod(game, server, cell) + without_any_mod(game, server, cell)
    except Exception as error:
        return [repr(error)]
    finally:
        game.run("stop")


if __name__ == "__main__":
    passed = [report(cell, test(cell)) for cell in sys.argv[1:] or ["fabric-1.21.1", "neoforge-1.21.1", "forge-1.20.1"]]
    sys.exit(not all(passed))
