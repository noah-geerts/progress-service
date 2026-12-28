import { randomUUID } from 'node:crypto';
import { once } from 'node:events';
import { readFile } from 'node:fs/promises';
import { createServer } from 'node:http';
import { resolve } from 'node:path';
import { setTimeout as delay } from 'node:timers/promises';
import { exportJWK, generateKeyPair, SignJWT } from 'jose';
import { Client } from 'pg';
import { GenericContainer, Network, TestContainers, Wait } from 'testcontainers';

const root = resolve(import.meta.dirname, '..');
const issuer = 'https://issuer.test';
const audience = 'progress-analytics';

async function startDatabase(network, resources) {
  const host = 'postgres';
  const port = 5432;
  const searchPath = '/liquibase/changelog';
  const changelogDir = 'db/changelog';
  const database = 'progress';
  const user = 'analytics';
  const password = randomUUID();
  const postgres = await new GenericContainer('postgres:16')
    .withNetwork(network)
    .withNetworkAliases(host)
    .withEnvironment({ POSTGRES_DB: database, POSTGRES_USER: user, POSTGRES_PASSWORD: password })
    .withCommand(['postgres', '-p', String(port)])
    .withExposedPorts(port)
    .withWaitStrategy(Wait.forLogMessage('database system is ready to accept connections', 2))
    .start();
  resources.defer(() => postgres.stop());

  const migrations = await new GenericContainer('liquibase/liquibase:4.31.1')
    .withNetwork(network)
    .withCopyDirectoriesToContainer([{
      source: resolve(root, '../service/src/main/resources', changelogDir),
      target: `${searchPath}/${changelogDir}`,
    }])
    .withCommand([
      `--search-path=${searchPath}`,
      `--changelog-file=${changelogDir}/db.changelog-master.xml`,
      `--url=jdbc:postgresql://${host}:${port}/${database}`,
      `--username=${user}`, `--password=${password}`, 'update',
    ])
    .withWaitStrategy(Wait.forOneShotStartup())
    .start();
  await migrations.stop();

  const client = new Client({
    host: postgres.getHost(), port: postgres.getMappedPort(port), database, user, password,
  });
  await client.connect();
  try {
    await client.query(await readFile(new URL('./seed.sql', import.meta.url), 'utf8'));
  } finally {
    await client.end();
  }
  return {
    CUBEJS_DB_TYPE: 'postgres', CUBEJS_DB_HOST: host, CUBEJS_DB_PORT: String(port),
    CUBEJS_DB_NAME: database, CUBEJS_DB_USER: user, CUBEJS_DB_PASS: password,
    CUBEJS_DB_SSL: 'false',
  };
}

async function startAuth(resources) {
  const alg = 'RS256';
  const kid = 'integration';
  const jwksPath = '/jwks';
  const { privateKey, publicKey } = await generateKeyPair(alg);
  const keys = [{ ...await exportJWK(publicKey), kid, alg, use: 'sig' }];
  const server = createServer((request, response) => {
    if (request.url !== jwksPath) return response.writeHead(404).end();
    response.writeHead(200, { 'Content-Type': 'application/json' }).end(JSON.stringify({ keys }));
  });
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  resources.use(server);
  const { port } = server.address();
  await TestContainers.exposeHostPorts(port);

  function createToken(sub, claims = {}, key = privateKey) {
    return new SignJWT({ sub, iss: issuer, aud: audience, exp: Math.floor(Date.now() / 1000) + 300, ...claims })
      .setProtectedHeader({ alg, kid })
      .setIssuedAt()
      .sign(key);
  }
  return { createToken, url: `http://host.testcontainers.internal:${port}${jwksPath}` };
}

export async function startCube(resources) {
  const port = 4000;
  const network = await new Network().start();
  resources.defer(() => network.stop());
  const database = await startDatabase(network, resources);
  const { createToken, url } = await startAuth(resources);
  const image = await GenericContainer.fromDockerfile(root).build();
  const cube = await image.withNetwork(network)
    .withNetworkAliases('cube')
    .withEnvironment({
      ...database,
      CUBEJS_DEV_MODE: 'false',
      CUBEJS_JWK_URL: url,
      CUBEJS_JWT_ISSUER: issuer,
      CUBEJS_JWT_AUDIENCE: audience,
      CUBEJS_TELEMETRY: 'false',
      PORT: String(port),
    })
    .withExposedPorts(port)
    .withWaitStrategy(Wait.forHttp('/livez', port))
    .withStartupTimeout(90000)
    .start();
  resources.defer(() => cube.stop());
  const endpoint = `http://${cube.getHost()}:${cube.getMappedPort(port)}/cubejs-api/v1/load`;

  async function query(body, token) {
    const signal = AbortSignal.timeout(30000);
    while (true) {
      const response = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', ...(token && { Authorization: `Bearer ${token}` }) },
        body: JSON.stringify({ query: body }),
        signal,
      });
      const result = await response.json();
      if (result.error !== 'Continue wait') return { status: response.status, ...result };
      await delay(250, undefined, { signal });
    }
  }

  async function queryAs(uid, body) {
    const result = await query(body, await createToken(uid));
    if (result.status !== 200 || !Array.isArray(result.data)) {
      throw new Error(`Cube query failed (${result.status}): ${JSON.stringify(result)}`);
    }
    return result.data;
  }

  await queryAs('alice', { measures: ['session.count'] });
  return { createToken, query, queryAs };
}
