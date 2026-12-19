#!/bin/bash
set -e

echo "=== Build de todas as imagens Docker ==="

PROJECTS=("user-api" "product-api" "shopping-api" "gateway")
IMAGES=("loja/user-api" "loja/product-api" "loja/shopping-api" "loja/gateway")

DIR=$(cd "$(dirname "$0")" && pwd)

for i in "${!PROJECTS[@]}"; do
  PROJECT=${PROJECTS[$i]}
  IMAGE=${IMAGES[$i]}

  echo ""
  echo "--- Buildando $PROJECT ---"
  cd "$DIR/$PROJECT"

  ./mvnw clean package -DskipTests
  docker build -t "$IMAGE" .

  echo "--- $IMAGE criada com sucesso ---"
done

echo ""
echo "=== Todas as imagens foram criadas ==="
docker images | grep "loja/"
