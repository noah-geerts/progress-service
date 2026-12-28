for (const key of ['CUBEJS_JWK_URL', 'CUBEJS_JWT_ISSUER', 'CUBEJS_JWT_AUDIENCE', 'CUBEJS_DEV_MODE']) {
  if (!process.env[key]?.trim()) {
    throw new Error(`${key} is required`);
  }
}

module.exports = {
  devServer: process.env.CUBEJS_DEV_MODE === 'true',
  cacheAndQueueDriver: 'memory',
  jwt: {
    jwkUrl: process.env.CUBEJS_JWK_URL,
    issuer: [process.env.CUBEJS_JWT_ISSUER],
    audience: process.env.CUBEJS_JWT_AUDIENCE,
    algorithms: ['RS256'],
  },
  contextToGroups: ({ securityContext }) => {
    const subject = securityContext?.sub;
    return typeof subject === 'string' && subject.trim() ? ['owner'] : [];
  },
};
