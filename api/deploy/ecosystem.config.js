// Configuración de pm2 en la instancia EC2.
module.exports = {
  apps: [{
    name: 'ordereasy-api',
    script: 'src/server.js',
    cwd: __dirname + '/..',
    instances: 1,
    max_memory_restart: '300M',
    env: {
      NODE_ENV: 'production',
      PORT: 3000,
      HOST: '127.0.0.1',
      GOOGLE_APPLICATION_CREDENTIALS: __dirname + '/../credenciales/cuenta-servicio.json',
      // FIREBASE_PROJECT_ID: 'tu-proyecto', // opcional: se toma de la cuenta de servicio
    },
  }],
};
