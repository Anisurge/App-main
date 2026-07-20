#!/usr/bin/env bash
# Collect libmpv.so + non-system shared deps into a folder for shipping inside
# Linux packages (deb / rpm / AppImage / portable), similar to Windows mpv-2.dll.
#
# Usage:
#   scripts/bundle-linux-libmpv.sh [output_dir]
#
# Default output:
#   composeApp/src/desktopMain/resources/native/linux
#
# Requires: libmpv installed on the build host (apt: libmpv2 / dnf: mpv-libs),
# optional: patchelf (sets $ORIGIN rpath so deps resolve without LD_LIBRARY_PATH).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="${1:-$ROOT/composeApp/src/desktopMain/resources/native/linux}"
mkdir -p "$OUT"

# Wipe previous bundle (keep README if we write one after)
find "$OUT" -mindepth 1 -maxdepth 1 ! -name 'README.txt' -exec rm -rf {} +

find_libmpv() {
  local c
  for c in \
    /usr/lib/x86_64-linux-gnu/libmpv.so.2 \
    /usr/lib64/libmpv.so.2 \
    /usr/lib/libmpv.so.2 \
    /lib/x86_64-linux-gnu/libmpv.so.2 \
    /lib64/libmpv.so.2
  do
    if [[ -e "$c" ]]; then
      readlink -f "$c"
      return 0
    fi
  done
  if command -v ldconfig >/dev/null 2>&1; then
    local p
    p="$(ldconfig -p 2>/dev/null | awk '/libmpv\.so\.2 / { print $NF; exit }' || true)"
    if [[ -n "${p:-}" && -e "$p" ]]; then
      readlink -f "$p"
      return 0
    fi
  fi
  return 1
}

MPV_SO="$(find_libmpv || true)"
if [[ -z "${MPV_SO:-}" ]]; then
  echo "error: libmpv.so.2 not found. Install:" >&2
  echo "  Debian/Ubuntu:  sudo apt install libmpv2" >&2
  echo "  Fedora/RHEL:    sudo dnf install mpv-libs" >&2
  exit 1
fi
echo "[bundle-linux-libmpv] source: $MPV_SO"

# Skip only libc / toolchain / GPU drivers that MUST come from the host OS.
# Audio helpers (openal, pulse, asound, …) are bundled when NEEDED so a bare
# install without mpv-libs still loads. Samba / Python / OCR bloat is omitted.
should_skip() {
  local base="$1"
  case "$base" in
    libc.so*|libm.so*|libdl.so*|libpthread.so*|librt.so*|libresolv.so*|libutil.so*|libanl.so*|libnsl.so*|libcrypt.so*)
      return 0 ;;
    ld-linux*|ld-linux-x86-64.so*|linux-vdso.so*)
      return 0 ;;
    libgcc_s.so*|libstdc++.so*|libgomp.so*|libatomic.so*)
      return 0 ;;
    # GPU / display stack — wrong vendor libs break hardware decode / GL
    libGL.so*|libOpenGL.so*|libGLdispatch.so*|libGLX.so*|libEGL.so*|libGLES*)
      return 0 ;;
    libvulkan.so*|libdrm.so*|libgbm.so*|libglapi.so*|libnvidia*|libcuda*)
      return 0 ;;
    libX11.so*|libXext.so*|libXrender.so*|libXrandr.so*|libXfixes.so*|libXi.so*|libXcursor.so*|libXss.so*|libXv.so*|libXpresent.so*|libXau.so*|libXdmcp.so*)
      return 0 ;;
    libxcb*.so*|libwayland-*.so*|libxkbcommon.so*)
      return 0 ;;
    libdbus-1.so*|libsystemd.so*|libudev.so*|libselinux.so*|libmount.so*|libblkid.so*|libuuid.so*)
      return 0 ;;
    # Rarely required for HLS streaming; enormous transitive trees
    libpython*.so*|libtesseract.so*|libleptonica.so*|libicudata.so*|libicui18n.so*|libicuuc.so*)
      return 0 ;;
    libflite*.so*|libsamba*|libsmb*|libndr*|libdcerpc*|libwbclient*|libtevent*|libtdb.so*|libtalloc.so*|libldb.so*|libgensec*|libsamdb*)
      return 0 ;;
  esac
  return 1
}

