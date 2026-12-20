import json, os, shutil
from pathlib import Path

root=Path(__file__).resolve().parent
base=Path(os.environ['APPDATA'])/'red.ghs.axolotl'
profile=base/'profiles/GT_New_Horizons_2.9.3_Java_17-26'
patch=profile/'.axolotl/multimc'
meta=base/'meta'
client=root.parent/'build/client'
client.mkdir(parents=True,exist_ok=True)
if not (client/'mods').exists():
    for folder in ('mods','config','scripts','datapacks','falsepattern'):
        shutil.copytree(profile/folder,client/folder,ignore=shutil.ignore_patterns('GTNHCropInfo*.jar','GTNHCropLens*.jar','CraftPresence*.jar','*oauth*.json','*account*.json'))
    (client/'options.txt').write_text('lang:zh_CN\nrenderDistance:3\nfullscreen:false\nsoundCategory_master:0.0\nmaxFps:30\n',encoding='utf-8')
defs={j.stem:json.loads(j.read_text(encoding='utf8')) for j in (patch/'patches').glob('*.json')}
bootstrap=defs['me.eigenraven.lwjgl3ify.forgepatches']
cp=[next((patch/'libraries').glob('*forgePatches.jar'))]
for name in ['net.minecraftforge','org.lwjgl3','net.minecraft']:
    for lib in defs[name]['libraries']:
        if 'rules' in lib and not any(rule.get('os',{}).get('name')=='windows' and rule['action']=='allow' for rule in lib['rules']):
            continue
        if 'natives' in lib: continue
        group,artifact,version,*cls=lib['name'].split(':')
        if artifact=='guava' and version=='15.0':continue
        file=meta/'libraries'/group.replace('.','/')/artifact/version/('-'.join([artifact,version]+cls)+'.jar')
        if file.is_file():cp.append(file)
        else: print('missing',file)
game=next((meta/'versions').glob('multimc-*-1.7.10/*.jar'))
cp.append(game)
native=meta/'natives'/game.stem
args=['-Xms512M','-Xmx4096M','-XX:ActiveProcessorCount=6','-XX:+UseG1GC',
      '-Djava.library.path='+str(native),'-Dcropinfo.test=true',
      '-Dhttp.proxyHost=127.0.0.1','-Dhttp.proxyPort=1','-Dhttps.proxyHost=127.0.0.1','-Dhttps.proxyPort=1',
      *bootstrap['+jvmArgs'],'-cp',os.pathsep.join(map(str,cp)),defs['me.eigenraven.lwjgl3ify.launchargs']['mainClass'],
      '--username','CropInfoTest','--uuid','927e1c5c51b942f2ac3bdf4640100012','--accessToken','0','--version','1.7.10',
      '--userType','legacy','--userProperties','{}','--gameDir',str(client),'--assetsDir',str(meta/'assets'),'--assetIndex','1.7.10',
      '--width','854','--height','480','--tweakClass','cpw.mods.fml.common.launcher.FMLTweaker']
(client/'args.txt').write_text('\n'.join(json.dumps(x) for x in args),encoding='utf8')
print(len(cp),'classpath entries in',client)
