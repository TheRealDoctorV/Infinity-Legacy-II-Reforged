var ASMAPI = Java.type('net.neoforged.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');

function initializeCoreMod() {
    return {
        'appliedenhancements_jei_config_api': {
            'target': {'type': 'CLASS', 'name': 'com.appliedenhancements.integration.jei.JeiItemContextMenuHandler'},
            'transformer': function(c) {
                var accessors=0, interfaces=0;
                for(var i=0;i<c.methods.size();i++) {
                    var insns=c.methods.get(i).instructions;
                    for(var j=0;j<insns.size();j++) {
                        var n=insns.get(j);
                        if(n.getOpcode()==Opcodes.INVOKESTATIC && n.owner=='mezz/jei/common/Internal' && n.name=='getJeiClientConfigs') {
                            if(n.desc!='()Lmezz/jei/common/config/IJeiClientConfigs;') throw 'ILII Compat: JEI accessor descriptor changed.';
                            n.name='getClientConfigs'; n.desc='()Lmezz/jei/common/config/IClientConfigs;'; accessors++;
                        }
                        if(n.getOpcode()==Opcodes.INVOKEINTERFACE && n.owner=='mezz/jei/common/config/IJeiClientConfigs') {
                            if(n.name!='getClientConfig' || n.desc!='()Lmezz/jei/common/config/IClientConfig;') throw 'ILII Compat: JEI interface call changed.';
                            n.owner='mezz/jei/common/config/IClientConfigs'; interfaces++;
                        }
                    }
                }
                if(accessors!=interfaces || accessors>1) throw 'ILII Compat: Applied Enhancements JEI API patch only partially matched.';
                ASMAPI.log('INFO','[ILII COMPAT] Applied Enhancements JEI config API: '+accessors+' legacy call pair(s) updated.');
                return c;
            }
        }
    };
}
