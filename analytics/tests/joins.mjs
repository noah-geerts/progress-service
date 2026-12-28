import assert from 'node:assert/strict';
import { it } from 'node:test';

export function joins(api) {
  const sets = { measures: ['performed_set.count'] };

  it('groups sets by exercise across sessions', async () => {
    const rows = await api.queryAs('alice', {
      ...sets, dimensions: ['exercise.name'], order: { 'exercise.name': 'asc' },
    });
    assert.deepEqual(rows, [
      { 'exercise.name': 'Bench press', 'performed_set.count': '3' },
      { 'exercise.name': 'Plank', 'performed_set.count': '1' },
    ]);
  });

  it('groups sets by session day without including another user on the same day', async () => {
    const rows = await api.queryAs('alice', {
      ...sets,
      timeDimensions: [{ dimension: 'session.date', granularity: 'day' }],
      order: { 'session.date': 'asc' },
    });
    assert.deepEqual(rows.map(row => [row['session.date.day'], row['performed_set.count']]), [
      ['2025-01-06T00:00:00.000', '3'],
      ['2025-01-07T00:00:00.000', '1'],
    ]);
  });

  it('preserves ungrouped exercises and isolates muscle groups through three joins', async () => {
    const query = {
      ...sets, dimensions: ['exercise.name', 'muscle_group.name'], order: { 'exercise.name': 'asc' },
    };
    assert.deepEqual(await api.queryAs('alice', query), [
      { 'exercise.name': 'Bench press', 'muscle_group.name': 'Chest', 'performed_set.count': '3' },
      { 'exercise.name': 'Plank', 'muscle_group.name': null, 'performed_set.count': '1' },
    ]);
    assert.deepEqual(await api.queryAs('bob', query), [
      { 'exercise.name': 'Row', 'muscle_group.name': 'Back', 'performed_set.count': '1' },
    ]);
  });

  it('counts each session once when joined to multiple sets', async () => {
    const rows = await api.queryAs('alice', {
      measures: ['session.count', 'performed_set.count'],
      timeDimensions: [{ dimension: 'session.date', dateRange: ['2025-01-06', '2025-01-06'] }],
    });
    assert.deepEqual(rows, [{ 'session.count': '1', 'performed_set.count': '3' }]);
  });
}
