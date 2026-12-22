import { app } from './app';
import { env } from './config/env';

const server = app.listen(env.PORT, env.HOST, () => {
  console.log(`[pangora-backend] running at http://${env.HOST}:${env.PORT}/api/v1`);
  console.log(`[pangora-backend] emulator URL: http://10.0.2.2:${env.PORT}/api/v1/`);
});

process.on('SIGTERM', () => {
  server.close(() => process.exit(0));
});
