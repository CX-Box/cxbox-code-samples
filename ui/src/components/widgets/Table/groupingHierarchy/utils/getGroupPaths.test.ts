import { expect, test } from 'vitest'
import { formGroupPath } from './formGroupPath'
import { getGroupPaths } from './getGroupPaths'

test('keeps an unchecked checkbox and zero at separate levels of the group path', () => {
    const record = { id: '1', vstamp: 0, checkbox: false, number: 0 }

    expect(getGroupPaths(record, ['checkbox', 'number'])).toEqual([formGroupPath(['false']), formGroupPath(['false', '0'])])
})

test.each([[null], [undefined], [''], [[]]])('keeps a record with missing value %j outside the hierarchy', value => {
    const record = { id: '1', vstamp: 0, checkbox: value, number: 0 }

    expect(getGroupPaths(record, ['checkbox', 'number'])).toEqual([])
})
