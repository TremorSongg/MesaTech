#!/usr/bin/env bash
# Crea los topics de MesaTech en el broker Kafka que corre en esta EC2.
# Ejecutar DESPUES de que los contenedores esten healthy (docker compose up -d).
# Uso: bash setup-kafka.sh
set -euxo pipefail

KAFKA_CONTAINER="mesatech-kafka"
BOOTSTRAP="localhost:29092"
PARTITIONS=3
REPLICATION=1

topics=(
  "mesatech.solicitudes.creadas"
  "mesatech.solicitudes.estado"
  "mesatech.solicitudes.prioridad"
)

for topic in "${topics[@]}"; do
  echo ">>> Creando topic: $topic"
  sudo docker exec "$KAFKA_CONTAINER" \
    kafka-topics --bootstrap-server "$BOOTSTRAP" \
    --create --if-not-exists \
    --topic "$topic" \
    --partitions "$PARTITIONS" \
    --replication-factor "$REPLICATION"
done

echo ""
echo "=== Topics registrados ==="
sudo docker exec "$KAFKA_CONTAINER" \
  kafka-topics --bootstrap-server "$BOOTSTRAP" --list

echo "Setup completado."
