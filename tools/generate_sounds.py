"""
Generiše zvukove igre (bez licenci, sve je sintetizovano).
Pokretanje:  python3 tools/generate_sounds.py   (treba numpy)
Rezultat ide u app/src/main/res/raw/.
"""
import wave
from pathlib import Path

import numpy as np

RATE = 22050
OUT = Path(__file__).resolve().parent.parent / "app/src/main/res/raw"
rng = np.random.default_rng(7)


def t(seconds):
    return np.arange(int(RATE * seconds)) / RATE


def band_noise(seconds, low, high):
    """Bijeli šum propušten kroz pojas frekvencija (FFT filter)."""
    n = int(RATE * seconds)
    spectrum = np.fft.rfft(rng.standard_normal(n))
    freqs = np.fft.rfftfreq(n, 1 / RATE)
    spectrum[(freqs < low) | (freqs > high)] = 0
    x = np.fft.irfft(spectrum, n)
    return x / np.max(np.abs(x))


def envelope(n, attack, release):
    """Brzi uspon i blagi pad, u sekundama."""
    e = np.ones(n)
    a, r = int(RATE * attack), int(RATE * release)
    e[:a] = np.linspace(0, 1, a)
    e[-r:] *= np.linspace(1, 0, r)
    return e


def kick():
    """Udarac u loptu: kratki duboki "tup"."""
    x = t(0.12)
    return np.sin(2 * np.pi * (140 - 500 * x) * x) * np.exp(-x * 35) + 0.3 * band_noise(0.12, 1500, 5000) * np.exp(-x * 90)


def whistle(seconds):
    """Sudijska pištaljka: visok ton s brzim treperenjem."""
    x = t(seconds)
    freq = 2900 + 140 * np.sin(2 * np.pi * 32 * x)
    phase = 2 * np.pi * np.cumsum(freq) / RATE
    return np.sin(phase) * (0.75 + 0.25 * np.sin(2 * np.pi * 32 * x)) * envelope(len(x), 0.01, 0.04)


def crowd(seconds, low, high, attack, swell=True):
    """Navijači: šum u pojasu glasova, s talasanjem jačine."""
    x = t(seconds)
    roar = band_noise(seconds, low, high)
    wobble = 1 + (0.25 * np.sin(2 * np.pi * 0.9 * x) if swell else 0)
    return roar * wobble * envelope(len(x), attack, seconds * 0.45)


def mix(length, *parts):
    """parts: (početak u sekundama, signal, jačina)."""
    out = np.zeros(int(RATE * length))
    for start, sig, gain in parts:
        i = int(RATE * start)
        sig = sig[: len(out) - i]
        out[i : i + len(sig)] += gain * sig
    return out


def save_wav(name, x):
    x = 0.85 * x / np.max(np.abs(x))
    with wave.open(str(OUT / f"{name}.wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes((x * 32767).astype(np.int16).tobytes())
    print("napisano:", OUT / f"{name}.wav")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)

    # GOL: udarac, pa navijači koji podivljaju
    save_wav("goal", mix(2.0,
        (0.00, kick(), 1.0),
        (0.20, crowd(1.8, 350, 2800, 0.15), 0.55),
        (0.25, crowd(1.7, 900, 4500, 0.10), 0.25)))

    # ODBRANA: udarac, tup u rukavice, pa razočarano "uuuh" tribina
    x = t(0.7)
    ooh = np.sin(2 * np.pi * np.cumsum(260 - 90 * x) / RATE) * envelope(len(x), 0.08, 0.4)
    save_wav("save", mix(1.2,
        (0.00, kick(), 0.9),
        (0.28, band_noise(0.05, 800, 3500) * np.exp(-t(0.05) * 70), 0.8),
        (0.35, crowd(0.8, 150, 900, 0.1, swell=False), 0.35),
        (0.35, ooh, 0.25)))

    # KLAVIR: jedan ton c1 (261,63 Hz); aplikacija ga podešava na druge visine (SoundPool rate)
    x = t(1.4)
    f0 = 261.63
    piano = sum(
        amp * np.sin(2 * np.pi * f0 * k * x) * np.exp(-x * (2.2 + 1.3 * k))
        for k, amp in enumerate([1.0, 0.45, 0.25, 0.12, 0.08, 0.04], start=1)
    )
    piano *= envelope(len(x), 0.004, 0.25)
    save_wav("piano_c4", piano)

    # PEHAR: tri sudijska zvižduka (kraj utakmice) i navijači
    save_wav("win", mix(2.2,
        (0.00, whistle(0.20), 0.6),
        (0.32, whistle(0.20), 0.6),
        (0.64, whistle(0.70), 0.6),
        (0.60, crowd(1.6, 350, 2800, 0.3), 0.45)))
