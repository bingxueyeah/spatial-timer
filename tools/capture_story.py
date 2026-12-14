import subprocess,json,time,sys
from pathlib import Path
root=Path(__file__).resolve().parent.parent
mode=sys.argv[1]
prefix=sys.argv[2]+'-' if len(sys.argv)>2 else ''
serial='emulator-5554';package='com.spatialcraft.spatialtimer'

def run(args):
 p=subprocess.run(['python3',str(root/'tools/runtime_command.py')]+args,capture_output=True,text=True,cwd=root)
 if p.returncode: print(p.stdout);raise RuntimeError('Runtime command failed: '+args[0])
 d=json.loads(p.stdout)
 print(json.dumps({'tool':d.get('tool_name'),'status':d.get('tool_status')}),flush=True)
 return d

def act(label):return run(['interact','act','--device',serial,'--package',package,'--text',label,'--action','click','--compact','--format','json'])

def shot(name):return run(['capture','screenshot','--device',serial,'--aspect','16:9','--out','.vibelab/asset-preparation/'+prefix+name+'.png','--format','json'])

if mode=='stills':
 act('Reset');act('Stopwatch');shot('final-ready')
 act('Start');time.sleep(8);shot('final-running')
 act('Pause');shot('final-paused')
 # Assert elapsed stays unchanged while paused.
 def query():return run(['interact','query','--device',serial,'--package',package,'--compact','--format','json'])
 def value(q):return next(x.get('value') for x in q['data']['content'] if x.get('name')=='Timer time')
 v=value(query());time.sleep(2);assert value(query())==v
 act('Reset');act('5 min');shot('final-countdown')
 print('Stills and pause-freeze validation completed',flush=True)
elif mode in ['trial','final']:
 act('Reset');act('Stopwatch')
 session='spatialtimer-'+prefix+mode
 output='.vibelab/asset-preparation/'+prefix+mode+'.mp4'
 started=False
 try:
  d=run(['capture','record','start','--device',serial,'--aspect','16:9','--no-cursor','--out',output,'--format','json'])
  data=d.get('data',{})
  session=data.get('sessionId') or data.get('session_id') or data.get('id')
  if not session:
   print(json.dumps({'recordingStartDataKeys':list(data)}),flush=True);raise RuntimeError('Recorder session ID unavailable')
  started=True
  act('Start');time.sleep(3 if mode=='trial' else 8)
  act('Pause');time.sleep(2 if mode=='trial' else 5)
  if mode=='final':
   act('Start');time.sleep(7)
   act('Reset');time.sleep(3)
   act('1 min');act('Start');time.sleep(12)
   act('Pause');time.sleep(4)
 finally:
  if started:run(['capture','record','stop','--session',session,'--format','json'])
 print('Recording completed: '+mode,flush=True)
