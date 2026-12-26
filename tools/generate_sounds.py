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

definitions = {}
for i, (name, (peak, build)) in enumerate(SOUNDS.items()):
    folder = "combat" if "hit" in name or "smash" in name else "interaction"
    (ROOT / "sounds" / folder).mkdir(parents=True, exist_ok=True)
    entries = []
    for v in range(3):
        rng = np.random.default_rng(1000 * i + v)
        x = build(rng, 1 + (v - 1) * 0.06)
        fade = int(SR * .005)
        x[-fade:] *= np.linspace(1, 0, fade)
        x = x / np.abs(x).max() * peak
        path = ROOT / "sounds" / folder / f"{name}_{v+1}.ogg"
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                        "-c:a", "libvorbis", "-q:a", "4", str(path)],
                       input=x.astype("<f4").tobytes(), check=True)
        entries.append(f"echocraft:{folder}/{name}_{v+1}")
    definitions[name] = {"subtitle": f"subtitles.echocraft.{name}", "sounds": entries}

(ROOT / "sounds.json").write_text(json.dumps(definitions, indent=2) + "\n")
lang = {f"subtitles.echocraft.{n}": n.replace("_", " ").capitalize() for n in SOUNDS}
(ROOT / "lang/en_us.json").write_text(json.dumps(lang, indent=2) + "\n")
