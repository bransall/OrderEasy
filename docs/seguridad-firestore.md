# Seguridad de Firestore — OrderEasy

Las reglas están en `firestore.rules` (raíz del proyecto). Se ejecutan en el servidor de Firebase:
aunque alguien modifique la app, Firestore rechaza lo que no cumpla las reglas.

## Qué protegen

| Colección | Cliente (anónimo) | Cocina / Mesero | Admin |
|---|---|---|---|
| `usuarios` | — | Lee solo su perfil | Lee y edita todos; no puede desactivarse ni quitarse el rol |
| `mesas` | Lee; ocupa con el código correcto (libre o abandonada); libera la suya solo sin consumo | Lee. Mesero: la libera al cobrar | Todo; solo borra mesas libres |
| `codigosMesa` | — (las reglas lo leen para comparar el código) | — | Todo |
| `categorias`, `productos` | Lee | Lee | Escribe (fotos solo de la cuenta de Cloudinary del restaurante) |
| `visitas` | Crea la suya (verifica el código de la mesa); suma pedidos; la termina sin consumo o pide la cuenta con consumo | Mesero: lee; suma el consumo al entregar; cobra cuentas pedidas (exactamente el consumo, efectivo o tarjeta) | Todo (también cobra visitas que no pidieron la cuenta) |
| `ordenes` | Crea en su visita activa de 1 a 3 órdenes por pedido (una por tiempo: primer tiempo, plato fuerte, postre) con números seguidos; lee las suyas; cancela las RECIBIDAS al terminar | Cocina: RECIBIDA→COCINANDO (con minutos)→LISTA. Mesero: LISTA→ENTREGADA | Lee todo; cancela al liberar una mesa |
| `configuracion/restaurante` | Lee el nombre del restaurante (incluso sin sesión) | Lee | Cambia el nombre (2 a 60 caracteres) |
| `contadores/ordenes` | Sube de 1 en 1 al crear su orden | — | — |

**Cuenta y cobro.** `consumoCentavos` de la visita lo sube el mesero en la misma transacción en que
entrega cada orden, y las reglas comprueban que sume exactamente el total de esa orden. Con
consumo mayor que cero el cliente ya no puede "Terminar visita" (liberar la mesa sin pagar): debe
pedir la cuenta, y la mesa la libera el mesero o el admin al cobrar.

```
ACTIVA ──Terminar visita (sin consumo)──▶ CANCELADA
ACTIVA ──Pedir la cuenta──▶ CUENTA_PEDIDA ──Cobrar (efectivo/tarjeta)──▶ CERRADA
```

Un empleado con `activo = false` no puede leer ni escribir nada (salvo su propio perfil, para que
el login le diga que está desactivado).

**Limitación conocida:** sin un servidor propio (Cloud Functions), las reglas no pueden recorrer los
productos del pedido para recalcular el total; el total lo calcula la app al confirmar.

## Publicar las reglas

**Opción A — Consola (más simple):**
1. Firebase Console → Firestore Database → pestaña **Reglas**.
2. Borrar todo, pegar el contenido de `firestore.rules` y pulsar **Publicar**.

**Opción B — Firebase CLI:** desde la raíz del proyecto, `firebase deploy --only firestore`
(usa `firebase.json` y `.firebaserc`; publica también `firestore.indexes.json`).

No hace falta crear índices compuestos: las consultas de la app están diseñadas para usar solo los
índices automáticos de Firestore (por eso `firestore.indexes.json` está vacío).

## Probar las reglas

**Rules Playground (consola):** en la pestaña Reglas → *Rules Playground*. Ejemplos rápidos:
- `get` en `/codigosMesa/1` con *Authenticated* y proveedor `anonymous` → debe ser **denegado**.
- `get` en `/mesas/1` con *Authenticated* → **permitido**.
- `get` en `/mesas/1` sin autenticar → **denegado**.

**Pruebas automáticas con el emulador** (`firestore-tests/`, 26 casos):
1. Instalar Node 20+ y Java 11+. Si no tienes Java en el PATH, puedes usar el que trae Android Studio:
   en PowerShell, `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"` y
   `$env:Path="$env:JAVA_HOME\bin;$env:Path"`.
2. `cd firestore-tests`
3. `npm install`
4. `npm test`

Las pruebas usan un proyecto de demostración local (`demo-ordereasy`): no tocan tu base real.

## Antes de usar la app con las reglas publicadas

1. En Authentication, activar los proveedores **Anónimo** y **Correo/contraseña**.
2. Crear el primer admin a mano:
   - Authentication → Agregar usuario: `admin01@ordereasy.app` con una contraseña.
   - Copiar su **UID**.
   - Firestore → colección `usuarios` → documento con ID = ese UID, con los campos
     `nombre` (string), `usuario` = `admin01` (string), `rol` = `ADMIN` (string), `activo` = `true` (boolean).
3. Entrar a la app como admin y usar **Cargar datos de ejemplo** (versión de desarrollo) para crear
   el menú y las mesas. El resto del personal se crea desde la app.
