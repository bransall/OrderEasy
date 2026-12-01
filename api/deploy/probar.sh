#!/usr/bin/env bash
# Prueba de humo contra la API desplegada (lectura y escritura reales en Firestore).
# Uso: bash deploy/probar.sh https://3-85-120-7.sslip.io  <usuario-admin>  <contraseña>  <WEB_API_KEY>
# WEB_API_KEY: Firebase → Configuración del proyecto → General → Clave de API web.
set -euo pipefail
API="${1:?URL base}"; USUARIO="${2:?usuario admin}"; CLAVE="${3:?contraseña}"; KEY="${4:?Web API key}"
U="$API/api/v1"

echo "1) Salud";            curl -fsS "$U/salud"; echo
TOKEN=$(curl -fsS "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$KEY" \
  -H 'Content-Type: application/json' \
  -d "{\"email\":\"$USUARIO@ordereasy.app\",\"password\":\"$CLAVE\",\"returnSecureToken\":true}" \
  | python3 -c 'import sys,json;print(json.load(sys.stdin)["idToken"])')
H="Authorization: Bearer $TOKEN"
echo "2) Categorías";       curl -fsS "$U/categorias" -H "$H"; echo
CAT=$(curl -fsS "$U/categorias" -H "$H" | python3 -c 'import sys,json;print(json.load(sys.stdin)[0]["id"])')
echo "3) Crear producto";   ID=$(curl -fsS -X POST "$U/productos" -H "$H" -H 'Content-Type: application/json' \
  -d "{\"nombre\":\"Prueba API\",\"precio\":\"1.25\",\"categoriaId\":\"$CAT\"}" | tee /dev/stderr \
  | python3 -c 'import sys,json;print(json.load(sys.stdin)["id"])'); echo
echo "4) Editar producto";  curl -fsS -X PUT "$U/productos/$ID" -H "$H" -H 'Content-Type: application/json' \
  -d "{\"nombre\":\"Prueba API editada\",\"precio\":\"1.50\",\"categoriaId\":\"$CAT\"}"; echo
echo "5) Agotar";           curl -fsS -X PATCH "$U/productos/$ID/disponibilidad" -H "$H" -H 'Content-Type: application/json' -d '{"disponible":false}'; echo
echo "6) Eliminar";         curl -fsS -o /dev/null -w '%{http_code}\n' -X DELETE "$U/productos/$ID" -H "$H"
echo "7) Mesas";            curl -fsS "$U/mesas" -H "$H" | head -c 300; echo
echo "8) Resumen de hoy";   curl -fsS "$U/reportes/resumen?periodo=hoy" -H "$H"; echo
echo "9) Historial";        curl -fsS "$U/ordenes?periodo=semana&limite=3" -H "$H" | head -c 400; echo
echo "10) Sin token → 401"; curl -s -o /dev/null -w '%{http_code}\n' "$U/productos"
echo "Todo bien."