resolve_soname() {
  local name="$1"
  local d p
  for d in /usr/lib/x86_64-linux-gnu /lib/x86_64-linux-gnu /usr/lib64 /lib64 /usr/lib /lib; do
    p="$d/$name"
    if [[ -e "$p" ]]; then
      readlink -f "$p"
      return 0
    fi
  done
  if command -v ldconfig >/dev/null 2>&1; then
    p="$(ldconfig -p 2>/dev/null | awk -v n="$name" '$1 == n { print $NF; exit }' || true)"
    if [[ -n "${p:-}" && -e "$p" ]]; then
      readlink -f "$p"
      return 0
    fi
  fi
  return 1
}

needed_sonames() {
  local so="$1"
  if command -v readelf >/dev/null 2>&1; then
    readelf -d "$so" 2>/dev/null | sed -n 's/.*Shared library: \[\(.*\)\]/\1/p'
  elif command -v objdump >/dev/null 2>&1; then
    objdump -p "$so" 2>/dev/null | awk '/NEEDED/{print $2}'
  else
    # Fallback: ldd paths
    ldd "$so" 2>/dev/null | awk '
      /=> \// { print $1 }
      /^\t\// { split($1,a,"/"); print a[length(a)] }
    '
  fi
}

# QUEUE entries are "soname|realpath" so we install under the DT_NEEDED soname
# (e.g. libavcodec.so.62), not the fully-versioned file name.
declare -A SEEN=()
QUEUE=("libmpv.so.2|$MPV_SO")
COPIED=()

while ((${#QUEUE[@]})); do
  entry="${QUEUE[0]}"
  QUEUE=("${QUEUE[@]:1}")
  soname="${entry%%|*}"
  cur="${entry#*|}"
  [[ -n "$cur" && -e "$cur" ]] || continue
  real="$(readlink -f "$cur")"
  [[ -n "${SEEN[$soname]:-}" ]] && continue
  SEEN[$soname]=1

  # Always keep the root libmpv even if skip rules would match
  if [[ "$soname" != "libmpv.so.2" && "$soname" != "libmpv.so" ]] && should_skip "$soname"; then
    continue
  fi

  cp -L "$real" "$OUT/$soname"
  COPIED+=("$soname")

  while IFS= read -r need; do
    [[ -z "$need" ]] && continue
    if should_skip "$need"; then
      continue
    fi
    if resolved="$(resolve_soname "$need")"; then
      QUEUE+=("$need|$resolved")
    fi
  done < <(needed_sonames "$real")
done

# Stable soname for JNA short loads
if [[ -f "$OUT/libmpv.so.2" && ! -e "$OUT/libmpv.so" ]]; then
  ln -sfn libmpv.so.2 "$OUT/libmpv.so"
fi
if ! compgen -G "$OUT/libmpv.so*" >/dev/null; then
  echo "error: libmpv was not copied into $OUT" >&2
  exit 1
fi

# Prefer $ORIGIN so deps resolve next to libmpv without relying only on LD_LIBRARY_PATH
if command -v patchelf >/dev/null 2>&1; then
  for f in "$OUT"/*; do
    [[ -f "$f" && ! -L "$f" ]] || continue
    case "$f" in
      *.so|*.so.*)
        patchelf --set-rpath '$ORIGIN' "$f" 2>/dev/null || true
        ;;
    esac
  done
  echo "[bundle-linux-libmpv] patchelf rpath=\$ORIGIN applied"
else
  echo "[bundle-linux-libmpv] patchelf not found — packages will set LD_LIBRARY_PATH (OK)"
fi

# Manifest for debugging installs
{
  echo "Bundled libmpv for AniSurgeX (Linux)"
  echo "Source: $MPV_SO"
  echo "Host: $(uname -srmo 2>/dev/null || uname -a)"
  echo "Date: $(date -u +%Y-%m-%dT%H:%MZ)"
  echo "Files:"
  du -h "$OUT"/* 2>/dev/null | sort -h || true
} >"$OUT/BUNDLE.txt"

count="$(find "$OUT" -maxdepth 1 -type f ! -name 'BUNDLE.txt' ! -name 'README.txt' | wc -l)"
size_mb="$(du -sm "$OUT" | awk '{print $1}')"
echo "[bundle-linux-libmpv] wrote $count files (${size_mb} MB) → $OUT"
if [[ "$size_mb" -lt 1 ]]; then
  echo "error: bundle too small" >&2
  exit 1
fi
