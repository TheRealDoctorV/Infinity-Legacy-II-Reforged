// Infinity Legacy II: repeatable late-Mekanism progression.
// Four alloys per batch keeps a Creative Factory upgrade (12 alloys,
// including its two Creative Control Circuits) at three batches.
// Existing block packing/unpacking recipes remain unchanged.
ServerEvents.recipes(event => {
    event.shaped('4x evolvedmekanism:alloy_creative', [
        'EIE',
        'SNS',
        'EME'
    ], {
        E: 'evolvedmekanism:alloy_exoversal',
        I: 'mekanism_extras:infinite_control_circuit',
        S: 'mekanism_extras:alloy_spectrum',
        N: 'minecraft:nether_star',
        M: 'evolvedmekanism:multiversal_control_circuit'
    }).id('kubejs:creative_alloy/mekanism_progression');
});
