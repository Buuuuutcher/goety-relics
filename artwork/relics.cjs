// Goety Relics • native 16 px sprite source and Wear.java UV painter.
// node relics.cjs <staging directory>  (Node 22+)
const fs=require('node:fs'),path=require('node:path'),z=require('node:zlib'),assert=require('node:assert/strict');
const out=process.argv[2]; assert(out && !path.resolve(out).includes('src'+path.sep));
const colors={}, ramps={
 abcdef:'512a0c 905017 c47a1b f3ad21 ffd757 fff5ae', // gold
 ghijkl:'081f28 0c3e47 086461 10a68f 43e7bc c5fff5', // soul
 mnopqr:'131321 252739 44475c 717a92 b1c5d3 eafaff', // steel
 stuvwx:'1c0c2b 381848 612983 9544c1 d579fb ffdaff', // arcane
 ABCDEF:'320b16 660e1e a61227 da2034 ff5260 ffafb0', // ruby
 GHIJKL:'241418 44211b 733822 a65332 d98145 ffb865', // leather
 MNOPQR:'362627 705443 a58260 d8b687 f5e2bb fffdf0', // ivory
 STUVWX:'081939 103967 1565a5 22ade7 73e6ff e2ffff', // frost
 YZ0123:'142712 2c5023 508432 78ba44 a8ee76 e5ffb2', // leaf
 '456789':'0c122c 172454 294296 4773ce 84adff dbecff', // silk
 '!@#$%^':'271523 47314a 755067 a7798a d6a9bb ffdbe0',
 'zyαβγδ':'1b3336 32585a 507574 759895 b4d3cd e4fff7' // dusk
};
for(const [keys,values] of Object.entries(ramps)) [...keys].forEach((k,i)=>colors[k]=values.split(' ')[i]);

