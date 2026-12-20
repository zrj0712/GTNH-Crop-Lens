import ctypes as ct
import os, subprocess, zipfile, shutil
from pathlib import Path

root=Path(__file__).resolve().parent
client=root.parent/'build/client'
artifacts=root.parent/'build/libs'
with zipfile.ZipFile(artifacts/'ProbeBuild-1.1.0.jar') as z:
    probes=[n for n in z.namelist() if n.startswith('cropinfotest/') and n.endswith('.class')]
    assert 'cropinfotest/ClientProbe.class' in probes
    with zipfile.ZipFile(client/'mods/CropInfoTest.jar','w') as t:
        for name in probes:t.writestr(name,z.read(name))
shutil.copy2(artifacts/'GTNHCropLens-2.9.x-1.1.0.jar',client/'mods')
if (client/'probe.log').exists():
    (client/'probe.log').rename(client/('probe-'+str(os.getpid())+'.log'))
# Keep the test client's window on its own non-interactive desktop.
ui=ct.WinDLL('user32',use_last_error=True)
ui.CreateDesktopW.restype=ct.c_void_p
desktop=ui.CreateDesktopW('CropCheck'+str(os.getpid()),None,None,0,0x1ff,None)
if not desktop or not ui.SetThreadDesktop(ct.c_void_p(desktop)):
    raise ct.WinError(ct.get_last_error())
startup=subprocess.STARTUPINFO()
startup.dwFlags|=subprocess.STARTF_USESHOWWINDOW
startup.wShowWindow=subprocess.SW_HIDE
with (client/'stdout.log').open('w') as out:
    child=subprocess.Popen(['java','@args.txt'],cwd=client,stdout=out,stderr=subprocess.STDOUT,startupinfo=startup)
    print('Isolated JVM pid',child.pid,flush=True)
    try:
        result=child.wait(timeout=300)
        print('Exit',result)
    except subprocess.TimeoutExpired:
        child.terminate()
        child.wait(timeout=10)
        raise SystemExit('Client timed out')
report=client/'probe.log'
if result or not report.is_file():
    raise SystemExit('Client failed. See build/client/stdout.log')
summary=report.read_text(encoding='utf8').strip().splitlines()[-1]
print(summary)
if not summary.endswith(' FAIL=0'):
    raise SystemExit('See build/client/probe.log')
