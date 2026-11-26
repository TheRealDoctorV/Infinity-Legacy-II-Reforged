// Original addon adapter for exactly Incoming 3.13.0. Client-only target class.
// Append our meshes so Incoming handles model registration, baking, near/far
// rendering and resource reloads through its existing public Parts API.
var O=Java.type('org.objectweb.asm.Opcodes');
var FieldNode=Java.type('org.objectweb.asm.tree.FieldNode');
var InsnList=Java.type('org.objectweb.asm.tree.InsnList');
var InsnNode=Java.type('org.objectweb.asm.tree.InsnNode');
var IntInsnNode=Java.type('org.objectweb.asm.tree.IntInsnNode');
var TypeInsnNode=Java.type('org.objectweb.asm.tree.TypeInsnNode');
var FieldInsnNode=Java.type('org.objectweb.asm.tree.FieldInsnNode');
var MethodInsnNode=Java.type('org.objectweb.asm.tree.MethodInsnNode');
var LdcInsnNode=Java.type('org.objectweb.asm.tree.LdcInsnNode');
function initializeCoreMod(){return {reforged_flight_models:{
 target:{type:'CLASS',name:'ua.zentix.incoming.client.render.WeaponModels$Mesh'},
 transformer:function(c){
  var old=['DRONE_BODY','DRONE_PROP','DRONE_DISC','DRONE_BOOSTER','MISSILE_BODY','MISSILE_WING_L','MISSILE_WING_R','MISSILE_INTAKE','MISSILE_BOOSTER','BOMBER_BODY','BOMBER_DOOR_L_IN','BOMBER_DOOR_L_OUT','BOMBER_DOOR_R_IN','BOMBER_DOOR_R_OUT','BOMB_BODY','ICBM_BODY','ROCKET_BODY','ROCKET_RACK','LOITER_BODY','LOITER_WINGS','LOITER_PROP','LOITER_DISC','INTERCEPTOR_BODY','SAM_PACK'];
  var extra=['HEAVY','BUNKER','CLUSTER','SIEGE','CHARGE','AIRBURST','INCENDIARY','ODIN','SATELLITE','SATELLITE_CLAW_LEFT','SATELLITE_CLAW_RIGHT','HYDROGEN','TACTICAL'];
  var owner=c.name,desc='L'+owner+';',cl=null,values=null,ctor=false,fields=[];
  for(var f=0;f<c.fields.size();f++)if((c.fields.get(f).access&O.ACC_ENUM)!==0)fields.push(c.fields.get(f).name);
  for(var m=0;m<c.methods.size();m++){
   var method=c.methods.get(m);
   if(method.name==='<clinit>')cl=method;
   if(method.name==='$values')values=method;
   if(method.name==='<init>'&&method.desc==='(Ljava/lang/String;ILjava/lang/String;Z)V')ctor=true;
  }
  if(fields.join(',')!==old.join(',')||cl===null||values===null||!ctor)throw new Error('Reforged Arsenal: unsupported Incoming flight Mesh layout; expected 3.13.0');
  var anchor=null;
  for(var n=cl.instructions.getFirst();n!==null;n=n.getNext())if(n.getOpcode()===O.INVOKESTATIC&&n.owner===owner&&n.name==='$values')anchor=n;
  if(anchor===null)throw new Error('Reforged Arsenal: Incoming Mesh initialization changed');
  var add=new InsnList();
  for(var i=0;i<extra.length;i++){
   var field='REFORGED_'+extra[i];
   c.fields.add(new FieldNode(O.ACC_PUBLIC|O.ACC_STATIC|O.ACC_FINAL|O.ACC_ENUM,field,desc,null,null));
   add.add(new TypeInsnNode(O.NEW,owner));add.add(new InsnNode(O.DUP));
   add.add(new LdcInsnNode(field));add.add(new IntInsnNode(O.BIPUSH,old.length+i));
   add.add(new LdcInsnNode('reforged_'+extra[i].toLowerCase()));add.add(new InsnNode(O.ICONST_1));
   add.add(new MethodInsnNode(O.INVOKESPECIAL,owner,'<init>','(Ljava/lang/String;ILjava/lang/String;Z)V',false));
   add.add(new FieldInsnNode(O.PUTSTATIC,owner,field,desc));
  }
  cl.instructions.insertBefore(anchor,add);cl.maxStack=Math.max(cl.maxStack,6);
  values.instructions.clear();values.tryCatchBlocks.clear();
  if(values.localVariables!==null)values.localVariables.clear();
  var a=values.instructions,total=old.length+extra.length;
  a.add(new IntInsnNode(O.BIPUSH,total));a.add(new TypeInsnNode(O.ANEWARRAY,owner));
  for(var j=0;j<total;j++){
   a.add(new InsnNode(O.DUP));a.add(new IntInsnNode(O.BIPUSH,j));
   a.add(new FieldInsnNode(O.GETSTATIC,owner,j<old.length?old[j]:'REFORGED_'+extra[j-old.length],desc));a.add(new InsnNode(O.AASTORE));
  }
  a.add(new InsnNode(O.ARETURN));values.maxStack=4;
  return c;
 }
}};}
