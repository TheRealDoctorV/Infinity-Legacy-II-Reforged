ServerEvents.recipes(event => {
    event.shaped(
        Item.of('silentgems:rose_quartz', 8),
        [
            'AAA',
            'A A',
            'AAA'
        ],
        {
            A: 'mysticalagriculture:rose_quartz_essence'
        }
    )

    event.shaped(
        Item.of('silentgems:rose_quartz_block'),
        [
            'AAA',
            'AAA',
            'AAA'
        ],
        {
            A: 'mysticalagriculture:rose_quartz_essence'
        }
    )
})
