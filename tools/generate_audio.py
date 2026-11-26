"""Synthesize six exhibition previews and the radio control sound as 24 kHz mono PCM WAV files."""
import math
import random
import struct
import wave
from pathlib import Path

RATE = 24_000
SECONDS = 8
FRAMES = RATE * SECONDS
SEED = 40401
RAW = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"


def bicycle_bell():
    samples = [0.0] * FRAMES
    modes = [(1450, 1.0, 0.68), (2184, 0.45, 0.46), (3220, 0.30, 0.29)]
    for start, gain in [(0.45, 1.0), (3.05, 0.91)]:
        offset = round(start * RATE)
        for i in range(round(4.3 * RATE)):
            t = i / RATE
            ring = sum(level * math.sin(math.tau * hz * t) * math.exp(-t / decay)
                       for hz, level, decay in modes)
            samples[offset + i] += gain * min(t / 0.004, 1.0) * ring
    return samples


def rain_on_tin():
    rng = random.Random(SEED)
    samples = [0.0] * FRAMES
    # Each impact excites two tin resonances over a diffuse patter.
    start = 0.0
    while start < SECONDS:
        offset = int(start * RATE)
        pitch = rng.uniform(550, 2400)
        gain = rng.uniform(0.12, 0.8)
        decay = rng.uniform(0.006, 0.023)
        for i in range(min(int(5 * decay * RATE), FRAMES - offset)):
            t = i / RATE
            ping = math.sin(math.tau * pitch * t) + 0.44 * math.sin(math.tau * pitch * 1.58 * t)
            samples[offset + i] += gain * ping * math.exp(-t / decay)
        start += rng.expovariate(48 + 14 * math.sin(start * 1.9))
    hiss = 0.0
    for i in range(FRAMES):
        hiss = 0.65 * hiss + 0.35 * rng.uniform(-1, 1)
        samples[i] += 0.26 * hiss
    return samples


def coffee_drips():
    rng = random.Random(20201)
    samples = [0.0] * FRAMES
    start = 0.35
    while start < SECONDS:
        offset = round(start * RATE)
        pitch = rng.uniform(630, 910)
        gain = rng.uniform(0.65, 1.0)
        for i in range(min(round(0.25 * RATE), FRAMES - offset)):
            t = i / RATE
            # The bubble rises in pitch, followed by a short porcelain resonance.
            bubble = math.sin(math.tau * pitch * (t + 3 * t * t)) * math.exp(-55 * t)
            cup = 0.35 * math.sin(math.tau * 1820 * t) * math.exp(-24 * t)
            samples[offset + i] += gain * min(t / 0.002, 1) * (bubble + cup)
        start += rng.uniform(0.48, 0.91)
    return samples


def noon_fan():
    rng = random.Random(30301)
    samples = []
    air = 0.0
    for i in range(FRAMES):
        t = i / RATE
        air += 0.09 * (rng.uniform(-1, 1) - air)
        blades = 0.7 + 0.3 * math.cos(math.tau * 18 * t)
        motor = math.sin(math.tau * 105 * t) + 0.32 * math.sin(math.tau * 210 * t)
        samples.append(blades * (0.21 * motor + air))
    return samples


def river_water():
    rng = random.Random(50501)
    samples = []
    swell = foam = 0.0
    for i in range(FRAMES):
        t = i / RATE
        wavelet = (0.5 - 0.5 * math.cos(math.tau * t / 2.6)) ** 2
        swell += 0.035 * (rng.uniform(-1, 1) - swell)
        foam += 0.29 * (rng.uniform(-1, 1) - foam)
        samples.append((0.22 + wavelet) * swell + 0.35 * wavelet ** 3 * foam)
    return samples


def night_crickets():
    rng = random.Random(60601)
    samples = [0.0] * FRAMES
    start = 0.25
    while start < SECONDS:
        pitch = rng.uniform(3380, 3630)
        for pulse in range(rng.randint(3, 5)):
            offset = round((start + pulse * 0.052) * RATE)
            for i in range(min(round(0.034 * RATE), FRAMES - offset)):
                t = i / RATE
                envelope = math.sin(math.pi * t / 0.034) ** 2
                samples[offset + i] += envelope * math.sin(math.tau * pitch * t)
        start += rng.uniform(0.59, 0.95)
    return samples


def dial_click():
    # A short double impact and a damped wooden case resonance.
    def impact(age):
        ring = math.sin(math.tau * 870 * age) + 0.34 * math.sin(math.tau * 1580 * age)
        return ring * math.exp(-age / 0.006)

    samples = []
    for i in range(round(0.064 * RATE)):
        t = i / RATE
        samples.append(impact(t) + (0.40 * impact(t - 0.012) if t >= 0.012 else 0))
    return samples


def write_wav(filename, samples, level=0.76, fade_seconds=0.06):
    peak = max(abs(value) for value in samples)
    pcm = bytearray(2 * len(samples))
    fade_frames = round(fade_seconds * RATE)
    for i, value in enumerate(samples):
        fade = min(1.0, i / fade_frames, (len(samples) - 1 - i) / fade_frames)
        struct.pack_into("<h", pcm, 2 * i, round(level * 32767 * value * fade / peak))
    with wave.open(str(RAW / filename), "wb") as output:
        output.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        output.writeframes(pcm)


if __name__ == "__main__":
    RAW.mkdir(parents=True, exist_ok=True)
    write_wav("bicycle_bell.wav", bicycle_bell())
    write_wav("coffee_drips.wav", coffee_drips())
    write_wav("noon_fan.wav", noon_fan(), level=0.44)
    write_wav("rain_on_tin.wav", rain_on_tin())
    write_wav("river_water.wav", river_water())
    write_wav("night_crickets.wav", night_crickets(), level=0.40)
    write_wav("dial_click.wav", dial_click(), level=0.33, fade_seconds=0.001)
