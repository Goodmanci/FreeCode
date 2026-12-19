#!/usr/bin/env bash
# freecode-push — one command to send the newest FreeCode workspace ZIP on the phone
# to GitHub, from Termux.
#
#   ~/bin/freecode-push              # use the newest FreeCode ZIP in ~/storage/downloads
#   ~/bin/freecode-push path.zip     # or an explicit ZIP
#
# What it does:
#   1. reads the GitHub token from ~/.config/freecode/token (asks once, hidden, saves it chmod 600)
#   2. picks the newest *.zip in ~/storage/downloads that really contains ScreenshotTest.java
#      (so unrelated ZIPs are ignored)
#   3. unzips it to ~/myfinance-src and copies it over ~/FreeCode (dropping the duplicate uploads/)
#   4. commits whatever changed and pushes to the repo's origin, branch main
#
# Optional environment overrides: FREECODE_REPO (~/FreeCode), FREECODE_DOWNLOADS, FREECODE_TOKEN_FILE,
# FREECODE_BRANCH (main), FREECODE_MSG ("Sync workspace").
set -uo pipefail

REPO_DIR="${FREECODE_REPO:-$HOME/FreeCode}"
STAGE_DIR="${FREECODE_STAGE:-$HOME/myfinance-src}"
DL_DIR="${FREECODE_DOWNLOADS:-$HOME/storage/downloads}"
TOKEN_FILE="${FREECODE_TOKEN_FILE:-$HOME/.config/freecode/token}"
BRANCH="${FREECODE_BRANCH:-main}"
MSG_PREFIX="${FREECODE_MSG:-Sync workspace}"
DEFAULT_ORIGIN="https://github.com/Goodmanci/FreeCode.git"

say() { printf '%s\n' "$*"; }
die() { printf 'ERROR: %s\n' "$*" >&2; exit 1; }

# ---------- 1. token (asked once, stored chmod 600, never printed) ----------
TOKEN="${GH_TOKEN:-}"
if [ -z "$TOKEN" ] && [ -f "$TOKEN_FILE" ]; then
  TOKEN="$(tr -d ' \r\n' < "$TOKEN_FILE")"
fi
if [ -z "$TOKEN" ]; then
  say "No GitHub token saved yet."
  say "Create one in the browser: GitHub > Settings > Developer settings > Personal access tokens >"
  say "Tokens (classic) > Generate new token > tick 'repo' > Generate, then copy the ghp_... value."
  read -r -s -p "Paste the token here (hidden): " TOKEN; echo
  TOKEN="$(printf '%s' "$TOKEN" | tr -d ' \r\n')"
  [ -n "$TOKEN" ] || die "no token entered"
  if [ "${#TOKEN}" -ne 40 ]; then
    say "Warning: that token is ${#TOKEN} characters; a classic token is 40. Saving it anyway."
  fi
  mkdir -p "$(dirname "$TOKEN_FILE")" && chmod 700 "$(dirname "$TOKEN_FILE")"
  ( umask 077; printf '%s\n' "$TOKEN" > "$TOKEN_FILE" ) && chmod 600 "$TOKEN_FILE"
  say "Token saved to $TOKEN_FILE (only you can read it). You will not be asked again."
fi

# ---------- 2. find the newest ZIP that really is this project ----------
ZIP="${1:-}"
if [ -z "$ZIP" ]; then
  [ -d "$DL_DIR" ] || die "downloads folder not found: $DL_DIR"
  while IFS= read -r cand; do
    [ -n "$cand" ] || continue
    if unzip -l "$cand" 2>/dev/null | grep -q 'ScreenshotTest\.java'; then ZIP="$cand"; break; fi
  done < <(find -L "$DL_DIR" -maxdepth 1 -type f -iname '*.zip' -printf '%T@ %p\n' 2>/dev/null | sort -rn | cut -d' ' -f2-)
fi
if [ -z "${ZIP:-}" ] || [ ! -f "$ZIP" ]; then
  die "no FreeCode workspace ZIP found in $DL_DIR — download the workspace ZIP in Freecode first, then run this again"
fi
say "ZIP: $ZIP"

# ---------- 3. unpack to a staging folder ----------
rm -rf "$STAGE_DIR" && mkdir -p "$STAGE_DIR" || die "cannot create $STAGE_DIR"
unzip -q -o "$ZIP" -d "$STAGE_DIR" || die "unzip failed for $ZIP"
SRC="$STAGE_DIR"
if [ ! -f "$SRC/settings.gradle" ]; then
  # tolerate a ZIP whose project sits inside one top-level folder
  sub="$(find "$STAGE_DIR" -maxdepth 2 -name settings.gradle -printf '%h\n' 2>/dev/null | head -n 1)"
  if [ -n "$sub" ]; then SRC="$sub"; fi
fi
[ -f "$SRC/app/src/androidTest/java/com/myfinance/offline/ScreenshotTest.java" ] || [ -f "$SRC/settings.gradle" ] \
  || die "the ZIP does not look like the FreeCode project (no settings.gradle / ScreenshotTest.java)"

# ---------- 4. copy into the git clone ----------
[ -d "$REPO_DIR/.git" ] || die "$REPO_DIR is not a git clone (expected your FreeCode repo at $HOME/FreeCode)"
cp -R "$SRC/." "$REPO_DIR/" || die "copy into $REPO_DIR failed"
# never push the raw upload, nor workspace-only files that may exist beside the project
# (artifacts/ holds local emulator runs, screenshots and logs — not repo source)
rm -rf "$REPO_DIR/uploads" "$REPO_DIR/wrangler.jsonc" "$REPO_DIR/.wrangler" "$REPO_DIR/.dev.vars" "$REPO_DIR/node_modules" "$REPO_DIR/artifacts"
cd "$REPO_DIR" || die "cannot cd $REPO_DIR"

# ---------- 5. commit + push ----------
git add -A
if git diff --cached --quiet; then
  say "Nothing changed: $REPO_DIR already matches the ZIP. Nothing to push."
  exit 0
fi
say "Changed files:"
git diff --cached --name-only | sed 's/^/  /'

if [ -z "$(git config user.name || true)" ]; then git config user.name "Goodmanci"; fi
if [ -z "$(git config user.email || true)" ]; then git config user.email "Goodmanci@users.noreply.github.com"; fi
git commit -q -m "$MSG_PREFIX $(date -u '+%Y-%m-%d %H:%M UTC')" || die "git commit failed"

ORIGIN="$(git remote get-url origin 2>/dev/null || echo "$DEFAULT_ORIGIN")"
ORIGIN="$(printf '%s' "$ORIGIN" | sed -E 's#^https://[^@/]*@#https://#')"
case "$ORIGIN" in
  https://*)
    REST="${ORIGIN#https://}"
    PUSH_URL="https://x-access-token:${TOKEN}@${REST}"
    ;;
  *)
    PUSH_URL="$ORIGIN"
    ;;
esac

say "Pushing to ${ORIGIN} (${BRANCH}) ..."
if ! GIT_TERMINAL_PROMPT=0 git push -q "$PUSH_URL" "HEAD:${BRANCH}"; then
  say ""
  say "Push failed. What to do:"
  say "  'Invalid username or token'  -> the saved token is wrong or expired: delete $TOKEN_FILE and run this again"
  say "  'rejected' / 'non-fast-forward' -> the remote has commits you don't: run  git -C $REPO_DIR pull --rebase  and run this again"
  exit 1
fi
say "Pushed. The GitHub Actions 'Screenshots' run starts on its own (about 5 minutes)."
say "When it's done, tell the assistant: check the run"
