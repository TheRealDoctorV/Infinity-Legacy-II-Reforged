// Incoming 3.13.0 is an exact dependency. Extend before values/codecs initialize;
// original ordinals and save/network identifiers are preserved.
var O=Java.type('org.objectweb.asm.Opcodes');
var FieldNode=Java.type('org.objectweb.asm.tree.FieldNode');
var InsnList=Java.type('org.objectweb.asm.tree.InsnList');
var InsnNode=Java.type('org.objectweb.asm.tree.InsnNode');
var IntInsnNode=Java.type('org.objectweb.asm.tree.IntInsnNode');
var TypeInsnNode=Java.type('org.objectweb.asm.tree.TypeInsnNode');
var FieldInsnNode=Java.type('org.objectweb.asm.tree.FieldInsnNode');
var MethodInsnNode=Java.type('org.objectweb.asm.tree.MethodInsnNode');
var LdcInsnNode=Java.type('org.objectweb.asm.tree.LdcInsnNode');
function initializeCoreMod(){return {reforged_weapon_types:{
 target:{type:'CLASS',name:'ua.zentix.incoming.strike.WeaponType'},
 transformer:function(c){
  var owner=c.name,desc='L'+owner+';',spec='Lua/zentix/incoming/strike/WeaponSpec;';
  var old=['DRONE','MISSILE','BUNKER','NUKE','ROCKET','LOITER'];
  var extra=['HEAVY','BUNKER','CLUSTER','SIEGE','AIRBURST','INCENDIARY','ODIN','HYDROGEN'];
  var count=0,cl=null,values=null;
  for(var f=0;f<c.fields.size();f++)if((c.fields.get(f).access&O.ACC_ENUM)!==0)count++;
  for(var m=0;m<c.methods.size();m++){
   var method=c.methods.get(m);if(method.name==='<clinit>')cl=method;if(method.name==='$values')values=method;
  }
  if(count!==6||cl===null||values===null)throw new Error('Reforged Arsenal: unsupported Incoming WeaponType layout');
  var anchor=null;
  for(var n=cl.instructions.getFirst();n!==null;n=n.getNext())if(n.getOpcode()===O.INVOKESTATIC&&n.owner===owner&&n.name==='$values')anchor=n;
  if(anchor===null)throw new Error('Reforged Arsenal: Incoming enum initialization changed');
  var add=new InsnList();
  for(var i=0;i<extra.length;i++){
   var field='REFORGED_'+extra[i];
   c.fields.add(new FieldNode(O.ACC_PUBLIC|O.ACC_STATIC|O.ACC_FINAL|O.ACC_ENUM,field,desc,null,null));
   add.add(new TypeInsnNode(O.NEW,owner));add.add(new InsnNode(O.DUP));add.add(new LdcInsnNode(field));
   add.add(new IntInsnNode(O.BIPUSH,6+i));add.add(new IntInsnNode(O.BIPUSH,6+i));
   add.add(new LdcInsnNode('reforged_'+extra[i].toLowerCase()));add.add(new IntInsnNode(O.BIPUSH,i));
   add.add(new MethodInsnNode(O.INVOKESTATIC,'dk/reforged/arsenal/MissileSpecs','create','(I)'+spec,false));
   add.add(new MethodInsnNode(O.INVOKESPECIAL,owner,'<init>','(Ljava/lang/String;IILjava/lang/String;'+spec+')V',false));
   add.add(new FieldInsnNode(O.PUTSTATIC,owner,field,desc));
  }
  cl.instructions.insertBefore(anchor,add);
  values.instructions.clear();values.tryCatchBlocks.clear();
  if(values.localVariables!==null)values.localVariables.clear();
  var a=values.instructions;a.add(new IntInsnNode(O.BIPUSH,6+extra.length));a.add(new TypeInsnNode(O.ANEWARRAY,owner));
  for(var j=0;j<6+extra.length;j++){
   a.add(new InsnNode(O.DUP));a.add(new IntInsnNode(O.BIPUSH,j));
   a.add(new FieldInsnNode(O.GETSTATIC,owner,j<6?old[j]:'REFORGED_'+extra[j-6],desc));a.add(new InsnNode(O.AASTORE));
  }
  a.add(new InsnNode(O.ARETURN));values.maxStack=4;
  return c;
 }
}};}
