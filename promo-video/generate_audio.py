# generate_audio.py — Procedural Audio Synthesis Engine for SisaSayang Promo Video
# Synthesizes original 48kHz 16-bit stereo PCM BGM and sound effects using NumPy and Wave.

import numpy as np
import wave
import os
import shutil

SAMPLE_RATE = 48000
TOTAL_DURATION = 33.0  # seconds
TOTAL_SAMPLES = int(SAMPLE_RATE * TOTAL_DURATION)

OUT_DIR_PUBLIC = os.path.join(os.path.dirname(__file__), "public", "audio")
OUT_DIR_SRC = os.path.join(os.path.dirname(__file__), "src", "audio")
os.makedirs(OUT_DIR_PUBLIC, exist_ok=True)
os.makedirs(OUT_DIR_SRC, exist_ok=True)

def save_wav(filename, left_channel, right_channel=None):
    """Save float32 array (-1.0 to 1.0) as 16-bit stereo WAV."""
    if right_channel is None:
        right_channel = left_channel
    
    # Peak normalization to prevent clipping (target -1.0 dB headroom = 0.89)
    peak = max(np.max(np.abs(left_channel)), np.max(np.abs(right_channel)))
    if peak > 0:
        target_peak = 0.88
        scale = target_peak / max(peak, target_peak)
        left = left_channel * scale
        right = right_channel * scale
    else:
        left = left_channel
        right = right_channel
        
    left_int16 = np.int16(np.clip(left, -1.0, 1.0) * 32767)
    right_int16 = np.int16(np.clip(right, -1.0, 1.0) * 32767)
    stereo = np.empty((left_int16.size * 2,), dtype=np.int16)
    stereo[0::2] = left_int16
    stereo[1::2] = right_int16
    
    pub_path = os.path.join(OUT_DIR_PUBLIC, filename)
    src_path = os.path.join(OUT_DIR_SRC, filename)
    
    for path in [pub_path, src_path]:
        with wave.open(path, "wb") as wf:
            wf.setnchannels(2)
            wf.setsampwidth(2)
            wf.setframerate(SAMPLE_RATE)
            wf.writeframes(stereo.tobytes())
            
    print(f"  Generated {filename}: {len(left)/SAMPLE_RATE:.2f}s ({len(left)} samples)")

print("Synthesizing SisaSayang Sound Effects...")

# 1. Subtle Wood/Sticker Pop (sfx_pop_sticker.wav)
# Fast frequency drop 900Hz -> 320Hz with quick exponential decay
dur_pop = 0.08
t_pop = np.linspace(0, dur_pop, int(SAMPLE_RATE * dur_pop), endpoint=False)
freq_pop = 950 * np.exp(-t_pop * 35) + 320
phase_pop = 2 * np.pi * np.cumsum(freq_pop) / SAMPLE_RATE
env_pop = np.exp(-t_pop * 60)
pop_left = np.sin(phase_pop) * env_pop
save_wav("sfx_pop_sticker.wav", pop_left)

# 2. Light Bright Bubble Pop (sfx_pop_light.wav)
# Higher cheerful pop 1400Hz -> 580Hz
dur_pop2 = 0.06
t_pop2 = np.linspace(0, dur_pop2, int(SAMPLE_RATE * dur_pop2), endpoint=False)
freq_pop2 = 1450 * np.exp(-t_pop2 * 45) + 580
phase_pop2 = 2 * np.pi * np.cumsum(freq_pop2) / SAMPLE_RATE
env_pop2 = np.exp(-t_pop2 * 75)
pop2_left = np.sin(phase_pop2) * env_pop2
save_wav("sfx_pop_light.wav", pop2_left)

