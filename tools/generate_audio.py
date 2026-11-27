"""Render original mono field-scene compositions using only the Python standard library."""
from array import array
import argparse
import math
from pathlib import Path
import random
import struct
import wave

RATE = 24_000
RAW = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"
TAU = math.tau


def mix(scene, start, clip, gain=1.0):
    offset = round(start * RATE)
    for i in range(min(len(clip), len(scene) - offset)):
        scene[offset + i] += clip[i] * gain


def strike(pitch, modes, seconds, glide=0):
    """Damped resonances, with a short attack to soften the transient."""
    clip = array("f")
    for i in range(round(seconds * RATE)):
        t = i / RATE
        phase = TAU * pitch * (t + glide * t * t)
        value = sum(a * math.sin(phase * ratio) * math.exp(-t / decay)
                    for ratio, a, decay in modes)
        clip.append(min(t / .003, 1) * value)
    return clip


def air(seconds, rng, cutoff, envelope):
    """Slowly moving noise floor. Interpolate the envelope between 20 ms blocks."""
    scene = array("f")
    value = 0.
    for block in range(seconds * 50):
        level = envelope(block / 50)
        delta = (envelope((block + 1) / 50) - level) / (RATE // 50)
        for _ in range(RATE // 50):
            value += cutoff * (rng.uniform(-1, 1) - value)
            scene.append(value * level)
            level += delta
    return scene


def pass_by(t, center, width):
    return math.exp(-((t - center) / width) ** 2)


def bicycle(seconds, rng):
    passes = (4, 20, 37, 58, 76)
    def street(t):
        return .20 + sum(.75 * pass_by(t, x, 3.5) for x in passes)
    scene = air(seconds, rng, .14, street)
    for n, center in enumerate(passes):
        pitch = rng.uniform(1150, 1520)
        for offset in ([-2.8, -2.34, 1.5] if n % 2 == 0 else [-.8, 1.1]):
            bell = strike(pitch - 10 * offset, [(1, .72, .55), (1.51, .38, .43),
                                               (2.27, .22, .25), (3.18, .07, .16)], 2.9)
            mix(scene, center + offset, bell, .50 + .16 * rng.random())
        # The pawls of a freewheel tick faster on approach, then slow as it passes.
        click = strike(560, [(1, .3, .005), (2.8, .5, .002)], .025)
        t = center - 3
        while t < center + 4:
            mix(scene, t, click, .36 * pass_by(t, center, 2))
            t += .053 + .006 * (t - center + 3)
    return scene


def coffee(seconds, rng):
    def pour(t):
        return .13 + .98 * pass_by(t, 6, 3) + .86 * pass_by(t, 43, 4)
    scene = air(seconds, rng, .23, pour)
    drops = [strike(540 + 48*n, [(1, .7, .021), (2.5, .20, .048)], .24, 3)
             for n in range(9)]
    t = .4
    while t < seconds:
        mix(scene, t, rng.choice(drops), rng.uniform(.38, .85))
        t += rng.uniform(.43, .80) / (.62 + .5 * math.cos(TAU*(t-7)/39))
    cup = strike(1370, [(1, .60, .18), (1.79, .32, .09), (2.62, .14, .08)], .95)
    for t in (2, 13, 13.21, 40, 52, 53.3, 79, 79.4):
        mix(scene, t, cup, rng.uniform(.28, .61))
    return scene


def fan(seconds, rng):
    def turn(t):
        return .55 + .27 * math.cos(TAU * t / 8.4) + .1 * math.cos(TAU * t / 31)
    scene = air(seconds, rng, .10, turn)
    phase = 0.
    for i in range(len(scene)):
        t = i / RATE
        phase += TAU * (91 + 4 * math.sin(TAU*t/53)) / RATE
        blades = .70 + .30 * math.cos(phase / 5)
        scene[i] += turn(t) * blades * (.19*math.sin(phase) + .08*math.sin(phase*2))
    creak = strike(430, [(1, .17, .065), (1.28, .13, .055)], .33, .5)
    for n in range(3, seconds, 8):
        mix(scene, n + rng.random(), creak, rng.uniform(.2, .58))
    return scene


def rain(seconds, rng):
    def shower(t):
        return .25 + .80 * pass_by(t, 32, 15) + .57 * pass_by(t, 76, 12)
    scene = air(seconds, rng, .42, shower)
    tin = [strike(470 + n*92, [(1, .65, .013), (1.58, .33, .025)], .13)
           for n in range(18)]
    gutter = strike(340, [(1, .62, .047), (2.26, .22, .035)], .24, 1.2)
    t = .04
    while t < seconds:
        mix(scene, t, rng.choice(tin), rng.uniform(.10, .55))
        t += rng.expovariate(13 + 37 * shower(t))
    t = .8
    while t < seconds:
        mix(scene, t, gutter, rng.uniform(.24, .53))
        t += rng.uniform(.55, 2.3)
    return scene


def river(seconds, rng):
    def wake(t):
        return (.5 - .5 * math.cos(TAU*t/3.35 + .9*math.sin(t*.17))) ** 2
    def wash(t):
        return .22 + wake(t) * (.52 + .9*pass_by(t, 54, 13))
    scene = air(seconds, rng, .055, wash)
    foam = air(seconds, rng, .38, lambda t: wash(t) * wake(t) * .44)
    for i in range(len(scene)):
        t = i / RATE
        ferry = .14 * pass_by(t, 39, 13)
        phase = TAU*(79*t + 4*math.sin(t*.10))
        scene[i] += foam[i] + ferry*(math.sin(phase) + .36*math.sin(phase*2))
    return scene


def crickets(seconds, rng):
    scene = air(seconds, rng, .075, lambda t: .20 + .11*math.cos(t*.29))
    for pitch, gain, spacing, start in [(3070, .35, .77, .5), (3620, .21, 1.17, 4),
                                        (2490, .13, 1.84, 12)]:
        length = .038
        pulse = [math.sin(math.pi*i/(length*RATE))**2 * math.sin(TAU*pitch*i/RATE)
                 for i in range(round(length*RATE))]
        t = start
        while t < seconds:
            level = gain*(.50 + .48*math.sin(t*.083 + start))
            for k in range(rng.randint(3, 6)):
                mix(scene, t+k*.056, pulse, level)
            t += spacing*rng.uniform(.8, 1.3)
    return scene


def dial_click():
    def impact(t):
        return (math.sin(TAU*870*t) + .34*math.sin(TAU*1580*t)) * math.exp(-t/.006)
    return [impact(i/RATE) + (.40*impact(i/RATE-.012) if i/RATE >= .012 else 0)
            for i in range(round(.064*RATE))]


def write_wav(file, samples, level, fade_seconds):
    peak = max(map(abs, samples))
    pcm = bytearray(2*len(samples))
    fade = round(fade_seconds * RATE)
    for i, value in enumerate(samples):
        edge = min(1, i/fade, (len(samples)-1-i)/fade)
        struct.pack_into("<h", pcm, 2*i, round(level*32767*value*edge/peak))
    with wave.open(str(file), "wb") as out:
        out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        out.writeframes(pcm)


SCENES = [
    ("bicycle_bell", 84, bicycle, .83),
    ("coffee_drips", 88, coffee, .77),
    ("noon_fan", 96, fan, .58),
    ("rain_on_tin", 108, rain, .78),
    ("river_water", 100, river, .79),
    ("night_crickets", 112, crickets, .55),
]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=RAW)
    destination = parser.parse_args().output
    destination.mkdir(parents=True, exist_ok=True)
    for index, (name, seconds, render, level) in enumerate(SCENES, 1):
        scene = render(seconds, random.Random(index * 10100 + 1))
        write_wav(destination / (name + ".wav"), scene, level, 1.2)
        print(f"{name}: {seconds}s", flush=True)
    write_wav(destination / "dial_click.wav", dial_click(), .33, .001)
