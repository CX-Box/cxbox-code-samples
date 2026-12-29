import { FieldType } from '@cxbox-ui/schema'
import { expect, test, vi } from 'vitest'
import { getGroupingFieldKeys } from './getGroupingFieldKeys'

vi.mock('@interfaces/widget', () => ({ CustomFieldTypes: { MultipleSelect: 'multipleSelect' } }))

test('uses only configured grouping fields of supported types, in widget column order', () => {
    const fields = [
        { key: 'text', type: FieldType.text },
        { key: 'percent', type: FieldType.percent },
        { key: 'checkbox', type: FieldType.checkbox },
        { key: 'multipleSelect', type: 'multipleSelect' },
        { key: 'input', type: FieldType.input },
        { key: 'multifield', type: FieldType.multifield },
        { key: 'hidden', type: FieldType.hidden },
        { key: 'number', type: FieldType.number },
        { key: 'unconfiguredMoney', type: FieldType.money }
    ]

    const configured = ['number', 'hidden', 'multifield', 'multipleSelect', 'input', 'checkbox', 'percent', 'text', 'removed']
    expect(getGroupingFieldKeys(fields, configured)).toEqual(['text', 'checkbox', 'multipleSelect', 'number'])
})

test('ignores metadata that only configures an unsupported type', () => {
    expect(getGroupingFieldKeys([{ key: 'percent', type: FieldType.percent }], ['percent'])).toEqual([])
})