# 3. Soft Transition Whoosh (sfx_whoosh.wav)
# Bandpass swept pink noise with bell envelope
dur_wh = 0.40
t_wh = np.linspace(0, dur_wh, int(SAMPLE_RATE * dur_wh), endpoint=False)
noise = np.random.normal(0, 1, len(t_wh))
# Modulate noise with dynamic frequency sweep
center_freq = 300 + 1400 * np.sin(np.pi * t_wh / dur_wh)
wh_env = np.sin(np.pi * t_wh / dur_wh) ** 2.2
# Simple pseudo-bandpass via modulated sine carrier
carrier = np.sin(2 * np.pi * center_freq * t_wh)
whoosh_left = (noise * 0.4 + carrier * 0.6) * wh_env
whoosh_right = (np.roll(noise, 20) * 0.4 + carrier * 0.6) * wh_env
save_wav("sfx_whoosh.wav", whoosh_left, whoosh_right)

# 4. Ascending Whoosh (sfx_whoosh_up.wav) - for phone mockup entrance
dur_whu = 0.55
t_whu = np.linspace(0, dur_whu, int(SAMPLE_RATE * dur_whu), endpoint=False)
noise_u = np.random.normal(0, 1, len(t_whu))
freq_u = 220 + 1600 * (t_whu / dur_whu) ** 2
env_u = np.sin(np.pi * (t_whu / dur_whu) ** 0.8) ** 2
carrier_u = np.sin(2 * np.pi * freq_u * t_whu)
save_wav("sfx_whoosh_up.wav", (noise_u * 0.35 + carrier_u * 0.65) * env_u)

# 5. Shimmering Sparkle Chime (sfx_sparkle.wav)
# Cluster of high bells (C7, E7, G7, B7) with micro staggered delays
dur_sp = 0.85
t_sp = np.linspace(0, dur_sp, int(SAMPLE_RATE * dur_sp), endpoint=False)
sparkle_left = np.zeros_like(t_sp)
sparkle_right = np.zeros_like(t_sp)
bell_freqs = [2093.0, 2637.0, 3136.0, 3951.0, 4186.0]
delays = [0.0, 0.04, 0.09, 0.15, 0.22]
for i, (f, d) in enumerate(zip(bell_freqs, delays)):
    d_samp = int(d * SAMPLE_RATE)
    sub_t = t_sp[d_samp:] - d
    bell = (np.sin(2 * np.pi * f * sub_t) + 0.3 * np.sin(4 * np.pi * f * sub_t)) * np.exp(-sub_t * 8.5)
    pan = (i / len(bell_freqs)) # left to right
    sparkle_left[d_samp:] += bell * (1.0 - pan * 0.7)
    sparkle_right[d_samp:] += bell * (0.3 + pan * 0.7)
save_wav("sfx_sparkle.wav", sparkle_left, sparkle_right)

# 6. Tactile Smartphone UI Click (sfx_ui_click.wav)
# Organic short woodblock tap
dur_click = 0.045
t_click = np.linspace(0, dur_click, int(SAMPLE_RATE * dur_click), endpoint=False)
click = (np.sin(2 * np.pi * 1850 * t_click) * 0.6 + np.sin(2 * np.pi * 3200 * t_click) * 0.4) * np.exp(-t_click * 120)
save_wav("sfx_ui_click.wav", click)

# 7. Recipe Match Two-Tone Chime (sfx_recipe_match.wav)
# Cheerful affirmative upward chime (E6 1318Hz -> G6 1568Hz)
dur_ch = 0.60
t_ch = np.linspace(0, dur_ch, int(SAMPLE_RATE * dur_ch), endpoint=False)
chime = np.zeros_like(t_ch)
# Note 1: E6
t1 = t_ch[t_ch < 0.12]
chime[:len(t1)] += (np.sin(2 * np.pi * 1318.5 * t1) + 0.2 * np.sin(4 * np.pi * 1318.5 * t1)) * np.exp(-t1 * 12)
# Note 2: G6
t2 = t_ch[t_ch >= 0.10] - 0.10
chime[len(t_ch) - len(t2):] += (np.sin(2 * np.pi * 1567.98 * t2) + 0.25 * np.sin(4 * np.pi * 1567.98 * t2)) * np.exp(-t2 * 8)
save_wav("sfx_recipe_match.wav", chime)

