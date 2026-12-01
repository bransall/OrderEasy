/**
 * Arranque en el servidor (EC2). Credenciales: archivo de cuenta de servicio de Firebase indicado
 * en GOOGLE_APPLICATION_CREDENTIALS (nunca se sube al repositorio).
 */
const { initializeApp, applicationDefault } = require('firebase-admin/app');
const { getFirestore } = require('firebase-admin/firestore');
const { getAuth } = require('firebase-admin/auth');
const { crearApp } = require('./app');
const { crearDaosFirestore } = require('./dao/firestore');

const PUERTO = Number(process.env.PORT || 3000);
const HOST = process.env.HOST || '127.0.0.1'; // solo Caddy (HTTPS) la expone hacia afuera

initializeApp({ credential: applicationDefault(), projectId: process.env.FIREBASE_PROJECT_ID });
const db = getFirestore();
const auth = getAuth();

const app = crearApp({
  daos: crearDaosFirestore(db, auth),
  verificarToken: (token) => auth.verifyIdToken(token),
});

app.listen(PUERTO, HOST, () => {
  console.log(`API EasyOrder escuchando en http://${HOST}:${PUERTO}/api/v1`);
});
