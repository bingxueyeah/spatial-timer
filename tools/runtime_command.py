import sys,subprocess,json
from pathlib import Path

def invoke(args):
    p=subprocess.run(['pico-cli']+args,capture_output=True,text=True)
    try:d=json.loads(p.stdout.strip() or p.stderr.strip())
    except Exception:
        print(json.dumps({'command':args[:2],'exit':p.returncode,'receipt':'unparsed'}));sys.exit(p.returncode or 1)
    return p,d

p,status=invoke(['emulator','status','--adb-device','emulator-5554','--format','json'])
if p.returncode or not status.get('data',{}).get('adbOnline'):
    print(json.dumps({'targetReady':False,'exit':p.returncode}));sys.exit(1)
args=sys.argv[1:]
p,d=invoke(args)
print(json.dumps(d))
sys.exit(p.returncode)