# 8. Magic Burst (sfx_magic_burst.wav) - 8 sparkle burst in Scene 5
# Sub bloom + multi-bell explosion + golden sparkle tail
dur_mb = 1.2
t_mb = np.linspace(0, dur_mb, int(SAMPLE_RATE * dur_mb), endpoint=False)
sub_bloom = np.sin(2 * np.pi * 75 * t_mb) * np.exp(-t_mb * 5.0) * 0.7
burst_left = sub_bloom.copy()
burst_right = sub_bloom.copy()
burst_freqs = [1568, 1975, 2349, 2793, 3136, 3520, 3951, 4698]
for i, f in enumerate(burst_freqs):
    t_del = i * 0.025
    d_samp = int(t_del * SAMPLE_RATE)
    st = t_mb[d_samp:] - t_del
    spark = np.sin(2 * np.pi * f * st) * np.exp(-st * 6.0)
    pan = i / len(burst_freqs)
    burst_left[d_samp:] += spark * (1.1 - pan * 0.8)
    burst_right[d_samp:] += spark * (0.3 + pan * 0.8)
save_wav("sfx_magic_burst.wav", burst_left, burst_right)

# 9. Final Resonant Bell Chord (sfx_final_bell.wav)
# Warm G-Major bell chord (G4, B4, D5, G5) with lush sustain
dur_fb = 2.4
t_fb = np.linspace(0, dur_fb, int(SAMPLE_RATE * dur_fb), endpoint=False)
final_left = np.zeros_like(t_fb)
final_right = np.zeros_like(t_fb)
chord_notes = [392.0, 493.88, 587.33, 783.99, 987.77]
for idx, f in enumerate(chord_notes):
    shimmer = np.sin(2 * np.pi * f * t_fb) + 0.3 * np.sin(4 * np.pi * f * t_fb) + 0.1 * np.sin(6 * np.pi * f * t_fb)
    env = np.exp(-t_fb * 1.8)
    pan = idx / (len(chord_notes) - 1)
    final_left += shimmer * env * (1.0 - pan * 0.6)
    final_right += shimmer * env * (0.4 + pan * 0.6)
save_wav("sfx_final_bell.wav", final_left, final_right)

print("\nSynthesizing Full Background Music Track (33.0s, 110 BPM)...")

# -------------------------------------------------------------
# BGM Track Synthesis: Upbeat, warm, indie/electronic instrumental
# Key: G Major / E Minor. Tempo: 110 BPM.
# -------------------------------------------------------------
BPM = 110
BEAT_DUR = 60.0 / BPM  # 0.54545s
BAR_DUR = BEAT_DUR * 4 # 2.1818s
bgm_left = np.zeros(TOTAL_SAMPLES, dtype=np.float64)
bgm_right = np.zeros(TOTAL_SAMPLES, dtype=np.float64)

