# API REST de EasyOrder

Servicio web propio de EasyOrder (Node.js + Express) desplegado en **AWS EC2**. Expone la gestión de
datos maestros (menú, mesas, usuarios, restaurante), el registro del personal y los reportes. Guarda
en la misma base Cloud Firestore que usa la app, con **Firebase Admin SDK**.

```
App Android ── HTTPS (Retrofit) ──► Caddy (443, Let's Encrypt) ──► API Node/Express (127.0.0.1:3000) ──► Firestore
                                    └────────────── instancia EC2 Ubuntu ──────────────┘
```

## Arquitectura (patrón DAO)

| Capa | Archivos | Qué hace |
|---|---|---|
| Rutas | `src/app.js` | Endpoints REST, validación y códigos HTTP |
| Seguridad | `src/middleware/autenticacion.js` | Verifica el token de Firebase y el rol del empleado en Firestore |
| Validación | `src/validacion.js` | Mismas reglas que la app (`ValidacionAdmin`, `Credenciales`) |
| DAO | `src/dao/firestore.js` | `ProductoDao`, `CategoriaDao`, `MesaDao`, `UsuarioDao`, `RestauranteDao`, `ReporteDao` sobre Firestore |
| Pruebas | `test/` | 18 pruebas automáticas con DAO en memoria (`npm test`) |

## Endpoints (`/api/v1`)

Autenticación: cabecera `Authorization: Bearer <idToken de Firebase>`.
Roles: **Público**, **Sesión** (cualquier usuario con sesión, incluido el cliente anónimo),
**Personal** (cocina, mesero o admin activos), **Admin**.

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/salud` | Público | Estado del servicio |
| GET | `/restaurante` | Público | Nombre del restaurante |
| PUT | `/restaurante` | Admin | Cambiar nombre `{nombre}` |
| GET | `/categorias` | Sesión | Categorías del menú |
| GET | `/productos?categoriaId=` | Sesión | Productos (todos o de una categoría) |
| GET | `/productos/{id}` | Sesión | Un producto |
| POST | `/productos` | Admin | Crear `{nombre, descripcion?, precio, categoriaId, fotoUrl?, disponible?, id?}` |
| PUT | `/productos/{id}` | Admin | Editar (mismos campos) |
| PATCH | `/productos/{id}/disponibilidad` | Admin | `{disponible: true/false}` |
| DELETE | `/productos/{id}` | Admin | Eliminar |
| GET | `/mesas` · `/mesas/{n}` | Personal | Mesas y su estado |
| GET | `/mesas/{n}/codigo` | Admin | Código secreto de la mesa (QR) |
| POST | `/mesas` | Admin | Crear mesa `{numero}` (genera el código) |
| POST | `/mesas/{n}/codigo` | Admin | Regenerar código |
| DELETE | `/mesas/{n}` | Admin | Eliminar (solo si está libre) |
| POST | `/registro` | Público | Un empleado crea su cuenta `{nombre, usuario, password, rol: COCINA/MESERO}`; queda **pendiente** |
| GET | `/usuarios?pendientes=true` | Admin | Usuarios (o solo los pendientes de aprobar) |
| GET | `/usuarios/{uid}` | Admin | Un usuario |
| POST | `/usuarios` | Admin | Crear usuario activo `{nombre, usuario, password, rol}` |
| PUT | `/usuarios/{uid}` | Admin | Editar `{nombre, rol}` |
| PATCH | `/usuarios/{uid}/activo` | Admin | Activar/aprobar o desactivar `{activo}` |
| DELETE | `/usuarios/{uid}` | Admin | Eliminar cuenta y perfil |
| GET | `/reportes/resumen?periodo=hoy\|semana\|mes` | Admin | Órdenes, ingresos, cobros por forma de pago, mesas ocupadas |
| GET | `/ordenes?periodo=&limite=&despues=` | Admin | Historial paginado |

Errores: `{"error": {"codigo": "DATOS_INVALIDOS", "mensaje": "Revisa los datos ingresados: Precio", "campo": "Precio"}}`
con 400, 401, 403, 404, 409 o 429.

**Sincronización sin conexión:** `POST /productos` acepta un `id` generado por el teléfono. Si la app
reintenta la misma operación al volver la conexión, la API no duplica el producto (responde 200 con
el existente). `DELETE` también se puede repetir sin error.

**Seguridad:** HTTPS obligatorio (Caddy), verificación del token de Firebase en cada petición, rol
revisado en el servidor, usuarios desactivados bloqueados, nadie puede registrarse como ADMIN,
límite de intentos en `/registro`, cabeceras de seguridad (helmet), cuerpo limitado a 50 KB y la API
solo escucha en `127.0.0.1` (el puerto 3000 no está abierto en el grupo de seguridad).

## Ejecutar las pruebas

```bash
cd api
npm install
npm test
```

## Despliegue en AWS EC2

1. **Cuenta de servicio de Firebase:** consola de Firebase → ⚙️ Configuración del proyecto →
   Cuentas de servicio → *Generar nueva clave privada*. Guarda el JSON; **no lo subas a GitHub**.
2. **Instancia:** EC2 → *Launch instance* → Ubuntu Server 24.04 LTS → `t2.micro` o `t3.micro`
   (capa gratuita) → crea un par de claves `.pem`.
   Grupo de seguridad: SSH (22) solo desde *My IP*, HTTP (80) y HTTPS (443) desde cualquier lugar.
3. **Elastic IP** (para que la IP no cambie al reiniciar): EC2 → Elastic IPs → *Allocate* → *Associate* a la instancia.
4. **Copiar la API y la clave** (desde tu PC, en la carpeta del proyecto):
   ```bash
   scp -i clave.pem -r api ubuntu@IP:~/
   scp -i clave.pem cuenta-servicio.json ubuntu@IP:~/api/credenciales/cuenta-servicio.json
   ```
   (o `git clone` del repositorio en la instancia y luego copiar solo la clave).
5. **Instalar** (en la instancia):
   ```bash
   ssh -i clave.pem ubuntu@IP
   cd ~/api && bash deploy/instalar.sh IP-CON-GUIONES.sslip.io
   ```
6. **Probar:** `curl https://IP-CON-GUIONES.sslip.io/api/v1/salud` y la prueba completa
   `bash deploy/probar.sh https://IP-CON-GUIONES.sslip.io admin01 <clave> <Web API key>`.

Comandos útiles en la instancia: `pm2 status`, `pm2 logs ordereasy-api`, `pm2 restart ordereasy-api`.
