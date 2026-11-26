// Transform the original CE mixin as the loader reads it. Never rewrite its JAR.
var ASMAPI = Java.type('net.neoforged.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');

function initializeCoreMod() {
    return {
        'ce_provider_slot_validation': {
            'target': {'type': 'CLASS', 'name': 'com.beiwu.thaumicenergistics_ce.mixin.PatternProviderMenuEssentiaMixin'},
            'transformer': function(c) {
                var desc = '(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/item/ItemStack;)Z';
                var guard = 'dk/ilii/compat/ce/EssentiaSlotGuard';
                var helper = 'ilii$ceAllowsEssentiaSlot';
                var method = null;
                for (var i=0;i<c.methods.size();i++) {
                    var m=c.methods.get(i);
                    if (m.name == helper) throw 'ILII Compat: CE already patched; use the original upstream CE JAR.';
                    if (m.name == 'isValidForSlot' && m.desc == desc) {
                        if (method != null) throw 'ILII Compat: unexpected duplicate CE slot validation.';
                        method=m;
                    }
                }
                if (method == null) {
                    ASMAPI.log('INFO','[ILII COMPAT] CE no longer declares the conflicting slot override; relocation not needed.');
                    return c;
                }
                var call=null;
                for (var j=0;j<method.instructions.size();j++) {
                    var n=method.instructions.get(j);
                    if(n.getOpcode()==Opcodes.INVOKESPECIAL && n.name=='isValidForSlot') {
                        if(call!=null || n.owner!='appeng/menu/AEBaseMenu' || n.desc!=desc)
                            throw 'ILII Compat: CE slot fallback changed; update compatibility mod before continuing.';
                        call=n;
                    }
                }
                if(call==null) throw 'ILII Compat: CE slot validation changed; refusing an incomplete patch.';
                var a2=call.getPrevious(), a1=a2.getPrevious(), a0=a1.getPrevious();
                var args=[a0,a1,a2];
                for(var k=0;k<3;k++) if(args[k].getOpcode()!=Opcodes.ALOAD || args[k]['var']!=k)
                    throw 'ILII Compat: unexpected CE fallback arguments.';
                for(var k=0;k<3;k++) method.instructions.remove(args[k]);
                method.instructions.set(call,new InsnNode(Opcodes.ICONST_1));
                method.name=helper;
                if(!c.interfaces.contains(guard)) c.interfaces.add(guard);
                ASMAPI.log('INFO','[ILII COMPAT] Relocated CE slot guard; ME Soul Card override preserved.');
                return c;
            }
        }
    };
}