const sprites={
ghost_ring:`
....gggg
...gjkkig
..gklkijg
.gjkgiihgma
.gjigggijqca
.gihggigmpeda
..ghijgm..aca
..anggn...bda
.aeda.....aca
.aeda....abca
.abdba..abca
..acdcbbcca
...abddcba
.....aaaa`,
claw:`
.......g
....g.glg..gg
...glggkg.gkg
...gkghjggljg.g
.g.gjghigigigkg
glghigghghhgjig
gkighijjjihhihg
.gjijjAAAjhihg
.gijjAEDCAhihg
..gikAFDCAihg
...gijABBijhg
...ghikkiihg
...mnpUUTonm
...mgTUVUTgm
....mmmmmmm`,
grasp:`
.......gg
....gggkgg.gg
...gkgqlqggkg
..gqlgkjgqliggg
..gkjgqigjigqig
.ggijgjggiggihg
gqkgippmnnmiihg
gkjmpqqpmnnihg
.gjpqoonpnomhg
..gioongfgnmg
...googfffgnm
...mngffrffgm
...mnogfffgnm
...mgijgfgihm
....mggggggm`,
veil:`
......mmm
...mmmrqm.mm
..mrpmqpmqrpm
..mqpmppmpqpm
..mppmoompopmm
..moonmnnoonqm
.mmnopnmnppmpm
mqpmnonmnmopom
mrpommonnmmnm
.mqppmnqpnnom
..mnonmnrqnm
...mmmmnmprm
...m7666mmqm
...m8rqq86mm
....mmmmmmm`,
bell:`
.....zz
..zzzδγzzz
.zδγzδγzδγzz
.zδγzγβzδγzγz
.zγβzββzγβzβz
.zNHNPHNPHNOz
zzNHNOHNOHNNz
zδγONPOONNNGz.W
zγβNNOPOONGz.WV
.zγPONOPNGz.WV
..zONNNOHGzWV.W
..zHggggggz..WV
..zgUWWVUgz.WV
..zgUTSUTgVV
...zzzzzzz`,
eclipse:`
......gg
...mmgklg.gg
..mqmgllggklg
..mrmqkjmqkjgg
..mqmplimqjgrg
.mmomqpmpjgrpg
mqpmnoqpmnrpmg
mrqomnopmqpnog
.mqpgmmngonog
..mmjgkkgjmg
..moggklkgmm
..momgkjigom
..mqpmggmpqm
..mgjiklkijm
...mmggggmm`,
fault:`
.....sssss
...sswvvvwss
..swvstttsvws
.svvs.....svvs
.sws.......sws
.svs.......svs
.svs..mmm..sus
..svspqqpmsts
...sqrrrqqps
....mpWWqpm
...smsxwvms
..swmswvumvs
..svmwvtsmvs
...smvutsms
.....svus
......ss`,
caldera:`
.......ss
......sxws
..m..swxvts..m
.mpm.swvuts.mpm
.mqomsvuutsmopm
.mppoqwvvwqoppm
.mnoqppwwppqonm
.mpnnooppoonppm
..mQMmnonmMQMm
..MPMMQMMQMOMM
...M.MPMMPM.M
.....MOMMOM
......M..M`,
muster:`
...mmmmm
..mqrqqpm
.mqgggggpm
mqgklllkgnm
mpgkgkgkgnqpm
mogjkkkjgnmpom
.mogjgjgnmmqpm
.mponnnom..mpm
.mpppmm....mom
.mopm.....mpom
.mnom....mpom
..mopmmmmponm
...mopppoonm
....mmnnnmm
......mmm`,
legion:`
....mmmm
...mpqqpm
..mpmAAmpm
.mqmAEECmpmm
.mpmADDCmoqpm
.monmBCmommqpm
.mmpmooom..mom
.mgjppphg..mpm
.mihmmmhg.mpom
.mjhqmqhgmpom
.mihmqmhgponm
..ghqqphgnnm
..gjhihhgm
..ghgghig
..gg..gg`,
barrage:`
...........aaaa
..........aefed
.....ssssaeffda
...ssuvuaeefdda
..sumqpmqedaa.a
.svmpqmqedam
.svmpmqeampm
.sutmoADAnqm
.mqpAAdEDAom
mqopADfefdApm
mrqmADeDdAmqm
mpmeAADCA.mpm
m.aeasBA...m
.aea...A
.aa`,
watch:`
..aa..mmm..aa
.aedaapqpaaeda
.ad0aedddda0ca
.ad1cdeeedc1ca
.abdeeffeddcba
..aeffedddcba
..afedddcccba
.adeeedddddcba
.aabbgggggbbaa
..adg2kg1jgca
..acbg1g0gbba
...abbgggbba
.....aada
......aa`,
skip:`
.........4444
.......4488764
......48755564
....YY76445674
...Y21YYY00464
...Y021212YY74
....YY10Y1Y764
...Y1Y66Y0Y64
.SSYY5677Y654.S
SWS.456778754SW
.S.467888765SVS
..47888876SSVWS
..4666655SWVVS
...4444SWVUSS
......SSSSS`,
drum:`
..G.........G
.GKG.......GKG
..GJGMMMMMGJG
.MQGJGQQQGJGQM
MQPPGJGPGJGPQQM
MPQQPGJGJGQPQPM
sMOPPPGNGPPPNMs
suMMMMMMMMMMMts
svIHstuggutsIus
suJKstgklgtsJus
stIKHgkllkgJIus
.stIJHgkjgJIus
.stIsHIggIJIts
..ssHIJJIHHss
....sssssss`,
pact:`
.....mmmmmm
....mqQQQQpm
....mQPPPOQm
....mQmPPmPm
....mQPOOPPm
.aa.mmpPPmm.aa
aeedgUUVVUgdea
.addjlgQQgljda
..aahgmPPmghaa
....gkQQQQkg
...ghgmPPmghg
...gVgmQQmgVg
...gWgmOOmgWg
...gg.mNNm.gg
.......mm`,
flute:`
...........MM
..........MRQM
.........MRQPOM
........MRQQNM
.......MRmPOa
......MRQPM.a
.....MRmPO..a
....MRQPM..aea
...MRQPO..gajg
..MRmPM..gkjig
.MRQPO..gkjijg
MRQPOM..gjigiig
MQPOM...gig.ghg
.MOM....gg..gg
..M`,
prism:`
.......mm
......mXWm
.....mXXWVm
.....mXWVWm
....mXWljVVm
...mXWlkjVUVm
...mWlkkllVVm
..mWlkwwxwjeVm
..mlkwvvuefddm
.mlkvwvuuaeedcm
.mkvvuutaaeddcm
mvwwvvubccddccbm
mppooonnnnooooom
.mmmmmmmmmmmmmm`,
ember:`
.....S...A
....SW..AEAA
...SXWS.ADEA
..SXWS.AEDDEA
.SXWVS.AEDdCA
.SWVUSACDdeDAA
SXWVWWXAdeedDA
SWVUWWVAddedCA
SVVUUS.AeeddCA
.SWVUS.AcddCA
.SUVVSAcdDDBA
..SUUVAdDCBA
...STVAACBA
....SSSAAA`,
heart:`
.......M.YYYY
......MPY120Y
..aaaaMPY0YYaa
.aeffeaaaafedca
aeffeeeddeeedca
afeeaCCACCaedba
aedACEEDEECAdba
addADEEEEEDAcba
.acACDDDCDCAba
..aaACDDDCAba
...aaACDCAba
....gaACAag
....gkjAjig
.....gkkig
......ggg`,
reins:`
.......GGGggg
.....GGJKKGkjig
...GGKLJIIGijig
..GLKJIGGGGJGig
.GKJIGG.a.GJGig
gkIGG..adaGIGig
gjg...gabggG.gig
.ghg..gWg.g..gjg
..aag.gXg.g..gig
.aedadgWg.g.gjig
GKaada.gigggjihg
GJIG..gkjihkihg
GIG....ggggggg
.G`,
mandate:`
.mm..m..m..mm
mqpmmpmmqmmqpm
mpmoqpqqpqpmpm
.mginnppnniigm
.migjjkkjjgihm
.mpoigAAgiopom
.mnggAECAggonm
.mjgAEFFEAgjgm
.mkgACffCAgjim
.mijgAccAgjihm
.mjhgAAAgihjgm
.mihjiggjihhim
.mqpoonnnoopqm
..mmghjjhgmm
....gg..gg`,
avarice:`
.....aaaaaa
...aaefeedda
..aefeccaacda
.agijga....ada
agjkkig....aca
agjAECA....bda
aigAEDCA...ada
aqgADCAn..abda
aopmAAn..abca
.anoqmaaaabda
..acdeeddcca
...abbcccba
.....aaaaa`,
mirror:`
..GGGGGGGG
.GKJIIIIJKG
GJHGGGGGGHJG
GHG....aaGIHG
GHG..aaedaIHG
.GHGaeedddaHG
..GIadtvvtca
...aetwxvvta
...adwxttuta
...avxtwvtva
...actvwxtba
....actttba
.....aadaa
.......s
.......u`,
codex:`
...GGGGGGGGGG
..GLeeeedeedaG
.GadKLKKJJdaea
.GdGIJJIIIJGJG
.GIGIIIsIIJGJGSS
.GKGJIswsIJIIGSW
.GJGIswxvsJIHGSS
.GKJJIsvutJKIGAA
.GKLLKIAIJLKKGAE
.GJIGGAEAGGIJGAA
.GIJIHACAHIJIGYY
.GHGGGGGGGGGGGY2
.GMQQPPPPPPOMGYY
.GNOOONNNNNNMG
..GGGGGGGGGGG`,
supper:`
....aaaaaa
..aadeedddaa
.aeda....acda
.ada......aca
.aca......aba
..ada....aca
...abaaaaaba
.....aeea
...aaadbaaa
..aecJKJ0dea
..ad0IJ00Kca
..abJG0IJJba
...a00HG0ba
....aabbaa
......A`,
requiem:`
..mmm......mmm
.mpqpmmmmmmqpm
.mpmononnnopom
.mpnpqqqqqpnnm
.moCopppooCEom
.mCAmoQQQmonDm
.mACmQQQQQmnom
.mnCmQmQmQmo0m
.mnAmPQmQPm01m
.mpACmQPQm0Zpm
.mpommnnmmZNpm
.mpmoppppppmpm
.mopmomnnommom
..mm.mmm.mm.mm`,
balance:`
......AAAAA
....AACDDDCAA
...ACBAA.AABA
..ACBA.....ACA
..ACA.....ACA
.ggggg...ADCA
gklkiigggBEA
gkPPjig23MACA
gjiihgP32PMAA
gihhgP23P0MAEA
ghhgQQhQPPMACBA
.ggP2hhPPOMABCA
..MQQPPPOM.ACA
...MPPPOM..ABA
....MMMM....A`,
bane:`
....ggggggg
..ggijjkkjigg
.gkiiggggghjig
gjhg.......gig
ghg....S....ghg
gi...SXWS....ig
.gPMSSWSSSMPg
.MQPMSWWSMPQM
.MQMSXWXXSMQM
.MPMSSWSSSMPM
.MOM.AEDCA.MO
..MMMAECA.MMM
...M..AA..M`,
prison:`
.......S
...S..SWS..S
..SWS.SXS.SWS
..SXS.SXS.SXS
.SSVSSSVSSSVSS
.SUSVWXXXWVSUS
SUSSWUVVVUWSSUS
SUUSWVUAUVWSUUS
SVUSWUAeAUWSUVS
.SVVWAdedAWVVS
.SWXVAdddAVXWS
..SXWVAAAVWXS
...SSVWWWVSS
.....SSVSS
.......S`,
wings:`
.a............a
aeda........adea
afeeca....aceefa
.acedda..addeca
maafeda..adefaam
mqpcafdaadafcpqm
.mrpmaeddeamprm
mmpqpnakkanpqpmm
.mmpqjkllkjqpmm
..mrpgkffkgprm
...mnjieeljinm
..mqmghddhgmqm
..mpm.aea..mpm
..mm...a....mm`
};