# Chord progression mapping (15 bars total)
# Chords: Gmaj7, Em7, Cmaj7, D7
CHORD_PROG = [
    # Bar 0, 1, 2 (Scene 1: 0.0s - 6.0s)
    ("G", [196.0, 246.94, 293.66, 392.0, 493.88]),    # G3, B3, D4, G4, B4
    ("Em", [164.81, 246.94, 329.63, 392.0, 587.33]),  # E3, B3, E4, G4, D5
    ("C", [130.81, 261.63, 329.63, 392.0, 493.88]),   # C3, C4, E4, G4, B4
    # Bar 3, 4, 5 (Scene 2: 6.0s - 12.0s) - Groove starts!
    ("D", [146.83, 293.66, 369.99, 440.0, 587.33]),   # D3, D4, F#4, A4, D5
    ("G", [196.0, 293.66, 392.0, 493.88, 587.33]),
    ("Em", [164.81, 246.94, 329.63, 392.0, 493.88]),
    # Bar 6, 7, 8 (Scene 3: 12.0s - 19.0s) - App exploration
    ("C", [130.81, 261.63, 329.63, 392.0, 523.25]),
    ("D", [146.83, 293.66, 369.99, 440.0, 587.33]),
    ("G", [196.0, 293.66, 392.0, 493.88, 587.33]),
    # Bar 9, 10, 11 (Scene 4: 19.0s - 26.0s) - Rescue meal excitement
    ("Em", [164.81, 246.94, 329.63, 392.0, 587.33]),
    ("C", [130.81, 261.63, 329.63, 392.0, 493.88]),
    ("D", [146.83, 293.66, 369.99, 440.0, 587.33]),
    # Bar 12, 13, 14 (Scene 5: 26.0s - 33.0s) - Grand finale & resolution
    ("G", [196.0, 293.66, 392.0, 493.88, 587.33]),
    ("C", [130.81, 261.63, 329.63, 392.0, 523.25]),
    ("G_final", [98.0, 196.0, 293.66, 392.0, 493.88, 587.33, 783.99]), # Full resonant G resolution
]

# Drum Generator Functions
def add_kick(start_time, velocity=0.8):
    idx = int(start_time * SAMPLE_RATE)
    dur = 0.22
    length = int(dur * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, dur, length, endpoint=False)
    # Pitch envelope: 130Hz -> 48Hz
    f = 135 * np.exp(-t * 28) + 48
    phase = 2 * np.pi * np.cumsum(f) / SAMPLE_RATE
    env = np.exp(-t * 18)
    sig = np.sin(phase) * env * velocity
    # Soft saturation
    sig = np.tanh(sig * 1.4) * 0.75
    bgm_left[idx:idx+length] += sig
    bgm_right[idx:idx+length] += sig

def add_snare(start_time, velocity=0.65):
    idx = int(start_time * SAMPLE_RATE)
    dur = 0.16
    length = int(dur * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, dur, length, endpoint=False)
    # Tonal body (240Hz) + snappy noise
    body = np.sin(2 * np.pi * 240 * t) * np.exp(-t * 30) * 0.4
    noise = np.random.normal(0, 1, length) * np.exp(-t * 24) * 0.6
    sig = (body + noise) * velocity
    bgm_left[idx:idx+length] += sig * 0.95
    bgm_right[idx:idx+length] += sig * 1.05

def add_shaker(start_time, velocity=0.25, pan=0.3):
    idx = int(start_time * SAMPLE_RATE)
    dur = 0.07
    length = int(dur * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, dur, length, endpoint=False)
    noise = np.random.normal(0, 1, length)
    # High frequency accent
    hpf = noise - np.roll(noise, 1)
    env = np.sin(np.pi * t / dur) ** 2
    sig = hpf * env * velocity
    bgm_left[idx:idx+length] += sig * (1.0 - pan)
    bgm_right[idx:idx+length] += sig * (1.0 + pan)

def add_rhodes_chord(start_time, freqs, duration=1.8, velocity=0.32, pan_spread=0.4):
    idx = int(start_time * SAMPLE_RATE)
    length = int(duration * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, duration, length, endpoint=False)
    
    for i, f in enumerate(freqs):
        pan = (i / max(1, len(freqs) - 1) - 0.5) * pan_spread
        # Rhodes tone: fundamental + warm 2nd harmonic + gentle bell 3rd
        tone = (np.sin(2 * np.pi * f * t) +
                0.35 * np.sin(4 * np.pi * f * t) * np.exp(-t * 3) +
                0.12 * np.sin(6 * np.pi * f * t) * np.exp(-t * 6))
        # Tremolo / vibrato
        tremolo = 1.0 + 0.08 * np.sin(2 * np.pi * 5.0 * t)
        env = (1.0 - np.exp(-t * 60)) * np.exp(-t * (1.4 if f > 300 else 0.9))
        sig = tone * tremolo * env * velocity
        bgm_left[idx:idx+length] += sig * (1.0 - pan)
        bgm_right[idx:idx+length] += sig * (1.0 + pan)

