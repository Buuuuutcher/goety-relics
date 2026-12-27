"""Export the articulated Blockbench project to Minecraft ModelPart geometry."""
import base64,json,math
from pathlib import Path
folder=Path(__file__).resolve().parent
src=folder.parent/'src/main'
model=json.loads((folder/'SpectralHand.bbmodel').read_text('utf8'))
assert model['resolution']==dict(width=64,height=64)
groups={g['uuid']:g for g in model['groups']}
elements={c['uuid']:c for c in model['elements']}
assert {g['name'] for g in groups.values()}=={f'joint{i}_{j}' for i in range(5) for j in range(3)}
lines=['''package goetyrelics;

// Generated from artwork/SpectralHand.bbmodel by artwork/export_hand.py
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;

final class HandMesh {
 static ModelPart bake(){
  var mesh=new MeshDefinition();
  var root=mesh.m_171576_();''']
def numbers(values):
 return ','.join(f'{round(n,6):g}f' for n in values)
def vec(a,b):
 return [a[0]-b[0],b[1]-a[1],a[2]-b[2]]
def visit(nodes,parent='root',pivot=(0,0,0),name='palm',angles=(0,0,0)):
 lines.append(f'  var {name}={parent}.m_171599_("{name}",CubeListBuilder.m_171558_()')
 origin=(0,0,0) if name=='palm' else origins[parent]
 origins[name]=pivot
 for node in nodes:
  if not isinstance(node,str):continue
  c=elements.pop(node)
  assert not any(c.get('rotation',[]))
  u,v=c.get('uv_offset',[0,0])
  pos=vec(c['from'],pivot)
  w,h,d=[round(y-x,5) for x,y in zip(c['from'],c['to'])]
  assert min(w,h,d)>0 and u+2*(w+d)<=64 and v+h+d<=64
  pos[1]-=h
  lines.append(f'    .m_171514_({u},{v}).m_171481_({numbers(pos+[w,h,d])})')
 rot=[math.radians(n) for n in (-angles[0],angles[1],-angles[2])]
 lines.append('    ,PartPose.m_171423_('+numbers(vec(pivot,origin)+rot)+'));')
 for node in nodes:
  if isinstance(node,str):continue
  g=groups.pop(node['uuid'])
  visit(node['children'],name,g['origin'],g['name'],g['rotation'])
origins={}
visit(model['outliner'])
assert not elements and not groups
lines.extend(['  return LayerDefinition.m_171565_(mesh,64,64).m_171564_();',' }','}'])
(src/'java/goetyrelics/HandMesh.java').write_bytes(('\n'.join(lines)+'\n').encode())
(src/'resources/assets/goetyrelics/textures/entity/pursuit.png').write_bytes(base64.b64decode(model['textures'][0]['source'].split(',')[1]))
