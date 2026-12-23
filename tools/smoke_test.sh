#!/usr/bin/env bash
set -u
mkdir -p run && echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-seed=12345\n' > run/server.properties
mkfifo cmd.pipe
timeout 600 gradle runServer < cmd.pipe > server.log 2>&1 &
exec 3> cmd.pipe
for i in $(seq 1 300); do grep -q 'Done (' server.log && break; sleep 2; done
for s in warden_gate ash_chapel watchtower; do echo "locate ashen:$s" >&3; sleep 5; done
# прогружаем чанки у найденных локаций, чтобы код построек выполнился
grep -oE 'nearest ashen:[a-z_]+ is at \[-?[0-9]+, ~, -?[0-9]+\]' server.log | sed -E 's/.*\[(-?[0-9]+), ~, (-?[0-9]+)\]/\1 \2/' |
while read x z; do echo "forceload add $((x-24)) $((z-24)) $((x+24)) $((z+24))" >&3; sleep 20; done
echo "summon ashen:ash_warden 0 100 0" >&3; sleep 5
echo stop >&3; exec 3>&-
wait
cat server.log
grep -q 'Done (' server.log || exit 1
[ "$(grep -c 'nearest ashen:' server.log)" -ge 3 ] || exit 1
! grep -qE 'Exception|/ERROR\]|Couldn.t parse' server.log
