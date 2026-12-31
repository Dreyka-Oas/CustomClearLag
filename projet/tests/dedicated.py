"""A dedicated server of a cell, driven by its console.

Servers are installed once in build/servers, or in the folder named by CCL_SERVERS. The NeoForge and Forge installers are
those mcweb has downloaded."""
import os
import pathlib
import pwd
import queue
import re
import shutil
import subprocess
import threading
import time
import urllib.request

from cells import ROOT, properties

SERVERS = pathlib.Path(os.environ.get("CCL_SERVERS", ROOT / "build/servers"))
INSTALLERS = pathlib.Path.home() / ".local/share/mcweb/installers"
GRADLE = pathlib.Path(pwd.getpwuid(os.getuid()).pw_dir) / ".gradle/caches/modules-2/files-2.1"
LIGHT = ["-XX:TieredStopAtLevel=1", "-XX:ReservedCodeCacheSize=240m"]
START_SECONDS = 300
# A bare stone floor: animals of its own would spoil the counts.
WORLD = """level-type=minecraft\\:flat
generator-settings={"layers":[{"block":"minecraft:stone","height":1}],"biome":"minecraft:the_void"}
online-mode=false
server-ip=127.0.0.1
view-distance=3
simulation-distance=3
spawn-protection=0
use-native-transport=false
sync-chunk-writes=false
max-tick-time=-1
pause-when-empty-seconds=-1
"""
install_lock = threading.Lock()


def install(cell):
    """Installs the server the first time, and gives the command that starts it."""
    cell_properties, folder = properties(cell), SERVERS / cell
    loader, minecraft, version = (cell_properties[key] for key in ("loader", "minecraft_version", "loader_version"))
    java = f"/usr/lib/jvm/java-{cell_properties['java_version']}-openjdk/bin/java"
    if not (folder / "installed").exists():
        shutil.rmtree(folder, ignore_errors=True)
        folder.mkdir(parents=True)
        if loader == "fabric":
            address = f"https://meta.fabricmc.net/v2/versions/loader/{minecraft}/{version}/2.0.1/server/jar"
            urllib.request.urlretrieve(address, folder / "server.jar")
        else:
            name = f"forge-{minecraft}-{version}" if loader == "forge" else f"neoforge-{version}"
            command = [java, "-Xmx1g", "-Djava.io.tmpdir=.", "-jar", INSTALLERS / f"{name}-installer.jar", "--installServer", folder]
            with install_lock, open(folder / "install.log", "w") as log:
                subprocess.run(command, cwd=folder, stdout=log, stderr=log, check=True)
        (folder / "installed").touch()
    arguments = next(folder.glob("libraries/net/*/*/*/unix_args.txt"), None)
    if loader == "fabric":
        start = ["-jar", "server.jar"]
    elif arguments:
        start = [f"@{arguments.relative_to(folder)}"]
    else:
        start = ["-jar", next(folder.glob("*forge*shim*.jar"), next(folder.glob("*forge*.jar"))).name]
    return ["nice", "-n", "10", java, "-XX:ActiveProcessorCount=2", *LIGHT, "-Xmx1g", *start, "nogui"]


def prepare(cell, port, jar):
    """Empties the world and the settings of the server, and puts the jar in it. No jar: a server without the mod."""
    folder = SERVERS / cell
    install(cell)
    for name in ("world", "config/oas", "config/oas_work", "mods", "logs", "crash-reports"):
        shutil.rmtree(folder / name, ignore_errors=True)
    (folder / "mods").mkdir()
    if jar:
        shutil.copy(jar, folder / "mods")
    fabric_api = properties(cell).get("fabric_version")
    if fabric_api:
        name = f"net.fabricmc.fabric-api/fabric-api/{fabric_api}/*/fabric-api-{fabric_api}.jar"
        shutil.copy(next(GRADLE.glob(name)), folder / "mods")
    (folder / "eula.txt").write_text("eula=true\n")
    (folder / "server.properties").write_text(WORLD + f"server-port={port}\n")


class Server:
    """A running dedicated server. Used with "with": it is stopped at the end, whatever happens."""

    def __init__(self, cell, log):
        command, folder = install(cell), SERVERS / cell
        self.lines, self.unread = [], queue.Queue()
        self.process = subprocess.Popen(command, cwd=folder, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                                        stderr=subprocess.STDOUT, text=True, errors="replace")
        threading.Thread(target=self._read, args=(folder / log,), daemon=True).start()

    def __enter__(self):
        if not self.wait(r"Done \(", START_SECONDS):
            self.process.kill()
            raise RuntimeError("the server did not start")
        return self

    def __exit__(self, *error):
        try:
            self.say("stop")
            self.process.wait(60)
        except (OSError, subprocess.TimeoutExpired):
            self.process.kill()

    def _read(self, log):
        with open(log, "w") as copy:
            for line in self.process.stdout:
                copy.write(line)
                copy.flush()
                self.lines.append(line)
                self.unread.put(line)
        self.unread.put(None)

    def forget(self):
        while not self.unread.empty():
            self.unread.get()

    def wait(self, pattern, seconds):
        """The next line that matches, or None."""
        end = time.time() + seconds
        while time.time() < end:
            try:
                line = self.unread.get(timeout=max(0.01, end - time.time()))
            except queue.Empty:
                return None
            if line is None or re.search(pattern, line):
                return line
        return None

    def say(self, command):
        self.process.stdin.write(command + "\n")
        self.process.stdin.flush()

    def ask(self, command, pattern, seconds=20):
        self.forget()
        self.say(command)
        return self.wait(pattern, seconds)
