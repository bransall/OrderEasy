#!/usr/bin/env bash
# Instala la API de EasyOrder en una instancia EC2 Ubuntu 24.04 (t2.micro / t3.micro).
# Uso (en la instancia, dentro de la carpeta api/):  bash deploy/instalar.sh 3-85-120-7.sslip.io
set -euo pipefail
DOMINIO="${1:?Indica el dominio, por ejemplo 3-85-120-7.sslip.io}"
CARPETA="$(cd "$(dirname "$0")/.." && pwd)"

echo "== Node.js 20"
if ! command -v node >/dev/null; then
  curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
  sudo apt-get install -y nodejs
fi

echo "== Caddy (HTTPS)"
if ! command -v caddy >/dev/null; then
  sudo apt-get install -y debian-keyring debian-archive-keyring apt-transport-https curl
  curl -1sLf 'https://dl.cloudsmith.io/public/caddy/stable/gpg.key' | sudo gpg --dearmor -o /usr/share/keyrings/caddy-stable-archive-keyring.gpg
  curl -1sLf 'https://dl.cloudsmith.io/public/caddy/stable/debian.deb.txt' | sudo tee /etc/apt/sources.list.d/caddy-stable.list
  sudo apt-get update && sudo apt-get install -y caddy
fi

echo "== Dependencias de la API"
cd "$CARPETA"
npm ci --omit=dev

if [ ! -f "$CARPETA/credenciales/cuenta-servicio.json" ]; then
  echo "Falta credenciales/cuenta-servicio.json (Firebase → Configuración → Cuentas de servicio → Generar clave)."
  exit 1
fi
chmod 600 "$CARPETA/credenciales/cuenta-servicio.json"

echo "== pm2 (mantiene la API encendida y la reinicia con el servidor)"
sudo npm install -g pm2
pm2 start deploy/ecosystem.config.js
pm2 save
sudo env PATH="$PATH" pm2 startup systemd -u "$USER" --hp "$HOME" | tail -1 | bash || true

echo "== Caddy con $DOMINIO"
sed "s/DOMINIO/$DOMINIO/" deploy/Caddyfile | sudo tee /etc/caddy/Caddyfile >/dev/null
sudo systemctl reload caddy || sudo systemctl restart caddy

echo "Listo. Prueba: curl https://$DOMINIO/api/v1/salud"
