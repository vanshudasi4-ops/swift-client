"""Swift Launcher: sets up Swift Client and opens the Minecraft Launcher."""
import base64, datetime, hashlib, json, os, shutil, subprocess, sys, threading
import urllib.parse, urllib.request
from pathlib import Path

MC = "1.21.11"
PURPLE, DARK, CARD, WHITE, MUTED = "#7C3AED", "#140C26", "#2A1A4F", "#FFFFFF", "#B9A8DD"
# Modrinth project name, label, ticked by default
MODS = [
    ("sodium", "Sodium (more FPS)", True),
    ("lithium", "Lithium (less lag)", True),
    ("appleskin", "AppleSkin", True),
    ("shulkerboxtooltip", "Shulker Box Tooltip", True),
    ("chat-heads", "Chat Heads", True),
]


def resource(name):
    return Path(getattr(sys, "_MEIPASS", Path(__file__).parent)) / name


def minecraft_dir():
    return Path(os.environ.get("APPDATA", Path.home())) / ".minecraft"


def settings_file():
    return minecraft_dir() / "swift-launcher.json"


def saved_folder():
    try:
        return Path(json.loads(settings_file().read_text(encoding="utf-8"))["folder"])
    except (OSError, ValueError, KeyError, TypeError):
        return minecraft_dir() / "swift-client"


def save_folder(folder):
    settings_file().write_text(json.dumps({"folder": str(folder)}), encoding="utf-8")


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "swift-launcher/0.1 (github.com/vanshudasi4-ops/swift-client)"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def modrinth_version(project):
    query = urllib.parse.urlencode({"loaders": '["fabric"]', "game_versions": json.dumps([MC])})
    versions = json.loads(fetch(f"https://api.modrinth.com/v2/project/{project}/version?{query}"))
    releases = [v for v in versions if v.get("version_type") == "release"]
    return (releases or versions or [None])[0]


def resolve(projects, log):
    """Find the files for the chosen mods and everything they require."""
    queue, seen, files, skipped = list(projects), set(), {}, []
    while queue:
        project = queue.pop(0)
        if project in seen:
            continue
        seen.add(project)
        log(f"Checking {project}...")
        version = modrinth_version(project)
        if version is None:
            skipped.append(project)
            continue
        seen.add(version["project_id"])
        file = next((f for f in version["files"] if f.get("primary")), version["files"][0])
        files[version["project_id"]] = file
        queue += [d["project_id"] for d in version.get("dependencies", [])
                  if d.get("dependency_type") == "required" and d.get("project_id")]
    return list(files.values()), skipped


def download_mods(files, mods_dir, log):
    mods_dir.mkdir(parents=True, exist_ok=True)
    names = []
    for file in files:
        name = Path(file["filename"]).name
        log(f"Downloading {name}...")
        data = fetch(file["url"])
        if hashlib.sha512(data).hexdigest() != file["hashes"]["sha512"]:
            raise RuntimeError(f"{name} arrived damaged. Press Install again.")
        (mods_dir / name).write_bytes(data)
        names.append(name)
    return names


def add_profile(mc_dir, version_id, game_dir):
    icon = "data:image/png;base64," + base64.b64encode(resource("icon.png").read_bytes()).decode()
    now = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S.000Z")
    paths = [mc_dir / n for n in ("launcher_profiles.json", "launcher_profiles_microsoft_store.json")]
    existing = [p for p in paths if p.exists()]
    if not existing:
        raise RuntimeError("Open the Minecraft Launcher once, close it, then press Install again.")
    for path in existing:
        data = json.loads(path.read_text(encoding="utf-8"))
        shutil.copy2(path, path.with_name(path.name + ".swift-backup"))
        data.setdefault("profiles", {})["swift-client"] = {
            "name": "Swift Client", "type": "custom", "icon": icon,
            "lastVersionId": version_id, "gameDir": str(game_dir),
            "created": now, "lastUsed": now,
        }
        path.write_text(json.dumps(data, indent=2), encoding="utf-8")


def install(projects, log, mc_dir=None, game_dir=None):
    mc_dir = mc_dir or minecraft_dir()
    if not mc_dir.exists():
        raise RuntimeError("Minecraft was not found. Open the Minecraft Launcher once first.")
    game_dir = game_dir or mc_dir / "swift-client"
    mods_dir = game_dir / "mods"

    log("Getting Fabric...")
    loader = json.loads(fetch(f"https://meta.fabricmc.net/v2/versions/loader/{MC}"))[0]["loader"]["version"]
    profile = json.loads(fetch(f"https://meta.fabricmc.net/v2/versions/loader/{MC}/{loader}/profile/json"))
    version_id = profile["id"]
    version_dir = mc_dir / "versions" / version_id
    version_dir.mkdir(parents=True, exist_ok=True)
    (version_dir / f"{version_id}.json").write_text(json.dumps(profile), encoding="utf-8")

    files, skipped = resolve(["fabric-api"] + projects, log)
    names = download_mods(files, mods_dir, log)
    shutil.copy2(resource("swift-client.jar"), mods_dir / "swift-client.jar")
    names.append("swift-client.jar")

    # Remove only the files an earlier install put here
    manifest = game_dir / "swift-files.json"
    if manifest.exists():
        for old in json.loads(manifest.read_text()):
            if old not in names:
                (mods_dir / Path(old).name).unlink(missing_ok=True)
    manifest.write_text(json.dumps(names))

    add_profile(mc_dir, version_id, game_dir)
    return skipped


