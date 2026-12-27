"""Synthesizes all EchoCraft sounds from scratch (needs numpy and ffmpeg with libvorbis)."""
import json, pathlib, subprocess
import numpy as np

SR = 44100
ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/echocraft"

def env(n, decay):
    t = np.arange(n) / SR
    return np.minimum(1, t / 0.002) * np.exp(-t / decay)

def tone(dur, f0, f1, decay):
    n = int(SR * dur)
    f = np.linspace(f0, f1, n)
    return np.sin(2 * np.pi * np.cumsum(f) / SR) * env(n, decay)

def noise(rng, dur, lo, hi, decay):
    n = int(SR * dur)
    spec = np.fft.rfft(rng.standard_normal(n))
    f = np.fft.rfftfreq(n, 1 / SR)
    spec[(f < lo) | (f > hi)] = 0
    x = np.fft.irfft(spec, n)
    return x / (np.abs(x).max() + 1e-9) * env(n, decay)

def mix(*parts):
    out = np.zeros(max(len(x) for _, x in parts))
    for gain, x in parts:
        out[:len(x)] += gain * x
    return out

# name: (peak, builder(rng, k)), k = small random detune per variation
def sword(r, k, body):
    return mix((.7, noise(r, .14, 2500, 9000, .03)), (.4, tone(.22, 1850*k, 1780*k, .06)),
               (.5, tone(.12, body*k, body*.5, .03)))
def axe(r, k, body):
    return mix((.8, noise(r, .12, 500, 3500, .025)), (.9, tone(.2, body*k, body*.4, .05)))
def mace(r, k, body):
    return mix((.5, noise(r, .1, 200, 2000, .02)), (1, tone(.3, body*k, body*.45, .09)),
               (.25, tone(.25, 430*k, 420*k, .07)))

SOUNDS = {
    "hotbar_left": (.35, lambda r, k: mix((1, tone(.05, 900*k, 700*k, .012)), (.3, noise(r, .03, 3000, 8000, .005)))),
    "hotbar_right": (.35, lambda r, k: mix((1, tone(.05, 1000*k, 1300*k, .012)), (.3, noise(r, .03, 3000, 8000, .005)))),
    "inventory_open": (.4, lambda r, k: mix((.6, noise(r, .16, 600, 3500, .05)), (.5, tone(.16, 350*k, 620*k, .06)))),
    "inventory_close": (.4, lambda r, k: mix((.6, noise(r, .14, 500, 2800, .04)), (.5, tone(.14, 600*k, 300*k, .05)))),
    "item_drop": (.45, lambda r, k: tone(.12, 520*k, 180*k, .035)),
    "item_drop_stack": (.55, lambda r, k: mix((1, tone(.2, 400*k, 100*k, .06)), (.4, noise(r, .15, 300, 2500, .04)))),
    "item_pickup": (.4, lambda r, k: tone(.1, 650*k, 1250*k, .035)),
    "sword_hit_player": (.75, lambda r, k: sword(r, k, 320)),
    "sword_hit_mob": (.7, lambda r, k: sword(r, k, 210)),
    "axe_hit_player": (.8, lambda r, k: axe(r, k, 240)),
    "axe_hit_mob": (.75, lambda r, k: axe(r, k, 170)),
    "mace_hit_player": (.8, lambda r, k: mace(r, k, 160)),
    "mace_hit_mob": (.75, lambda r, k: mace(r, k, 120)),
    "mace_smash": (.9, lambda r, k: mix((1, tone(.7, 110*k, 38, .22)), (.7, noise(r, .5, 60, 1500, .12)),
                                         (.4, noise(r, .1, 2000, 7000, .02)))),
}

def later(sec, x):
    return np.concatenate([np.zeros(int(SR * sec)), x])

def knock(r, k, f, decay=.04):
    return mix((1, tone(.18, f*k, f*k*.7, decay)), (.5, noise(r, .05, 300, 3000, .01)))