def add_kalimba_note(start_time, freq, duration=0.6, velocity=0.28, pan=0.0):
    idx = int(start_time * SAMPLE_RATE)
    length = int(duration * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, duration, length, endpoint=False)
    # Wood/metal tine pluck: sine + sharp high harmonic ping
    tone = np.sin(2 * np.pi * freq * t) + 0.45 * np.sin(2 * np.pi * freq * 2.76 * t) * np.exp(-t * 40)
    env = np.exp(-t * 5.5)
    sig = tone * env * velocity
    bgm_left[idx:idx+length] += sig * (1.0 - pan * 0.5)
    bgm_right[idx:idx+length] += sig * (1.0 + pan * 0.5)

def add_bass_note(start_time, freq, duration=0.5, velocity=0.45):
    idx = int(start_time * SAMPLE_RATE)
    length = int(duration * SAMPLE_RATE)
    if idx + length >= TOTAL_SAMPLES:
        length = TOTAL_SAMPLES - idx
    t = np.linspace(0, duration, length, endpoint=False)
    # Smooth warm electric bass
    tone = (np.sin(2 * np.pi * freq * t) +
            0.4 * np.sin(4 * np.pi * freq * t) +
            0.15 * np.sin(6 * np.pi * freq * t))
    env = (1.0 - np.exp(-t * 70)) * np.exp(-t * 2.8)
    sig = np.tanh(tone * 1.2) * env * velocity
    bgm_left[idx:idx+length] += sig
    bgm_right[idx:idx+length] += sig

# -------------------------------------------------------------
# Arrange the Track Across the 33 Seconds (15 Bars)
# -------------------------------------------------------------
print("  Arranging harmonic chords and bassline...")
for bar_idx, (chord_name, freqs) in enumerate(CHORD_PROG):
    bar_time = bar_idx * BAR_DUR
    if bar_time >= TOTAL_DURATION:
        break
        
    # Rhodes Chord on beat 1
    chord_dur = BAR_DUR * (2.5 if "final" in chord_name else 1.2)
    chord_vel = 0.38 if "final" in chord_name else (0.24 if bar_idx < 3 else 0.32)
    add_rhodes_chord(bar_time, freqs, duration=chord_dur, velocity=chord_vel)
    
    # Second syncopated chord on beat 3.5 in active sections
    if 3 <= bar_idx < 13:
        add_rhodes_chord(bar_time + BEAT_DUR * 2.5, freqs[1:], duration=BEAT_DUR * 1.2, velocity=0.22)

    # Bassline (enters at Bar 3 / Scene 2)
    if bar_idx >= 3:
        root_freq = freqs[0]
        # Groove: beat 1, beat 2.5, beat 4
        add_bass_note(bar_time, root_freq, duration=BEAT_DUR * 0.9, velocity=0.42)
        add_bass_note(bar_time + BEAT_DUR * 1.5, root_freq * 1.25, duration=BEAT_DUR * 0.7, velocity=0.35)
        add_bass_note(bar_time + BEAT_DUR * 2.5, root_freq, duration=BEAT_DUR * 0.8, velocity=0.40)
        add_bass_note(bar_time + BEAT_DUR * 3.5, root_freq * 1.5, duration=BEAT_DUR * 0.5, velocity=0.32)

