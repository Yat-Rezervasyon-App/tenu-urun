#!/usr/bin/env bash
# Geliştirici komutları. Kullanım: ./basla.sh [api|isci|model|test|duzelt|durum|durdur]
set -euo pipefail
cd "$(dirname "$0")"

COMPOSE="docker compose -f gelistirme/docker-compose.yml"

hata() { echo "HATA: $*" >&2; exit 1; }

docker_gerekli() {
  command -v docker >/dev/null 2>&1 || hata "Docker kurulu değil. Kurun: https://www.docker.com/products/docker-desktop/ (ücretsiz seçenek: https://orbstack.dev veya https://github.com/abiosoft/colima)"
  docker info >/dev/null 2>&1 || hata "Docker kurulu ama çalışmıyor. Docker uygulamasını açıp yeniden deneyin."
}

java_gerekli() {
  # macOS'ta birden çok Java olabilir; 21 varsa onu seç.
  if [ -x /usr/libexec/java_home ] && /usr/libexec/java_home -F -v 21 >/dev/null 2>&1; then
    JAVA_HOME="$(/usr/libexec/java_home -F -v 21)"; export JAVA_HOME
  elif [ -d /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ]; then
    export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
  fi
  local java="java"
  [ -n "${JAVA_HOME:-}" ] && java="$JAVA_HOME/bin/java"
  "$java" -version 2>&1 | grep -q 'version "21' || hata "Java 21 bulunamadı. Mac'te kurmak için: brew install openjdk@21"
}

ortami_ac() {
  docker_gerekli
  echo "Veritabanı, kimlik sunucusu ve ses deposu açılıyor (ilk seferde indirme birkaç dakika sürer)..."
  $COMPOSE up -d --wait
}

maven() {
  echo "Maven çalışıyor (ilk seferde kitaplıklar iner, birkaç dakika sürebilir)..."
  (cd uygulama && ./mvnw "$@")
}

python_hazirla() {
  command -v python3 >/dev/null 2>&1 || hata "Python 3 kurulu değil. Mac'te kurmak için: brew install python"
  [ -d model-servisi/.venv ] || python3 -m venv model-servisi/.venv
  model-servisi/.venv/bin/pip install -q --disable-pip-version-check -r model-servisi/requirements-gelistirme.txt
}

case "${1:-ortam}" in
  ortam)
    ortami_ac
    cat <<'BILGI'

Ortam hazır.
  PostgreSQL : localhost:5433   veritabanı, kullanıcı ve parola: tenu
  Keycloak   : http://localhost:8180   yönetici: admin / admin
  Ses deposu : http://localhost:8333   anahtar: tenu / tenu-gelistirme

Sırada:
  ./basla.sh api      API'yi açar, http://localhost:8080
  ./basla.sh isci     İşçi sürecini açar
  ./basla.sh model    Model servisini açar, http://localhost:8100
  ./basla.sh test     Bütün testleri ve kural denetimlerini çalıştırır
  ./basla.sh duzelt   Kod biçimini kendiliğinden düzeltir
  ./basla.sh durdur   Ortamı kapatır, veriler kalır
BILGI
    ;;
  api|isci)
    java_gerekli
    ortami_ac
    maven -q spring-boot:run -Dspring-boot.run.profiles="$1"
    ;;
  model)
    python_hazirla
    cd model-servisi && exec .venv/bin/uvicorn servis.uygulama:uygulama --port 8100 --reload
    ;;
  test)
    java_gerekli
    docker_gerekli
    maven -B verify
    python_hazirla
    (cd model-servisi && .venv/bin/ruff format --check . && .venv/bin/ruff check . && .venv/bin/python -m pytest -q)
    echo "Bütün testler geçti."
    ;;
  duzelt)
    java_gerekli
    maven -q spotless:apply
    python_hazirla
    (cd model-servisi && .venv/bin/ruff format . && .venv/bin/ruff check --fix .)
    echo "Kod biçimi düzeltildi."
    ;;
  durum)
    docker_gerekli
    $COMPOSE ps
    ;;
  durdur)
    docker_gerekli
    $COMPOSE down
    ;;
  *)
    hata "Bilinmeyen komut: $1. Kullanım: ./basla.sh [api|isci|model|test|duzelt|durum|durdur]"
    ;;
esac
