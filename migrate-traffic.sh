#!/bin/bash
# Gradual cut-over of the catalog app from eShopCoreModernized (.NET 8, :5002) to eShopJava catalog-web (Java 21, :5003).
#   ./migrate-traffic.sh {0|25|50|75|100}
# 0 = all catalog traffic on .NET Core (rollback), 100 = all catalog traffic on Java.
#
# Environment overrides:
#   NGINX_RELOAD_CMD  command that reloads nginx after nginx.conf changes (default: "nginx -s reload";
#                     for the eShopJava/docker-compose.yml stack: "docker compose -f eShopJava/docker-compose.yml exec -T nginx nginx -s reload")
#   NGINX_BASE_URL    URL nginx listens on (default: http://localhost)
#   MONITOR_SECONDS   how long to watch health after switching (default: 300)

set -u
cd "$(dirname "$0")"

BACKUP_DIR="./nginx-backups"
LOG_FILE="./migration.log"
NGINX_RELOAD_CMD="${NGINX_RELOAD_CMD:-nginx -s reload}"
NGINX_BASE_URL="${NGINX_BASE_URL:-http://localhost}"
MONITOR_SECONDS="${MONITOR_SECONDS:-300}"

log() {
    echo "$(date): $1" | tee -a "$LOG_FILE"
}

backup_config() {
    mkdir -p "$BACKUP_DIR"
    cp nginx.conf "$BACKUP_DIR/nginx-$(date +%s).conf"
    log "Backed up current nginx configuration"
}

apply_config() {
    local config_file=$1
    local percentage=$2

    log "Applying $percentage catalog traffic to Java (remainder on .NET Core)"
    # cp (not mv) keeps the inode so bind-mounted nginx.conf files see the change
    cp "$config_file" nginx.conf
    if ! eval "$NGINX_RELOAD_CMD"; then
        log "nginx reload failed; restoring previous configuration"
        cp "$(ls -t "$BACKUP_DIR"/nginx-*.conf | head -1)" nginx.conf
        eval "$NGINX_RELOAD_CMD"
        exit 1
    fi
    log "Configuration applied: $config_file"
}

probe() {
    curl -fs -o /dev/null --max-time 5 "$1"
}

monitor_health() {
    local duration=$1
    local failures=0
    log "Monitoring health for $duration seconds (. = both stacks healthy, D = .NET down, J = Java down, X = both down)"

    for _ in $(seq 1 "$duration"); do
        local dotnet=0 java=0
        probe "$NGINX_BASE_URL/dotnet/api/health" || dotnet=1
        probe "$NGINX_BASE_URL/java/api/health" || java=1
        if [ $dotnet -eq 0 ] && [ $java -eq 0 ]; then
            echo -n "."
        elif [ $dotnet -eq 1 ] && [ $java -eq 1 ]; then
            echo -n "X"; failures=$((failures + 1))
        elif [ $dotnet -eq 1 ]; then
            echo -n "D"; failures=$((failures + 1))
        else
            echo -n "J"; failures=$((failures + 1))
        fi
        sleep 1
    done
    echo ""
    log "Health monitoring finished with $failures failed probe(s)"
    [ $failures -eq 0 ] || log "WARNING: see ROLLBACK-PROCEDURES.md (./migrate-traffic.sh 0 sends all traffic back to .NET Core)"
}

case "${1:-}" in
    0|25|50|75|100)
        backup_config
        apply_config "nginx-${1}percent.conf" "${1}%"
        monitor_health "$MONITOR_SECONDS"
        ;;
    *)
        echo "Usage: $0 {0|25|50|75|100}"
        exit 1
        ;;
esac
