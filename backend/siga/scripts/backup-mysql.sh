#!/usr/bin/env bash
# Respaldo de MySQL + conteo de filas por tabla (línea base para validar la migración).
# Uso: DB_USERNAME=... DB_PASSWORD=... ./scripts/backup-mysql.sh [base] [host]
set -euo pipefail
DB="${1:-demo-empresa}"; HOST="${2:-127.0.0.1}"
: "${DB_USERNAME:?define DB_USERNAME}"; : "${DB_PASSWORD:?define DB_PASSWORD}"
OUT="$(cd "$(dirname "$0")/.." && pwd)/backups"; TS="$(date +%Y%m%d-%H%M%S)"
mkdir -p "$OUT"; export MYSQL_PWD="$DB_PASSWORD"

mysqldump -h "$HOST" -u "$DB_USERNAME" --single-transaction --routines --triggers \
  --default-character-set=utf8mb4 "$DB" | gzip > "$OUT/${DB}-${TS}.sql.gz"

COUNTS="$OUT/${DB}-${TS}.counts.tsv"
: > "$COUNTS"
for t in $(mysql -h "$HOST" -u "$DB_USERNAME" -N -B -e "SHOW FULL TABLES WHERE Table_type='BASE TABLE'" "$DB" | cut -f1); do
  n=$(mysql -h "$HOST" -u "$DB_USERNAME" -N -B -e "SELECT COUNT(*) FROM \`$t\`" "$DB")
  printf "%s\t%s\n" "$t" "$n" >> "$COUNTS"
done
# Sumas de control de datos críticos (se ignoran si la columna no existe)
{
  mysql -h "$HOST" -u "$DB_USERNAME" -N -B -e "SELECT 'venta.total', ROUND(SUM(total),2) FROM venta" "$DB" 2>/dev/null || true
  mysql -h "$HOST" -u "$DB_USERNAME" -N -B -e "SELECT 'producto.stock_actual', ROUND(SUM(stock_actual),2) FROM producto" "$DB" 2>/dev/null || true
} >> "$COUNTS"
echo "Respaldo: $OUT/${DB}-${TS}.sql.gz"; echo "Conteos:  $COUNTS"; cat "$COUNTS"
