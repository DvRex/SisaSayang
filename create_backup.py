#!/usr/bin/env python3
import os
import shutil
import time

SRC_DIR = r"E:\Project Android Studio\SisaSayang"
BACKUP_BASE = r"E:\Project Android Studio"
TIMESTAMP = time.strftime("%Y%m%d_%H%M%S")
BACKUP_DIR = os.path.join(BACKUP_BASE, f"SisaSayang_Backup_{TIMESTAMP}")

print(f"Creating project backup from: {SRC_DIR}")
print(f"Destination backup directory: {BACKUP_DIR}")

# Exclude heavy transient caches that can be regenerated
IGNORE_PATTERNS = shutil.ignore_patterns(
    ".gradle",
    "build",
    "app/build",
    "node_modules",
    "promo-video/node_modules",
    ".kotlin"
)

def copy_project():
    os.makedirs(BACKUP_DIR, exist_ok=True)
    for item in os.listdir(SRC_DIR):
        src_item = os.path.join(SRC_DIR, item)
        dst_item = os.path.join(BACKUP_DIR, item)
        
        # Skip top-level transient build folders
        if item in [".gradle", "build", ".kotlin"]:
            print(f"  [Skip transient cache] {item}")
            continue
            
        if os.path.isdir(src_item):
            if item == "app":
                # Copy app but skip app/build
                shutil.copytree(src_item, dst_item, ignore=shutil.ignore_patterns("build"))
                print(f"  [Copied directory] {item} (excluding app/build)")
            elif item == "promo-video":
                # Copy promo-video but skip node_modules
                shutil.copytree(src_item, dst_item, ignore=shutil.ignore_patterns("node_modules"))
                print(f"  [Copied directory] {item} (excluding node_modules)")
            else:
                shutil.copytree(src_item, dst_item)
                print(f"  [Copied directory] {item}")
        else:
            shutil.copy2(src_item, dst_item)
            print(f"  [Copied file] {item}")

    print(f"\n[SUCCESS] Backup completed successfully at: {BACKUP_DIR}")
    # Verify file count
    count = sum([len(files) for r, ds, files in os.walk(BACKUP_DIR)])
    print(f"Total files in backup: {count}")
    return BACKUP_DIR

if __name__ == "__main__":
    copy_project()
