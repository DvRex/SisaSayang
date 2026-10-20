#!/usr/bin/env python3
import os
import urllib.request
import zipfile

URL = "https://github.com/git-for-windows/git/releases/download/v2.56.0.windows.2/MinGit-2.56.0.2-64-bit.zip"
TARGET_DIR = r"E:\opt\git"
ZIP_PATH = r"E:\opt\mingit.zip"

os.makedirs(r"E:\opt", exist_ok=True)

print(f"Downloading MinGit from {URL}...")
req = urllib.request.Request(URL, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req) as resp, open(ZIP_PATH, "wb") as out:
    total = int(resp.headers.get("content-length", 0))
    downloaded = 0
    chunk_size = 1024 * 1024
    while True:
        chunk = resp.read(chunk_size)
        if not chunk:
            break
        out.write(chunk)
        downloaded += len(chunk)
        if total:
            print(f"  {downloaded / 1024 / 1024:.1f} MB / {total / 1024 / 1024:.1f} MB ({downloaded / total * 100:.0f}%)", end="\r")

print(f"\nExtracting to {TARGET_DIR}...")
os.makedirs(TARGET_DIR, exist_ok=True)
with zipfile.ZipFile(ZIP_PATH, "r") as z:
    z.extractall(TARGET_DIR)

if os.path.exists(ZIP_PATH):
    os.remove(ZIP_PATH)

git_exe = os.path.join(TARGET_DIR, "cmd", "git.exe")
print(f"MinGit ready at: {git_exe}")
print("Exists:", os.path.exists(git_exe))
