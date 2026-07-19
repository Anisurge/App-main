MPV Native Libraries Required
=============================

Desktop playback uses libmpv. Without it the player shows a black screen
(or an install hint) and nothing will stream.

Windows
-------
Place the following file in this directory (or next to the app):
- mpv-2.dll

Download:
https://sourceforge.net/projects/mpv-player-windows/files/libmpv/

Extract the archive and copy mpv-2.dll here. The app extracts it at runtime.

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
it with the app. Note that a full self-contained bundle also needs libass,
ffmpeg/libav*, and other soname deps — distro packages are much simpler.

macOS
-----
  brew install mpv

The loader probes Homebrew paths:
  /opt/homebrew/lib/libmpv.dylib
  /usr/local/lib/libmpv.dylib

Notes
-----
- The app works without libmpv, but video playback will not function.
- On Fedora, `mpv-libs` is enough; you do not need the full `mpv` GUI package.
- If you only install mpv-devel, you get libmpv.so; runtime packages usually
  ship libmpv.so.2 only — both are supported.
