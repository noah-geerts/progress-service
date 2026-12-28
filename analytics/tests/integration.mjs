import { after, before, describe } from 'node:test';
import { startCube } from './setup.mjs';
import { authorization } from './authorization.mjs';
import { joins } from './joins.mjs';

const resources = new AsyncDisposableStack();
const api = {};
after(() => resources.disposeAsync());
before(async () => Object.assign(api, await startCube(resources)));

describe('authorization', () => authorization(api));
describe('joins', () => joins(api));
