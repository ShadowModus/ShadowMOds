#!/usr/bin/env bash
set -u
export ASHEN_TEST=1
mkdir -p run && echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-seed=12345\ndifficulty=normal\n' > run/server.properties
mkfifo cmd.pipe
timeout 900 gradle runServer < cmd.pipe > server.log 2>&1 &
exec 3> cmd.pipe
for i in $(seq 1 300); do grep -q 'Done (' server.log && break; sleep 2; done
for s in warden_gate ash_chapel watchtower sunken_abbey dead_wood coal_forge mirror_palace throne_hall; do echo "locate ashen:$s" >&3; sleep 6; done
grep -oE 'nearest ashen:[a-z_]+ is at \[-?[0-9]+, ~, -?[0-9]+\]' server.log | sed -E 's/.*\[(-?[0-9]+), ~, (-?[0-9]+)\]/\1 \2/' |
while read x z; do
  echo "forceload add $((x-24)) $((z-24)) $((x+24)) $((z+24))" >&3; sleep 12
  echo "forceload remove all" >&3; sleep 2
done
# каждый босс дерётся с живучим жителем и проходит все фазы
echo "forceload add -32 -32 32 32" >&3; sleep 5
echo "fill -15 180 -15 15 180 15 stone" >&3; sleep 3
for b in ash_warden abbess huntsman smith queen king; do
  echo "summon villager 6 181 0 {Health:2000f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:2000}],NoAI:1b}" >&3
  echo "summon ashen:$b 0 181 0" >&3; sleep 25
  echo "data merge entity @e[type=ashen:$b,limit=1] {Health:150f}" >&3; sleep 20
  echo "data merge entity @e[type=ashen:$b,limit=1] {Health:50f}" >&3; sleep 20
  echo "data get entity @e[type=villager,limit=1] Health" >&3; sleep 2
  echo "kill @e[type=ashen:$b]" >&3; echo "kill @e[type=villager]" >&3; echo "kill @e[type=wolf]" >&3; sleep 3
done
echo stop >&3; exec 3>&-
wait
cat server.log
grep -q 'Done (' server.log || exit 1
[ "$(grep -c 'nearest ashen:' server.log)" -ge 8 ] || exit 1
! grep -qE 'Exception|/ERROR\]|/FATAL\]|Couldn.t parse' server.log