def open_minecraft():
    for root in ("ProgramFiles(x86)", "ProgramFiles"):
        exe = Path(os.environ.get(root, "")) / "Minecraft Launcher" / "MinecraftLauncher.exe"
        if exe.is_file():
            subprocess.Popen([str(exe)])
            return
    # Microsoft Store version
    subprocess.Popen(["explorer.exe", r"shell:AppsFolder\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft"])


def main():
    import tkinter as tk
    from tkinter import filedialog

    window = tk.Tk()
    window.title("Swift Launcher")
    window.configure(bg=DARK)
    window.resizable(False, False)
    logo = tk.PhotoImage(file=str(resource("icon.png")))
    window.iconphoto(True, logo)

    tk.Label(window, image=logo, bg=DARK).pack(pady=(20, 4))
    tk.Label(window, text="Swift Client", font=("Segoe UI", 22, "bold"), fg=WHITE, bg=DARK).pack()
    tk.Label(window, text=f"Minecraft {MC}  |  Fabric", font=("Segoe UI", 10), fg=MUTED, bg=DARK).pack()

    box = tk.Frame(window, bg=CARD, padx=20, pady=10)
    box.pack(padx=30, pady=14, fill="x")
    choices = {}
    for project, label, default in MODS:
        choices[project] = tk.BooleanVar(value=default)
        tk.Checkbutton(box, text=label, variable=choices[project], font=("Segoe UI", 10), fg=WHITE, bg=CARD,
                       selectcolor=PURPLE, activebackground=CARD, activeforeground=WHITE,
                       highlightthickness=0).pack(anchor="w")

    folder = tk.StringVar(value=str(saved_folder()))
    tk.Label(window, text="Install folder", font=("Segoe UI", 9, "bold"), fg=WHITE, bg=DARK).pack()
    tk.Label(window, textvariable=folder, font=("Segoe UI", 9), fg=MUTED, bg=DARK, wraplength=300).pack()

    def change_folder():
        picked = filedialog.askdirectory(title="Choose where to install Swift Client")
        if not picked:
            return
        target = Path(picked) / "SwiftClient"
        try:
            save_folder(target)
        except OSError:
            say("Open the Minecraft Launcher once, close it, then try again.")
            return
        folder.set(str(target))
        say("Folder changed. Press Install to set it up there.")

    tk.Button(window, text="Change folder", command=change_folder, font=("Segoe UI", 9), fg=WHITE, bg=CARD,
              activebackground=PURPLE, activeforeground=WHITE, relief="flat", padx=10).pack(pady=(2, 8))

    status = tk.StringVar(value="Close the Minecraft Launcher, then press Install.")

    def say(text):
        window.after(0, status.set, text)

    def button(text, command):
        b = tk.Button(window, text=text, command=command, font=("Segoe UI", 12, "bold"), fg=WHITE, bg=PURPLE,
                      activebackground="#9461F5", activeforeground=WHITE, relief="flat", width=22, pady=6)
        b.pack(pady=4)
        return b

    def run_install():
        projects = [p for p, v in choices.items() if v.get()]
        game_dir = Path(folder.get())
        install_button.config(state="disabled")

        def work():
            try:
                skipped = install(projects, say, game_dir=game_dir)
                message = "Done! Press Play and pick Swift Client."
                if skipped:
                    message += "\nNo 1.21.11 version: " + ", ".join(skipped)
                say(message)
            except Exception as error:
                say(f"Failed: {error}")
            window.after(0, lambda: install_button.config(state="normal"))

        threading.Thread(target=work, daemon=True).start()

    def play():
        try:
            open_minecraft()
            say("Opening the Minecraft Launcher...")
        except OSError:
            say("Open the Minecraft Launcher yourself and pick Swift Client.")

    install_button = button("Install / Update", run_install)
    button("Play", play)
    tk.Label(window, textvariable=status, font=("Segoe UI", 9), fg=MUTED, bg=DARK, wraplength=300, height=3).pack(pady=(4, 10))
    window.mainloop()


if __name__ == "__main__":
    main()
