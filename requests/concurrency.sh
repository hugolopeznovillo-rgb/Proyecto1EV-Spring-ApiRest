#!/usr/bin/env bash
# 200 altas de socio, 20 a la vez, y después cuenta cuántos socios hay (deberían ser 203).
seq 200 | xargs -P 20 -I{} curl -s -o /dev/null --json @requests/new-member.json localhost:8080/api/v1/members
curl -s localhost:8080/api/v1/members | grep -o '"id"' | wc -l
