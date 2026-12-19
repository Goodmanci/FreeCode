#!/usr/bin/env bash
# Restores the Linux VM's Android toolchain (JDK 17, Gradle 8.2, Android SDK) in ~1 minute.
# The VM is ephemeral, so everything goes outside the project in /home/ubuntu/tools and is
# re-fetched on demand. Only what is needed to COMPILE is installed by default; pass
# --with-emulator to also install the emulator + AOSP ATD API 33 system image (~5 GB).
#
# Usage:  scripts/vm-bootstrap.sh [--with-emulator]
set -euo pipefail

TOOLS=${TOOLS:-/home/ubuntu/tools}
SDK=$TOOLS/android-sdk
JDK_HOME=/usr/lib/jvm/java-17-openjdk-amd64
CMDLINE_URL=https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
GRADLE_URL=https://services.gradle.org/distributions/gradle-8.2-bin.zip
WITH_EMULATOR=0
[ "${1:-}" = "--with-emulator" ] && WITH_EMULATOR=1

mkdir -p "$TOOLS"
cd "$TOOLS"

if [ ! -x "$JDK_HOME/bin/javac" ]; then
  export DEBIAN_FRONTEND=noninteractive
  sudo apt-get update -qq
  sudo apt-get install -y -qq openjdk-17-jdk-headless
fi
export JAVA_HOME=$JDK_HOME

if [ ! -x "$TOOLS/gradle-8.2/bin/gradle" ]; then
  curl -sSL -o gradle-8.2-bin.zip "$GRADLE_URL"
  unzip -q -o gradle-8.2-bin.zip
  rm -f gradle-8.2-bin.zip
fi

if [ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]; then
  curl -sSL -o cmdline-tools.zip "$CMDLINE_URL"
  mkdir -p "$SDK/cmdline-tools"
  unzip -q -o cmdline-tools.zip -d "$SDK/cmdline-tools"
  mv -f "$SDK/cmdline-tools/cmdline-tools" "$SDK/cmdline-tools/latest"
  rm -f cmdline-tools.zip
fi

if [ ! -d "$SDK/platforms/android-34" ] || [ ! -d "$SDK/build-tools/34.0.0" ]; then
  export ANDROID_HOME=$SDK
  # `yes` gets SIGPIPE when sdkmanager stops reading; keep that from failing the script.
  if [ ! -f "$SDK/licenses/android-sdk-license" ]; then
    { yes || true; } | "$SDK/cmdline-tools/latest/bin/sdkmanager" --licenses > "$TOOLS/licenses.log" 2>&1 || true
  fi
  PKGS=("platform-tools" "platforms;android-34" "build-tools;34.0.0")
  if [ "$WITH_EMULATOR" = 1 ]; then
    PKGS+=("emulator" "system-images;android-33;aosp_atd;x86_64")
  fi
  { yes || true; } | "$SDK/cmdline-tools/latest/bin/sdkmanager" "${PKGS[@]}" > "$TOOLS/sdk-install.log" 2>&1 || true
fi

echo "toolchain ready: JAVA_HOME=$JDK_HOME ANDROID_HOME=$SDK gradle=$TOOLS/gradle-8.2/bin/gradle"
du -sh "$TOOLS" | cut -f1
