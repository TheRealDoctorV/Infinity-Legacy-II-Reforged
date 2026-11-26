const MegaExtendedTextureRL = Java.loadClass('net.minecraft.resources.ResourceLocation')

MMREvents.machines(event => {
  event.create("mmr:mega_extended_compressor_controller")
    .name("Mega Extended Compressor")
    .color("#ff8489A0")
  .texture(MegaExtendedTextureRL.parse('modular_machinery_reborn:energy_input_hatch_ultimate'), false, MegaExtendedTextureRL.parse('modern_industrialization:block/clean_stainless_steel_machine_casing'), MegaExtendedTextureRL.parse('modular_machinery_reborn:block/overlay_energyinputhatch_ultimate'))
  .texture(MegaExtendedTextureRL.parse('modular_machinery_reborn:item_input_bus_ludicrous'), false, MegaExtendedTextureRL.parse('modern_industrialization:block/clean_stainless_steel_machine_casing'), MegaExtendedTextureRL.parse('modular_machinery_reborn:block/overlay_inputbus_ludicrous'))
  .texture(MegaExtendedTextureRL.parse('modular_machinery_reborn:item_output_bus_ludicrous'), false, MegaExtendedTextureRL.parse('modern_industrialization:block/clean_stainless_steel_machine_casing'), MegaExtendedTextureRL.parse('modular_machinery_reborn:block/overlay_outputbus_ludicrous'))
 .structure(
MMRStructureBuilder.create()
.pattern(
[
  [
    "aba                       aba",
    "aba                       aba",
    "aba       aa     aa       aba",
    "          aa     aa          ",
    "          abbbbbbba          ",
    "          aa     aa          ",
    "aba       aa     aa       aba",
    "aba                       aba",
    "aba                       aba"
  ],
  [
    " ab                       ba ",
    " aba                     aba ",
    " aba      aacccccaa      aba ",
    "          addddddda          ",
    "       bbbbdddddddbbbb       ",
    "          addddddda          ",
    " aba      aacccccaa      aba ",
    " aba                     aba ",
    " ab                       ba "
  ],
  [
    "                             ",
    "  aba                   aba  ",
    "  aba                   aba  ",
    "        ddddddddddddd        ",
    "      bbdddddddddddddbb      ",
    "        ddddddddddddd        ",
    "  aba                   aba  ",
    "  aba                   aba  ",
    "                             "
  ],
  [
    "                             ",
    "   aba                 aba   ",
    "   aba                 aba   ",
    "       ddddddddddddddd       ",
    "    bbbdddddddddddddddbbb    ",
    "       ddddddddddddddd       ",
    "   aba                 aba   ",
    "   aba                 aba   ",
    "                             "
  ],
  [
    "                             ",
    "    ab                 ba    ",
    "    aba               aba    ",
    "     dddddd       dddddd     ",
    "    bddddddefeeefeddddddb    ",
    "     dddddd       dddddd     ",
    "    aba               aba    ",
    "    ab                 ba    ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "     aba             aba     ",
    "     dddd           dddd     ",
    "   bbddddee g   g eeddddbb   ",
    "     dddd           dddd     ",
    "     aba             aba     ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "      ab             ba      ",
    "    dddda           adddd    ",
    "  bbddddee  g   g  eeddddbb  ",
    "    dddda           adddd    ",
    "      ab             ba      ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "                             ",
    "   ddddaba         abadddd   ",
    "  bddddee   g   g   eeddddb  ",
    "   ddddaba         abadddd   ",
    "                             ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "                             ",
    "   ddd  aba       aba  ddd   ",
    "  bdddee   egeeege   eedddb  ",
    "   ddd  aba       aba  ddd   ",
    "                             ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "            eehee            ",
    "   ddd   abaeeeeeaba   ddd   ",
    "  bddde   eegeeegee   edddb  ",
    "   ddd   abaeeeeeaba   ddd   ",
    "            eeeee            ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "           eekmjee           ",
    "  ddd     aeeeeeeea     ddd  ",
    " bddde   ieegeeegeei   edddb ",
    "  ddd     aeeeeeeea     ddd  ",
    "           eeeeeee           ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          eee   eee          ",
    "  ddd   lleee   eeell   ddd  ",
    " bddde  leeegnongeeel  edddb ",
    "  ddd   lleee   eeell   ddd  ",
    "          eee   eee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          ee     ee          ",
    "  ddd   iiee     eeii   ddd  ",
    " bdddfggggggg p gggggggfdddb ",
    "  ddd   iiee     eeii   ddd  ",
    "          ee     ee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          ee     ee          ",
    "  ddd   llee     eell   ddd  ",
    " bddde  lleeg p geell  edddb ",
    "  ddd   llee     eell   ddd  ",
    "          ee     ee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          ee     ee          ",
    "  ddd   llee     eell   ddd  ",
    " bddde  leeeg p geell  edddb ",
    "  ddd   llee     eell   ddd  ",
    "          ee     ee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          ee     ee          ",
    "  ddd   iiee     eeii   ddd  ",
    " bdddfggggggg p gggggggfdddb ",
    "  ddd   iiee     eeii   ddd  ",
    "          ee     ee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "          eee   eee          ",
    "  ddd   lleee   eeell   ddd  ",
    " bddde  leeegnongeeel  edddb ",
    "  ddd   lleee   eeell   ddd  ",
    "          eee   eee          ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "           eeeeeee           ",
    "  ddd     aeeeeeeea     ddd  ",
    " bddde   ieegeeegeei   edddb ",
    "  ddd     aeeeeeeea     ddd  ",
    "           eeeqeee           ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "            eeeee            ",
    "   ddd   abaeeeeeaba   ddd   ",
    "  bddde   eegeeegee   edddb  ",
    "   ddd   abaeeeeeaba   ddd   ",
    "            eeeee            ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "                             ",
    "   ddd  aba       aba  ddd   ",
    "  bdddee    geeeg    eedddb  ",
    "   ddd  aba       aba  ddd   ",
    "                             ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "                             ",
    "   ddddaba         abadddd   ",
    "  bddddee   g   g   eeddddb  ",
    "   ddddaba         abadddd   ",
    "                             ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "      ab             ba      ",
    "    dddda           adddd    ",
    "  bbddddee  g   g  eeddddbb  ",
    "    dddda           adddd    ",
    "      ab             ba      ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "                             ",
    "     aba             aba     ",
    "     dddd           dddd     ",
    "   bbddddeeeg   geeeddddbb   ",
    "     dddd           dddd     ",
    "     aba             aba     ",
    "                             ",
    "                             "
  ],
  [
    "                             ",
    "    ab                 ba    ",
    "    aba               aba    ",
    "     dddddd       dddddd     ",
    "    bddddddefeeefeddddddb    ",
    "     dddddd       dddddd     ",
    "    aba               aba    ",
    "    ab                 ba    ",
    "                             "
  ],
  [
    "                             ",
    "   aba                 aba   ",
    "   aba                 aba   ",
    "       ddddddddddddddd       ",
    "    bbbdddddddddddddddbbb    ",
    "       ddddddddddddddd       ",
    "   aba                 aba   ",
    "   aba                 aba   ",
    "                             "
  ],
  [
    "                             ",
    "  aba                   aba  ",
    "  aba                   aba  ",
    "        ddddddddddddd        ",
    "      bbdddddddddddddbb      ",
    "        ddddddddddddd        ",
    "  aba                   aba  ",
    "  aba                   aba  ",
    "                             "
  ],
  [
    " ab                       ba ",
    " aba                     aba ",
    " aba      aacccccaa      aba ",
    "          addddddda          ",
    "       bbbbdddddddbbbb       ",
    "          addddddda          ",
    " aba      aacccccaa      aba ",
    " aba                     aba ",
    " ab                       ba "
  ],
  [
    "aba                       aba",
    "aba                       aba",
    "aba       aa     aa       aba",
    "          aa     aa          ",
    "          abbbbbbba          ",
    "          aa     aa          ",
    "aba       aa     aa       aba",
    "aba                       aba",
    "aba                       aba"
  ]
]
)
.keys(
{
  "a": "modern_industrialization:clean_stainless_steel_machine_casing",
  "b": "modular_machinery_reborn:casing_plain[connect_textures\u003dtrue]",
  "c": "oritech:reactor_wall",
  "d": "mekanism_extras:naquadah_reactor_casing",
  "e": "mekanismgenerators:fusion_reactor_frame",
  "f": "oritech:reactor_condenser",
  "g": "oritech:reactor_heat_pipe",
  "h": "modular_machinery_reborn:energyinputhatch_ultimate[connect_textures\u003dtrue]",
  "i": "modern_industrialization:kanthal_coil",
  "j": "modular_machinery_reborn:inputbus_ludicrous[connect_textures\u003dtrue]",
  "k": "modular_machinery_reborn:outputbus_ludicrous[connect_textures\u003dtrue]",
  "l": "hostile_neural_industrialization:prediction_machine_casing",
  "n": "oritech:reactor_reflector",
  "o": "oritech:machine_core_7[core_used\u003dfalse]",
  "p": "oritech:reactor_vent",
  "q": "extendedcrafting:compressor[facing\u003deast]"
}
))
})