function word(v){const b=Buffer.alloc(4);b.writeUInt32BE(v);return b}
function chunk(type,b){const s=Buffer.concat([Buffer.from(type),b]);return Buffer.concat([word(b.length),s,word(z.crc32(s))])}
function png(file,grid,scale=1){
 const w=grid[0].length*scale,h=grid.length*scale,stride=w*4+1,raw=Buffer.alloc(h*stride);
 for(let y=0;y<h;y++)for(let x=0;x<w;x++){
  let k=grid[Math.floor(y/scale)][Math.floor(x/scale)];
  if(k==='.')continue;
  assert(colors[k],file+' '+x+' '+y+' '+k);
  raw.writeUInt32BE(parseInt(colors[k]+'ff',16),y*stride+1+4*x);
 }
 fs.mkdirSync(path.dirname(path.join(out,file)),{recursive:true});
 fs.writeFileSync(path.join(out,file),Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([word(w),word(h),Buffer.from([8,6,0,0,0])])),chunk('IDAT',z.deflateSync(raw)),chunk('IEND',Buffer.alloc(0))]));
}
const grid=(w,h=w,k='.')=>Array.from({length:h},()=>Array(w).fill(k));
const atlas=grid(6*19,5*19);
for(const [i,[id,s]] of Object.entries(sprites).entries()){
 const lines=s.trimEnd().split('\n').slice(1);
 const W=Math.max(...lines.map(l=>l.length)),H=lines.length;
 assert(W<=16&&H<=16,id+W+' '+H);
 const tile=grid(16);
 lines.forEach((row,y)=>[...row].forEach((c,x)=>{
  let u=x+Math.floor((16-W)/2),v=y+Math.floor((16-H)/2);
  tile[v][u]=atlas[1+v+19*Math.floor(i/6)][1+u+19*(i%6)]=c;
 }));
 png('item/'+id+'.png',tile);
}
png('atlas.png',atlas,8);
colors['~']='919191';png('check.png',atlas.map(r=>r.map(c=>c==='.'?'~':c)),9);

