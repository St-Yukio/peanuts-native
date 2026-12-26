#!/bin/sh
# install-hooks.sh : installs this fork's git hooks beside upstream's (scripts/install-hooks.sh keeps a different hook as
# <hook>.local and runs it first; both installers follow that convention, so either order works):
#   pre-commit  python fork/tools/check_adr.py --staged      (a change outside fork/ needs an ADR add/update in the commit)
#   commit-msg  upstream AI-trailer rule + check_adr.py --message (the Fork-ADR trailer pairs with the staged ADR)
#   pre-push    upstream check-publish.sh + check_adr.py --head (every commit from ADR 0004 to HEAD has its ADR)
# Run once per clone. Hooks are not versioned by git.
set -eu
root=$(git rev-parse --show-toplevel)
hooks=$(git -C "$root" rev-parse --git-path hooks)
mkdir -p "$hooks"
for h in pre-commit commit-msg pre-push; do
    if [ -f "$hooks/$h" ] && ! grep -q 'peanuts fork rules' "$hooks/$h"; then
        mv "$hooks/$h" "$hooks/$h.local"
    fi
done
cat > "$hooks/pre-commit" <<'EOF'
#!/bin/sh
# peanuts fork rules: ADR gate (fork/adr/README.md)
d=$(dirname "$0"); [ -x "$d/pre-commit.local" ] && { "$d/pre-commit.local" "$@" || exit 1; }
t=$(git rev-parse --show-toplevel); [ -f "$t/fork/tools/check_adr.py" ] || exit 0
exec python "$t/fork/tools/check_adr.py" --staged
EOF
cat > "$hooks/commit-msg" <<'EOF'
#!/bin/sh
# peanuts fork rules: ADR trailer gate; no AI attribution (upstream publishing rules)
d=$(dirname "$0"); [ -x "$d/commit-msg.local" ] && { "$d/commit-msg.local" "$@" || exit 1; }
if grep -iqE '^ *(co-authored-by|signed-off-by|generated[- ]with|assisted[- ]by).*(claude|anthropic|codex|openai|chatgpt|gpt-[0-9]|copilot|gemini|cursor|devin|aider|windsurf)|🤖' "$1"; then
    echo "commit-msg: remove the AI trailer from the message (peanuts publishing rules)"; exit 1
fi
t=$(git rev-parse --show-toplevel); [ -f "$t/fork/tools/check_adr.py" ] || exit 0
python "$t/fork/tools/check_adr.py" --message "$1"
EOF
cat > "$hooks/pre-push" <<'EOF'
#!/bin/sh
# peanuts fork rules: upstream publishing rules, then the ADR gate over the commits pushed
d=$(dirname "$0"); [ -x "$d/pre-push.local" ] && { "$d/pre-push.local" "$@" || exit 1; }
t=$(git rev-parse --show-toplevel)
s="$t/scripts/check-publish.sh"
[ -f "$s" ] && { sh "$s" || exit 1; }
[ -f "$t/fork/tools/check_adr.py" ] && exec python "$t/fork/tools/check_adr.py" --head
exit 0
EOF
chmod +x "$hooks/pre-commit" "$hooks/commit-msg" "$hooks/pre-push"
echo "fork hooks installed in $hooks (pre-commit, commit-msg, pre-push)"
