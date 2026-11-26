ServerEvents.recipes(event => {
    event.remove({ output: 'minformax:block_replicator' })
    event.shaped(
            Item.of('minformax:block_replicator'),
            [
                    'ABA',
                    'CDC',
                    'ABA'
            ],
            {
                    A: 'minecraft:netherite_block',
                    C: 'forbidden_arcanus:ferrognetic_mixture',
                    D: 'oritech:super_ai_chip',
                    B: 'minformax:quantum_ingot'
            }
    )
});
