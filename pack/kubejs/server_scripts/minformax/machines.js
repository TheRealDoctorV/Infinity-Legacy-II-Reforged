ServerEvents.recipes(event => {
    event.remove({ output: 'minformax:scanner' })

    event.shaped(
            Item.of('minformax:scanner'),
            [
                    'AAA',
                    'BCB',
                    'AAA'
            ],
            {
                    C: 'actuallyadditions:lens_of_the_miner',
                    B: 'powah:dielectric_rod',
                    A: 'minecraft:diamond'
            }
    )
        event.remove({ output: 'minformax:farmer' })

    event.shaped(
            Item.of('minformax:farmer'),
            [
                    'ABA',
                    'CDC',
                    'ABA'
            ],
            {
                    B: 'industrialforegoing:simulated_hydroponic_bed',
                    A: 'minformax:quantum_ingot',
                    C: 'reliquary:fertile_lily_pad',
                    D: 'allthemodium:allthemodium_hoe'
            }
    )
        event.remove({ output: 'minformax:fluid_replicator' })

    event.shaped(
            Item.of('minformax:fluid_replicator'),
            [
                    'ABA',
                    'CDC',
                    'ABA'
            ],
            {
                    A: 'minecraft:netherite_block',
                    C: 'mekanism:ultimate_fluid_tank',
                    D: 'oritech:super_ai_chip',
                    B: 'minformax:quantum_ingot'
            }
    )
        event.remove({ output: 'minformax:ore_coalescer' })

    event.shaped(
            Item.of('minformax:ore_coalescer'),
            [
                    'ABA',
                    'BCB',
                    'ABA'
            ],
            {
                    C: 'mekanism:atomic_disassembler',
                    A: 'advancednetherite:netherite_diamond_block',
                    B: 'mekanism:ultimate_control_circuit'
            }
    )
        event.remove({ output: 'minformax:index_inscriber' })

    event.shaped(
            Item.of('minformax:index_inscriber'),
            [
                    'ABA',
                    'CDC',
                    'ABA'
            ],
            {
                    B: 'mekanism:ultimate_tier_installer',
                    A: 'avaritia:crystal_matrix',
                    C: 'mob_grinding_utils:tinted_glass',
                    D: 'irons_spellbooks:ruined_book'
            }
    )
        event.remove({ output: 'minformax:eternal_generator' })

    event.shaped(
            Item.of('minformax:eternal_generator'),
            [
                    'ABA',
                    'CDC',
                    'ABA'
            ],
            {
                    C: 'draconicevolution:dragon_heart',
                    A: 'avaritia:neutron',
                    D: 'advanced_ae:quantum_core',
                    B: 'bigreactors:insanite_block'
            }
    )
        event.remove({ output: 'minformax:memory_shard' })

    event.shaped(
            Item.of('minformax:memory_shard'),
            [
                    ' AB',
                    'ACA',
                    'BA '
            ],
            {
                    C: 'enderio:weather_crystal',
                    B: 'powah:nitro_crystal_block',
                    A: 'mysticalagriculture:supremium_gemstone'
            }
    )
        event.remove({ output: 'minformax:chaos_shard' })

    event.shaped(
            Item.of('minformax:chaos_shard'),
            [
                    ' AB',
                    'ACA',
                    'BA '
            ],
            {
                    C: 'draconicevolution:dragon_heart',
                    A: 'cataclysm:cursium_block',
                    B: '#kubejs:dragonsteel_blocks'
            }
    )
});
