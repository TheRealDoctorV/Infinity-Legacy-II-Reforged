ServerEvents.recipes(event => {

    event.shaped(
            Item.of('pneumaticcraft:creative_compressed_iron_block'),
            [
                    'ABA',
                    'ACA',
                    'AMA'
            ],
            {
                    M: 'kubejs:industrial_integration_matrix',
                    C: 'fragmentumneoforge:ultimatecapacitor',
                    A: 'allthecompressed:compressed_iron_block_3x',
                    B: 'pneumaticcraft:electrostatic_compressor'
            }
    )
    event.shaped(
            Item.of('pneumaticcraft:creative_compressor'),
            [
                    'ABA',
                    'ACA',
                    'AMA'
            ],
            {
                    B: 'pneumaticcraft:flux_compressor',
                    M: 'kubejs:industrial_integration_matrix',
                    C: 'fragmentumneoforge:ultimatecapacitor',
                    A: 'allthecompressed:compressed_iron_block_3x'
            }
    )
});