print("  Arranging drum grooves and percussion...")
for bar_idx in range(len(CHORD_PROG)):
    bar_time = bar_idx * BAR_DUR
    if bar_time >= TOTAL_DURATION - 2.0:
        break
        
    # Shaker pattern (continuous 16th notes with groove)
    for sixteenth in range(16):
        t_shake = bar_time + sixteenth * (BEAT_DUR / 4)
        if t_shake >= TOTAL_DURATION - 2.5:
            break
        # Dynamic accent on downbeats and offbeats
        vel = 0.22 if sixteenth % 4 == 2 else 0.12
        pan = 0.25 if sixteenth % 2 == 0 else -0.25
        if bar_idx >= 1: # Shaker starts bar 1
            add_shaker(t_shake, velocity=vel, pan=pan)

    # Drum Kit (Kick & Snare): Enters with energy at Bar 3 (Scene 2, 6.0s)
    if 3 <= bar_idx < 13:
        # Four-on-the-floor inspired playful indie kick: beats 1, 2.5, 3
        add_kick(bar_time, velocity=0.75)
        add_kick(bar_time + BEAT_DUR * 1.5, velocity=0.58)
        add_kick(bar_time + BEAT_DUR * 2.0, velocity=0.70)
        
        # Snare / rimshot on beats 2 and 4
        add_snare(bar_time + BEAT_DUR * 1.0, velocity=0.62)
        add_snare(bar_time + BEAT_DUR * 3.0, velocity=0.68)
    elif bar_idx >= 13: # Outro half-time kick
        add_kick(bar_time, velocity=0.65)
        add_snare(bar_time + BEAT_DUR * 2.0, velocity=0.55)

print("  Arranging playful Kalimba & Bell melodies...")
# Playful syncopated kalimba melodies that dance across the scenes
MELODIES = [
    # Scene 1: gentle introductory motif
    (0.5, 587.33, 0.2), (1.1, 783.99, 0.22), (1.6, 659.25, 0.2), (2.7, 587.33, 0.2), (3.3, 493.88, 0.22), (4.4, 587.33, 0.24),
    # Scene 2: lively brand reveal melody
    (6.5, 783.99, 0.26), (6.8, 880.0, 0.24), (7.1, 987.77, 0.28), (7.9, 1174.66, 0.3), (8.7, 987.77, 0.25), (9.8, 880.0, 0.26), (10.9, 783.99, 0.28),
    # Scene 3: bright pantry exploration melody
    (12.5, 587.33, 0.24), (13.1, 659.25, 0.25), (13.6, 783.99, 0.26), (14.2, 987.77, 0.28), (15.3, 880.0, 0.25), (16.4, 783.99, 0.26), (17.5, 987.77, 0.28),
    # Scene 4: quick rescue culinary hooks
    (19.6, 987.77, 0.28), (20.2, 1174.66, 0.30), (20.7, 1318.5, 0.32), (21.8, 1174.66, 0.28), (22.9, 987.77, 0.26), (24.0, 880.0, 0.28), (25.1, 783.99, 0.26),
    # Scene 5: celebratory resolving bells
    (26.7, 783.99, 0.30), (27.3, 987.77, 0.32), (27.8, 1174.66, 0.34), (28.9, 1567.98, 0.36), (30.0, 1174.66, 0.28), (30.8, 783.99, 0.25)
]
for (t_note, freq, vel) in MELODIES:
    if t_note < TOTAL_DURATION:
        pan = np.sin(t_note * 1.5) * 0.4
        add_kalimba_note(t_note, freq, duration=0.7, velocity=vel, pan=pan)

# Smooth master envelope: 1.0s gentle fade in, 2.5s gentle fade out
fade_in_samples = int(SAMPLE_RATE * 1.0)
fade_out_samples = int(SAMPLE_RATE * 2.8)
master_env = np.ones(TOTAL_SAMPLES, dtype=np.float64)
master_env[:fade_in_samples] = np.linspace(0, 1, fade_in_samples) ** 1.5
master_env[-fade_out_samples:] = np.linspace(1, 0, fade_out_samples) ** 1.8

bgm_left *= master_env
bgm_right *= master_env

save_wav("bgm.wav", bgm_left, bgm_right)
print("\nAll audio assets successfully synthesized into public/audio and src/audio!")
