#!/usr/bin/env python3
"""
Monaco Editor Setup Script for VibeCode
Downloads and extracts Monaco Editor to the assets directory.

Usage:
    python scripts/setup_monaco.py
"""

import os
import sys
import urllib.request
import tarfile
import shutil
import tempfile

MONACO_VERSION = "0.52.2"
MONACO_URL = f"https://registry.npmjs.org/monaco-editor/-/monaco-editor-{MONACO_VERSION}.tgz"
ASSETS_DIR = os.path.join("app", "src", "main", "assets", "monaco", "monaco-editor")


def main():
    print(f"🚀 VibeCode Monaco Editor Setup")
    print(f"   Version: {MONACO_VERSION}")
    print(f"   Target:  {ASSETS_DIR}")
    print()

    # Check if already exists
    loader_path = os.path.join(ASSETS_DIR, "min", "vs", "loader.js")
    if os.path.exists(loader_path):
        print("✅ Monaco Editor is already installed!")
        print(f"   Found: {loader_path}")
        response = input("   Re-download? (y/N): ").strip().lower()
        if response != 'y':
            return

    # Create temp directory
    with tempfile.TemporaryDirectory() as tmpdir:
        tgz_path = os.path.join(tmpdir, "monaco-editor.tgz")

        # Download
        print(f"📥 Downloading Monaco Editor v{MONACO_VERSION}...")
        try:
            urllib.request.urlretrieve(MONACO_URL, tgz_path)
            file_size = os.path.getsize(tgz_path)
            print(f"   Downloaded: {file_size / (1024 * 1024):.1f} MB")
        except Exception as e:
            print(f"❌ Download failed: {e}")
            sys.exit(1)

        # Extract
        print("📦 Extracting...")
        extract_dir = os.path.join(tmpdir, "extracted")
        os.makedirs(extract_dir, exist_ok=True)

        try:
            with tarfile.open(tgz_path, "r:gz") as tar:
                tar.extractall(extract_dir)
        except Exception as e:
            print(f"❌ Extraction failed: {e}")
            sys.exit(1)

        # Find the min directory
        package_dir = os.path.join(extract_dir, "package")
        min_dir = os.path.join(package_dir, "min")

        if not os.path.exists(min_dir):
            print(f"❌ Could not find 'min' directory in extracted package")
            sys.exit(1)

        # Copy to assets
        print(f"📁 Copying to {ASSETS_DIR}...")

        # Remove existing if present
        if os.path.exists(ASSETS_DIR):
            shutil.rmtree(ASSETS_DIR)

        # Create parent directory
        os.makedirs(os.path.dirname(ASSETS_DIR), exist_ok=True)

        # Copy the entire min directory structure
        target_min = os.path.join(ASSETS_DIR, "min")
        shutil.copytree(min_dir, target_min)

        # Verify
        if os.path.exists(loader_path):
            # Count files
            file_count = sum(len(files) for _, _, files in os.walk(ASSETS_DIR))
            total_size = sum(
                os.path.getsize(os.path.join(dirpath, f))
                for dirpath, _, filenames in os.walk(ASSETS_DIR)
                for f in filenames
            )

            print()
            print(f"✅ Monaco Editor v{MONACO_VERSION} installed successfully!")
            print(f"   Files: {file_count}")
            print(f"   Size:  {total_size / (1024 * 1024):.1f} MB")
            print(f"   Path:  {ASSETS_DIR}")
        else:
            print(f"❌ Installation verification failed!")
            print(f"   Expected: {loader_path}")
            sys.exit(1)


if __name__ == "__main__":
    main()
