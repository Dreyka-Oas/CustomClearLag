"""Share of the server's main thread spent in the mod and in OasCore, with 2000 entities loaded. usage: bench.py [cell]

Java's own profiler looks at what the thread is doing every 10 ms. Comparing the length of a tick with and without the mod
shows nothing: it changes more from one start of the server to the next."""
import re
import subprocess
import sys

import dedicated
from cells import built_jar
from dedicated import SERVERS, Server, install, prepare

PORT = 25790
dedicated.LIGHT = []
ENTITIES = 2000
# More than the 6000 ticks between two clean-ups, so that one is counted.
TICKS = 8000
MOST_PERCENT = 1


def run(tool, *arguments):
    return subprocess.run([tool, *map(str, arguments)], capture_output=True, text=True, check=True).stdout


def sprint(server, ticks):
    if not server.ask(f"tick sprint {ticks}", "Sprint completed", 900):
        raise RuntimeError("the ticks did not end")


def record(cell, recording):
    tools = next(part for part in install(cell) if part.endswith("/bin/java")).removesuffix("java")
    prepare(cell, PORT, built_jar(cell))
    with Server(cell, "bench.log") as server:
        for command in ("gamerule maxEntityCramming 0", "gamerule sendCommandFeedback false", "forceload add 0 0 31 31"):
            server.say(command)
        for number in range(ENTITIES):
            server.say(f"summon minecraft:armor_stand {number % 32} 100 {number // 32 % 32} {{NoGravity:1b,Marker:1b}}")
        server.say("gamerule sendCommandFeedback true")
        # The first ticks warm Java up.
        sprint(server, 2000)
        run(f"{tools}jcmd", server.process.pid, "JFR.start", "name=bench", "settings=profile")
        server.ask("cclearlag reset", "Countdown started again")
        sprint(server, TICKS)
        run(f"{tools}jcmd", server.process.pid, "JFR.stop", "name=bench", f"filename={recording}")
        if not any("Clear lag in progress" in line for line in server.lines):
            raise RuntimeError("no clean-up during the measure")
        # Entities taken away would make everything else look cheap, and the mod dear.
        if not server.ask("execute if entity @e[type=minecraft:armor_stand]", f"count: {ENTITIES}"):
            raise RuntimeError("the entities are gone")
    return run(f"{tools}jfr", "print", "--events", "jdk.ExecutionSample", "--stack-depth", 64, recording)


if __name__ == "__main__":
    cell = sys.argv[1] if len(sys.argv) > 1 else "neoforge-1.21.1"
    samples = record(cell, SERVERS / cell / "bench.jfr").split("jdk.ExecutionSample {")
    main = [sample for sample in samples if 'sampledThread = "Server thread"' in sample]
    ticking = [sample for sample in main if "tickServer" in sample]
    ours = [sample for sample in ticking if re.search(r"oas\.dreyka|oascore", sample)]
    percent = 100 * len(ours) / len(ticking)
    print(f"{len(ours)} of {len(ticking)} samples, {percent:.2f} %")
    sys.exit(percent > MOST_PERCENT)
