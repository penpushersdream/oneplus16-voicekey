#!/system/bin/sh
tile=com.openai.chatgpt/com.openai.feature.voice.impl.quicktile.QuickTileService
pidfile=/data/local/tmp/op16-power.pid
stop_listener() {
 if [ -f "$pidfile" ]; then
  read -r pid < "$pidfile"
  case "$pid" in ""|*[!0-9]*) return 1;; esac
  if [ "$(cat /proc/$pid/comm 2>/dev/null)" = logcat ] && grep -q KEYLOG_SinglePowerKeyMonitor /proc/$pid/cmdline; then
   kill "$pid" || return 1
  fi
 fi
}
owner=/data/local/tmp/op16-power.owner
echo $$ > "$owner"
stop_listener || exit 1
if [ "$1" = stop ]; then
 true

 exit
fi
[ "$1" = start ] || exit 1
[ "$(cmd role get-role-holders --user 0 android.app.role.ASSISTANT)" = com.openai.chatgpt ] || exit 1
settings put secure speech_assist_power_wakeup 0
cmd statusbar add-tile "$tile"
sleep 1
while [ "$(cat "$owner")" = "$$" ]; do
sh -c 'echo $$ > /data/local/tmp/op16-power.pid; exec logcat -b main -b system -T 1 -v raw -s KEYLOG_SinglePowerKeyMonitor:V' | while IFS= read -r line; do
 case "$line" in
 "PowerKey:onLongPress, underWaterCameraStatus = false"*)
 cmd statusbar click-tile "$tile"
 sleep 1
 ;;
 esac
done
[ "$(cat "$owner")" = "$$" ] || exit 0
echo "logcat exited $(date +%T)" > /data/local/tmp/op16-power.status
sleep 3
done
