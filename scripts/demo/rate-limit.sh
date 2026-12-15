#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/common.sh"
start_scenario 'Limite de taxa com Redis' docker

# Só faz leituras: não depende dos saldos do seed e pode ser repetido.
# Usar o mesmo COMPOSE_PROJECT_NAME da stack de demonstração, quando definido.
cd -- "$(dirname "${BASH_SOURCE[0]}")/../.."
requests=120
needs_restart=false

restore_redis() {
    local status=$1
    if [[ "$needs_restart" == true ]]; then
        docker compose start redis || {
            printf 'Falha ao religar redis. Execute docker compose start redis.\n' >&2
            status=1
        }
    fi
    report_result "$status"
}

# Envia as leituras em paralelo e conta as respostas. Um só processo do curl, porque abrir um por
# requisição pode ser mais lento do que as 20 por segundo do limite.
send_burst() {
    local responses status remaining retry_after
    accepted=0 rejected=0 unlimited=0
    responses=$(curl --silent --show-error --max-time 10 --parallel --parallel-max 40 \
        --output /dev/null \
        --write-out '%{http_code} %header{x-ratelimit-remaining} %header{retry-after}\n' \
        "$gateway_url$products_path?size=1&page=[1-$requests]") \
        || fail "Falha na rajada de leituras. Confira o Gateway em $gateway_url."
    responses=${responses//$'\r'/} # o curl do Windows termina as linhas com CRLF
    while read -r status remaining retry_after; do
        case "$status" in
            200) accepted=$((accepted + 1)) ;;
            429)
                rejected=$((rejected + 1))
                [[ "$retry_after" == 1 ]] || fail 'O 429 deve trazer Retry-After: 1.'
                ;;
            *) fail "Esperava HTTP 200 ou 429 e recebi $status." ;;
        esac
        [[ "$remaining" != -1 ]] || unlimited=$((unlimited + 1))
    done <<<"$responses"
    printf '%s leituras: %s aceitas, %s recusadas com 429, %s sem limite aplicado.\n' \
        "$requests" "$accepted" "$rejected" "$unlimited"
    (( accepted + rejected == requests )) || fail "Esperava $requests respostas."
}

trap 'restore_redis "$?"' EXIT
[[ -n $(docker compose ps --status running -q redis) ]] \
    || fail 'Suba a stack de demonstração no projeto Compose selecionado.'
[[ $(docker compose port api-gateway 8080) == "${gateway_url#http://}" ]] \
    || fail "O Gateway do projeto Compose selecionado deve atender em $gateway_url."

send_burst
(( accepted > 0 && rejected > 0 )) || fail 'Parte da rajada deve passar e parte deve receber 429.'
(( unlimited == 0 )) || fail 'Com o Redis no ar, o limite deve valer para toda a rajada.'

needs_restart=true
docker compose stop redis
send_burst
(( accepted == requests && unlimited == requests )) \
    || fail 'Com o Redis parado, toda a rajada deve passar sem limite.'
health=$(http 200 GET /actuator/health)
expect_json "$health" 'O Gateway deve continuar saudável sem o Redis.' '.status == "UP"'

docker compose start redis
needs_restart=false
deadline=$((SECONDS + 60))
while :; do
    remaining=$(curl --silent --show-error --max-time 10 --output /dev/null \
        --write-out '%header{x-ratelimit-remaining}' "$gateway_url$products_path?size=1")
    [[ -n "$remaining" && "$remaining" != -1 ]] && break
    (( SECONDS < deadline )) || fail 'O limite não voltou em 60 s após religar o Redis.'
    sleep 1
done
printf 'Limite de volta após religar o Redis.\n'
