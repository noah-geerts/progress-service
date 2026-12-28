import assert from 'node:assert/strict';
import { it } from 'node:test';
import { generateKeyPair } from 'jose';

function assertHidden(result, member) {
  // Cube 1.8.47 reports hidden members as HTTP 500, not an authentication error.
  assert.equal(result.status, 500);
  assert.ok(result.error.includes(`You requested hidden member: '${member}'`), result.error);
  assert.equal(result.data, undefined);
}

export function authorization(api) {
  const sessions = { dimensions: ['session.name'] };

  it('lets an owner read their own session names', async () => {
    assert.deepEqual(await api.queryAs('bob', sessions), [{ 'session.name': 'Monday' }]);
  });

  it('requires a token', async () => {
    const result = await api.query(sessions);
    assert.equal(result.status, 403);
    assert.equal(result.data, undefined);
  });

  for (const [reason, claims] of Object.entries({
    expired: { exp: 1 },
    'wrong issuer': { iss: 'https://other.test' },
    'wrong audience': { aud: 'other' },
  })) {
    it(`rejects invalid tokens: ${reason}`, async () => {
      const result = await api.query(sessions, await api.createToken('alice', claims));
      assert.equal(result.status, 403);
      assert.equal(result.data, undefined);
    });
  }

  it('rejects a signature from a different key', async () => {
    const { privateKey } = await generateKeyPair('RS256');
    const result = await api.query(sessions, await api.createToken('alice', {}, privateKey));
    assert.equal(result.status, 403);
    assert.equal(result.data, undefined);
  });

  for (const sub of [undefined, '   ']) {
    it(`denies access with subject ${JSON.stringify(sub)}`, async () => {
      const result = await api.query(sessions, await api.createToken(sub));
      assertHidden(result, 'session.name');
    });
  }

  it('keeps uid private even for the owner', async () => {
    const result = await api.query({ dimensions: ['session.uid'] }, await api.createToken('alice'));
    assertHidden(result, 'session.uid');
  });

  it('returns no sessions for a user without data', async () => {
    assert.deepEqual(await api.queryAs('charlie', sessions), []);
  });

  it('isolates muscle group names across cached queries', async () => {
    const query = { dimensions: ['muscle_group.name'] };
    for (const [uid, name] of [['alice', 'Chest'], ['bob', 'Back'], ['alice', 'Chest']]) {
      assert.deepEqual(await api.queryAs(uid, query), [{ 'muscle_group.name': name }]);
    }
  });

  for (const [cube, count] of Object.entries({
    session: 2, exercise: 2, performed_exercise: 3, performed_set: 4,
  })) {
    it(`isolates ${cube} rows and cached results between users`, async () => {
      const member = `${cube}.count`;
      const query = { measures: [member] };
      for (const [uid, expected] of [['alice', count], ['bob', 1], ['alice', count]]) {
        assert.deepEqual(await api.queryAs(uid, query), [{ [member]: String(expected) }]);
      }
    });
  }
}