SOUNDS.update({
    "hand_hit": (.95, lambda r, k: mix((.8, noise(r, .12, 200, 1800, .025)), (1, tone(.18, 170*k, 65, .05)))),
    "jump": (.7, lambda r, k: mix((1, tone(.14, 240*k, 540*k, .05)), (.35, noise(r, .1, 800, 4000, .03)))),
    "block_place": (.9, lambda r, k: mix((1, tone(.14, 190*k, 115*k, .04)), (.7, noise(r, .09, 400, 2800, .02)))),
    "block_break": (.95, lambda r, k: mix((1, noise(r, .1, 300, 5000, .025)), (.8, later(.04, noise(r, .1, 200, 3000, .03))),
                                         (.6, later(.09, noise(r, .1, 400, 4000, .025))), (.6, tone(.15, 130*k, 60, .04)))),
    "use_crafting": (.9, lambda r, k: mix((1, knock(r, k, 420)), (.9, later(.11, knock(r, k, 620))))),
    "use_chest": (.9, lambda r, k: mix((.6, tone(.3, 170*k, 340*k, .16)), (.35, tone(.3, 517*k, 1030*k, .12)), (1, knock(r, k, 260)))),
    "use_ender_chest": (.85, lambda r, k: mix((1, tone(.6, 392*k, 415*k, .25)), (.7, later(.05, tone(.55, 587*k, 560*k, .22))),
                                             (.5, later(.1, tone(.5, 932*k, 990*k, .2))), (.3, noise(r, .4, 3000, 9000, .1)))),
    "use_barrel": (.9, lambda r, k: mix((1, knock(r, k, 200, .08)), (.6, tone(.25, 310*k, 270*k, .09)))),
    "use_shulker": (.85, lambda r, k: mix((1, tone(.25, 260*k, 880*k, .09)), (.6, noise(r, .06, 500, 3000, .015)))),
    "use_anvil": (.9, lambda r, k: mix((1, tone(.6, 523*k, 521*k, .18)), (.7, tone(.6, 1211*k, 1208*k, .14)),
                                       (.5, tone(.5, 1893*k, 1890*k, .1)), (.3, tone(.4, 2741*k, 2738*k, .07)), (.6, noise(r, .04, 1500, 8000, .008)))),
    "use_enchanting": (.85, lambda r, k: mix((1, tone(.3, 660*k, 660*k, .12)), (.9, later(.09, tone(.3, 880*k, 880*k, .12))),
                                             (.8, later(.18, tone(.45, 1320*k, 1340*k, .18))))),
    "use_furnace": (.9, lambda r, k: mix((.8, tone(.35, 110*k, 90, .15)), (1, noise(r, .05, 1000, 6000, .008)),
                                         (.8, later(.09, noise(r, .05, 1500, 7000, .008))), (.9, later(.2, noise(r, .06, 800, 5000, .012))),
                                         (.4, noise(r, .35, 200, 1200, .15)))),
    "use_door": (.9, lambda r, k: mix((.7, noise(r, .03, 2000, 7000, .006)), (1, later(.05, knock(r, k, 230, .06))))),
    "use_switch": (.85, lambda r, k: mix((1, tone(.04, 1500*k, 900*k, .008)), (.8, later(.05, tone(.05, 800*k, 500*k, .012))),
                                         (.4, noise(r, .03, 2000, 8000, .005)))),
    "use_workstation": (.85, lambda r, k: mix((.9, noise(r, .25, 1200, 5000, .12) * (1 + np.sin(2*np.pi*28*np.arange(int(SR*.25))/SR)) / 2),
                                              (.8, later(.16, knock(r, k, 340))))),
    "use_machine": (.9, lambda r, k: mix((1, knock(r, k, 300, .05)), (.5, tone(.25, 910*k, 905*k, .06)), (.8, later(.1, knock(r, k, 210))))),
    "use_other": (.8, lambda r, k: mix((1, tone(.4, 880*k, 878*k, .15)), (.4, tone(.35, 1760*k, 1755*k, .09)))),
    "container_close": (.9, lambda r, k: mix((1, tone(.18, 250*k, 100, .05)), (.6, noise(r, .1, 300, 2000, .025)))),
})

def loud(x, drive):
    """Soft saturation raises the average level without hard clipping."""
    return np.tanh(drive * x / (np.abs(x).max() + 1e-9)) / np.tanh(drive)

definitions = {}
for i, (name, (peak, build)) in enumerate(SOUNDS.items()):
    folder = ("combat" if "hit" in name or "smash" in name else
              "movement" if name == "jump" else
              "block" if name.startswith(("block_", "use_")) or name == "container_close" else
              "interaction")
    (ROOT / "sounds" / folder).mkdir(parents=True, exist_ok=True)
    entries = []
    for v in range(3):
        rng = np.random.default_rng(1000 * i + v)
        x = loud(build(rng, 1 + (v - 1) * 0.06), 3.0 if folder == "combat" else 2.0)
        fade = int(SR * .005)
        x[-fade:] *= np.linspace(1, 0, fade)
        x = x / np.abs(x).max() * (0.97 if folder == "combat" else min(0.95, peak * 1.6))
        path = ROOT / "sounds" / folder / f"{name}_{v+1}.ogg"
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                        "-c:a", "libvorbis", "-q:a", "4", str(path)],
                       input=x.astype("<f4").tobytes(), check=True)
        entries.append(f"echocraft:{folder}/{name}_{v+1}")
    definitions[name] = {"subtitle": f"subtitles.echocraft.{name}", "sounds": entries}

(ROOT / "sounds.json").write_text(json.dumps(definitions, indent=2) + "\n")
lang = {f"subtitles.echocraft.{n}": n.replace("_", " ").capitalize() for n in SOUNDS}
(ROOT / "lang/en_us.json").write_text(json.dumps(lang, indent=2) + "\n")
