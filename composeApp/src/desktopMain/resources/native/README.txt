MPV Native Libraries Required
=============================

Desktop playback uses libmpv. Without it the player shows an install hint
(and nothing will stream).

Windows (required for shipping)
-------------------------------
Place the following under resources before packaging (gitignored; ~113 MB):

  mpv-2.dll

Download (libmpv Windows builds / shinchiro):
  https://sourceforge.net/projects/mpv-player-windows/files/libmpv/

Extract the archive and copy mpv-2.dll into:

  composeApp/src/desktopMain/resources/native/mpv-2.dll

The large DLL is NOT packed into the app JAR (keeps Linux packages small).
Ship it with the Windows portable / installer instead:

  From Linux/Fedora (cross-build portable zip + Temurin JRE + skiko-windows):
    ./gradlew :composeApp:createWindowsPortableZip \
      -PappVersion=0.18.5 -PappBuildNumber=143

  On Windows (native jpackage .exe + host portable zip):
    gradlew packageExe createPortableZip \
      -PappVersion=0.18.5 -PappBuildNumber=143

The app probes at runtime:
  - next to AniSurgeX.bat / AniSurgeX.exe / portable zip root
  - app/ and app/native/ (portable layout)
  - app/ and app/lib/ (jpackage layout)
  - PATH / bundled extract under temp

Without this DLL on Windows, video playback cannot start.

Linux
-----
Prefer the distro package (recommended). The app loads versioned SONAMEs
such as /usr/lib64/libmpv.so.2 automatically.

  Fedora / RHEL / CentOS:
    sudo dnf install mpv-libs

  Debian / Ubuntu:
    sudo apt install libmpv2
    # older releases may use: sudo apt install libmpv1

  Arch / Manjaro:
    sudo pacman -S mpv

Optional: place libmpv.so.2 (and its deps) in this native/ folder to bundle
it with the app. A full self-contained bundle also needs libass, ffmpeg/libav*,
etc. — distro packages are much simpler.

macOS
-----
  brew install mpv

The loader probes Homebrew paths:
  /opt/homebrew/lib/libmpv.dylib
  /usr/local/lib/libmpv.dylib

FFmpeg (downloads / remux)
--------------------------
Optional bundled tools for download remux:

  Windows:  native/ffmpeg.exe
  Linux:    native/ffmpeg

If missing, the app falls back to system ffmpeg / JAVE when available.

Desktop limitations
-------------------
- No iframe/WebView embed player (Megaplay / Aniko embed etc. auto-skipped).
- No in-app Cloudflare challenge UI (opens system browser only).
- DASH (.mpd) episode downloads are not supported yet.

Notes
-----
- Prefer shipping a new portable ZIP/MSI after player or shell fixes.
- EV code signing reduces Windows SmartScreen false positives (see signing/WINDOWS_SIGNING.md).