// One material key per distinct UV island, in Wear.build declaration order.
// Shared geometry reuses exactly one painted island. No texture reads from old art.
const wear=fs.readFileSync(path.join(__dirname,'../src/main/java/goetyrelics/Wear.java'),'utf8');
const boxes={},paint={
 ghost_ring:'dpjk',muster:'pnik',avarice:'diDE',legion:'piopC',
 veil:'n6qppq',claw:'iUoDhk',grasp:'onjifq',bell:'NUβNOγ',eclipse:'onqjk',
 skip:'675W1',fault:'vuwpqwvv',caldera:'ooopqPQvw',pact:'UVUdPQmi',
 reins:'IJIdijiWld',supper:'ddedcdIJ0B',bane:'jijUjQPUDXA',
 mandate:'ooppipngpDFo',mirror:'JduwxI',codex:'IPJIduEF',drum:'IuQJi',
 requiem:'nCpQPM',balance:'iiiPQPV',prism:'nqjwdf',prison:'UVXUWVDeX',
 ember:'UVWTDDedX',heart:'DEBedj',flute:'Qmdj',watch:'ddeo0',
 barrage:'qopD',wings:'pddcdeeqpqjfeeeeq'
};
for(const [,keys,block] of wear.matchAll(/case ("\w+"(?:,"\w+")*) -> \{([^}]+)\}/g)){
 const list=[...block.matchAll(/cube\(b, (.*?)\);/g)].map(m=>m[1].split(', ').map(parseFloat));
 for(const id of JSON.parse('['+keys+']'))boxes[id]=list;
}
// Bespoke front-face inlays. '+' keeps the shaded base.
const detail={
 ghost_ring:{2:'lkj/kgi/ihg'},muster:{2:'klk/gkg/jkj'},avarice:{2:'gFD/iED/hDC'},
 legion:{1:'nAAn/mDDm/hnnh/gqmq/ghqh/gqph/jihh'},
 veil:{0:'mrqnqrpn/qponnppo/nponnpon/opnnnpon/onnpnpnn/mnmoppnm/mnmpponm',3:'npon/mron/mnqp/mnmp'},
 bell:{0:'γβHγβHγβ/βαHβαHβα/NOHPOHON/ONHONHNN/ONONONNG/HNOTUHNW/GNHUVUWS',3:'OPON/NOPN/ONNO/NOGH',5:'γβ/βδ/αβ/yα'},
 claw:{0:'gjhjhihg/kjgkhjig/jighgihi/ijiiijji/hijjjjih/ghikkiih/ggihhiig',3:'gDDg/DFED/DEDC/gCCg'},
 grasp:{0:'ikmqqmki/jhmponji/iionnoih/pooppnop/nooqpoon/nonppnon/mnnppnnm',3:'pffp/ffff/peep/peed'},
 eclipse:{0:'mpkjjipm/pqkjjikp/pojmmino/nqpnmppn/ognmmngo/nqpiipqn/mnijklmm',3:'gjkg/jlkj/ijki/giig'},
 skip:{0:'88655688/87544578/76544567/65677656/56011065/56122165/56Y00Y65',4:'2102/1011'},
 fault:{5:'XWX/wvs/vus'},caldera:{4:'qponnopq/onppppno',7:'wxv/xwv/vut'},
 pact:{4:'pQQQQp/qPPPPq/UgQQgU/WQPPQW',5:'OOPO/PNNN'},
 reins:{7:'XW/WV/Vi/ih'},supper:{4:'efeedc/dJ0JIb/d0IK0b/cHJ0Ib/acccba'},
 bane:{4:'jkijiijkij/hghVWWVhgh',7:'sWSs/XWWX/BEDB/AACA'},
 mandate:{4:'pqooppoppq/gjiAAAAijg/ijgAEFAgji/gghiDDihgg',7:'dp/qd/pp/dd/vv/EE/DC/DD/tu/st'},
 mirror:{2:'eeuvw/exwuv/xwutu/wutwv/utwvu'},
 codex:{2:'KeeeeeeK/JKKJJJJK/JIIIIIIS/JIHIIHIS/JHIIIHIA/JIHIIHIA/JIHHIIIY/JJIIIIJ1/KIIIJIIK/HHHHHHHH',5:'IduI/dxwd/dvud/IduI'},
 drum:{1:'tuvvvut/JHtutHJ/tKgjgKt/ttklktt/ttgkgtt/sttttts'},
 requiem:{0:'ppoooop/nDnnnnn/DCDonnn/nnnnnon/nonnon0/nnnnn0Z/nDnn0Zn/CCDonon/pnooopp',3:'RQQP/QMQM/PQPQ'},
 balance:{0:'kkjii/jQjih/ijhhg/ihhgg',3:'P23QP/QgPQ2/QhhPO/PPPOO'},
 prism:{0:'mWWXm/lkjWW/jijwv/nvvdd/mppom',2:'XWl/Wlk/lkj',3:'wve/vud/udc'},
 prison:{6:'UWU/VUV/AeA/deD/UVU'},ember:{0:'VVU/XWV/WVU/VUT/UTT',4:'DCA/EDC/deD/ecd/dDA'},
 heart:{0:'eaeade/dDEEDd/dCDDCc/dACCAc'},watch:{0:'feedc/e1g1d/d2g0c/bcccb',3:'dc/1b/cc'},
 wings:{2:'edddcbaaa/ddccbbapq/cbbappqqq/bapppqqqp/ppqqqqpon/pqqppponm',3:'eedddcc/dccbbaa/cbaappq/apppqqp/ppqqppp/pqppoom',4:'fedccc/edcbaa/cbapqq/apqqpp/ppqqpo',7:'eqq/rqp/rqp/qqp/qpo/ppo/pon/ono/nmn',8:'qpq/rqp/qqp/qpo/ppo/oon/non/nmm'}
};
const preview=grid(6*24,5*26,'~');
let faces=0,islands=0;
for(const [i,id] of Object.keys(sprites).entries()){
 const tex=grid(64),list=boxes[id],seen=new Map(),deco=detail[id]||{};
 assert(list?.length,id);
 for(const [u,v,x,y,z,w,h,d] of list){
  faces+=6;
  const key=u+','+v;
  if(seen.has(key)){assert.equal(seen.get(key),[w,h,d].join());continue;}
  const n=seen.size,base=paint[id][n],ramp=Object.keys(ramps).find(r=>r.includes(base));
  assert(ramp,id+' '+n); seen.set(key,[w,h,d].join());islands++;
  const motif=deco[n]?.split('/');
  if(motif)assert(motif.length===h && motif.every(line=>line.length===w),id+' '+n);
  for(const [du,dv,fw,fh,delta,front] of [
    [d,0,w,d,1],[d+w,0,w,d,-2],[0,d,d,h,0],[d,d,w,h,0,1],[d+w,d,d,h,-1],[d+w+d,d,w,h,-1,2]]){
    for(let t=0;t<fh;t++)for(let s=0;s<fw;s++){
     const px=u+du+s,py=v+dv+t;
     assert(px<64&&py<64&&tex[py][px]==='.',id+' UV '+px+','+py);
     let lum=delta+(t===0?1:0)-(t===fh-1&&fh>1?1:0)+(s===0&&t<fh/2&&fw>2?1:0)-(s===fw-1&&fw>1?1:0);
     if(fw>4&&fh>3&&t>0&&t<fh-1)lum+=s===1&&t===1?1:s===fw-2?-1:0;
     const mark=front===1?motif?.[t][s]:front===2&&id==='wings'?motif?.[t][fw-1-s]:null;
     tex[py][px]=mark&&mark!=='+'?mark:ramp[Math.max(0,Math.min(5,ramp.indexOf(base)+lum))];
    }
  }
 }
 assert.equal(seen.size,paint[id].length,id+' '+[...seen.keys()]);
 png('entity/'+id+'.png',tex);
 // Orthographic inspection of the front (back for extended wing), at 1 model pixel per UV pixel.
 const rear=id==='wings',sign=rear?-1:1;
 const minX=Math.min(...list.map(p=>p[2])),minY=Math.min(...list.map(p=>p[3]));
 const maxX=Math.max(...list.map(p=>p[2]+p[5])),maxY=Math.max(...list.map(p=>p[3]+p[6]));
 const ox=(i%6)*24+Math.floor((24-maxX+minX)/2)-minX,oy=Math.floor(i/6)*26+Math.floor((26-maxY+minY)/2)-minY;
 for(const [u,v,x,y,z,w,h,d] of list.slice().sort((a,b)=>sign*((b[4]+(rear?b[7]:0))-(a[4]+(rear?a[7]:0))))){
  for(let j=0;j<h;j++)for(let l=0;l<w;l++){
   const val=tex[v+d+j][u+d+(rear?d+w+w-1-l:l)];assert.notEqual(val,'.');
   preview[Math.round(y+oy)+j][Math.round(x+ox)+l]=val;
  }
 }
}
png('wear.png',preview,6); console.log(islands+' UV islands, '+faces+' faces');

