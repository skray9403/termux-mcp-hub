#!/data/data/com.termux/files/usr/bin/bash
set -e
mkdir -p "$HOME/bin" "$HOME/.termux" "$HOME/.cache"
grep -qxF 'allow-external-apps = true' "$HOME/.termux/termux.properties" 2>/dev/null || echo 'allow-external-apps = true' >> "$HOME/.termux/termux.properties"

cat << 'CTL' > "$HOME/bin/mcp-ctl"
#!/data/data/com.termux/files/usr/bin/bash
# Controls your Android Termux MCP server and pushes live Bubble flyout updates to Termux MCP Hub.
# Set MCP_START_CMD in ~/.bashrc if your server launch command differs.
MCP_START_CMD="${MCP_START_CMD:-python3 $HOME/android-mcp/server.py}"
PID_FILE="$HOME/.cache/android_mcp.pid"
LOG_FILE="$HOME/.cache/android_mcp.log"

notify_hub() {
  local title="$1" msg="$2" kind="${3:-mcp}" running="${4:-}" control="${5:-}"
  local args=(-a com.skray9403.mcphub.EVENT -n com.skray9403.mcphub/.receiver.McpEventReceiver --es title "$title" --es message "$msg" --es kind "$kind")
  [ -n "$running" ] && args+=(--ez running "$running")
  [ -n "$control" ] && args+=(--ez control "$control")
  /system/bin/am broadcast "${args[@]}" >/dev/null 2>&1 || true
}

case "${1:-status}" in
  start)
    command -v termux-wake-lock >/dev/null 2>&1 && termux-wake-lock
    if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
      notify_hub "MCP Server" "Already running (PID $(cat "$PID_FILE"))" mcp true
      exit 0
    fi
    nohup bash -lc "$MCP_START_CMD" > "$LOG_FILE" 2>&1 &
    echo $! > "$PID_FILE"
    notify_hub "MCP Started" "Running in background (PID $!)" mcp true
    ;;
  stop|panic)
    if [ -f "$PID_FILE" ]; then
      kill "$(cat "$PID_FILE")" 2>/dev/null || true
      rm -f "$PID_FILE"
    fi
    pkill -f "android-mcp" 2>/dev/null || true
    command -v termux-wake-unlock >/dev/null 2>&1 && termux-wake-unlock
    notify_hub "MCP Stopped" "Server stopped cleanly" mcp false false
    ;;
  restart)
    "$0" stop
    sleep 1
    "$0" start
    ;;
  status)
    if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
      notify_hub "MCP Status" "Healthy (PID $(cat "$PID_FILE"))" mcp true
    else
      notify_hub "MCP Status" "Not running" mcp false
    fi
    ;;
  notify)
    notify_hub "${2:-Termux Update}" "${3:-Done}" "${4:-job}"
    ;;
esac
CTL

chmod +x "$HOME/bin/mcp-ctl"
echo "Installed ~/bin/mcp-ctl and enabled allow-external-apps=true. Restart Termux once to apply termux.properties."
