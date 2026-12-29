# Original 23 s track for the Qotari AI promo: 120 BPM, A minor (Am F C G), cuts on the beat, SFX on real events.
import numpy as np, wave, sys
import json
SR=44100
CFG=json.loads(sys.argv[2]) if len(sys.argv)>2 else {"cuts":[2,4,6,10,12,14.5,16.5,18.5],"clicks":[5.0],"ticks":[6.3,9.2],"pops":[13.0,18.6],"crosses":[13.25],"end":18.5}
CUTS,CLICKS,TICKS,POPS,CROSSES,END=CFG["cuts"],CFG["clicks"],CFG["ticks"],CFG["pops"],CFG["crosses"],CFG["end"]
DUR=CFG.get("dur",23.0); DRUMS_END=CFG.get("drums_end",20.0); FINAL=CFG.get("final",22.0); BELL=CFG.get("bell",10.0); N=int(SR*DUR); BEAT=0.5; out=np.zeros((N,2))
rng=np.random.default_rng(7)
def add(sig,t,gain=1.0,pan=0.0):
    i=int(t*SR); j=min(N,i+len(sig)); 
    if j<=i: return
    s=sig[:j-i]*gain; out[i:j,0]+=s*(1-max(0,pan)); out[i:j,1]+=s*(1+min(0,pan))
def env(n,a=0.002,d=0.2):
    t=np.arange(n)/SR; return np.minimum(1,t/a)*np.exp(-t/d)
def kick():
    n=int(.35*SR); t=np.arange(n)/SR; f=45+110*np.exp(-t*28); ph=2*np.pi*np.cumsum(f)/SR
    return np.sin(ph)*env(n,.001,.16)+0.3*np.sin(ph*2)*env(n,.001,.03)
def clap():
    n=int(.25*SR); x=rng.standard_normal(n); x=np.diff(np.concatenate([[0],x]))  # brighter
    e=env(n,.001,.07); 
    for k in (0.011,0.022): m=int(k*SR); e[:m]*= .6
    return x*e*0.5
def hat(open_=False):
    n=int((.18 if open_ else .05)*SR); x=np.diff(np.concatenate([[0],rng.standard_normal(n)]))
    return x*env(n,.0005,.06 if open_ else .012)*0.35
def tone(f,dur,d=0.3,shape='saw',a=0.004):
    n=int(dur*SR); t=np.arange(n)/SR
    if shape=='sine': w=np.sin(2*np.pi*f*t)
    elif shape=='tri': w=2*np.abs(2*((f*t)%1)-1)-1
    else: w=sum(np.sin(2*np.pi*f*k*t)/k for k in range(1,9))*0.6
    return w*env(n,a,d)
def lp(x,k=6):  # cheap low-pass
    return np.convolve(x,np.ones(k)/k,mode='same')
NOTE=lambda m:440*2**((m-69)/12)
CH=[(57,[57,60,64]),(53,[53,57,60]),(48,[48,52,55]),(55,[55,59,62])]  # Am F C G: (bass midi, chord)
bars=int(DUR/2)+1
for b in range(bars):
    t0=b*2.0; root,chord=CH[b%4]
    drums = 2.0<=t0<DRUMS_END
    for q in range(4):
        tb=t0+q*BEAT
        if tb>=DUR: break
        if drums or (t0<2 and q in (2,3)):
            add(kick(),tb,0.95)
            if q in (1,3) and drums: add(clap(),tb,0.55,0.1)
        if drums:
            add(hat(),tb+BEAT/2,0.5,-0.3); add(hat(),tb+BEAT/4,0.18,0.3) if q%2 else None
            if q==3 and b%2==1: add(hat(True),tb+BEAT/2,0.35,-0.3)
        # bass: root on offbeat 8ths, octave pop
        if t0>=2.0 and t0<DRUMS_END:
            add(lp(tone(NOTE(root-12),.22,.12,'saw'),8),tb+BEAT/2,0.45)
            if q==3: add(lp(tone(NOTE(root),.18,.1,'saw'),8),tb+0.375,0.25)
    # chord stabs: syncopated, bright
    for off in ((0.0,0.75,1.5) if 2<=t0<DRUMS_END else ()):
        if t0+off<DUR:
            for k,m in enumerate(chord): add(lp(tone(NOTE(m+12),.3,.14,'saw'),4),t0+off,0.11,(k-1)*0.4)
    # soft pad under the hook and the end card
    if t0<2 or DRUMS_END<=t0<FINAL:
        for k,m in enumerate(chord): add(lp(tone(NOTE(m),2.2,1.2,'tri',.15),3),t0,0.12,(k-1)*0.5)
# lead hook (scene E: the big number) and end card
for t,m in [(BELL,76),(BELL+.25,79),(BELL+.5,81),(BELL+1.0,79),(BELL+1.25,76),(BELL+1.5,72),(END,76),(END+.25,79),(END+.5,81),(END+1.0,84)]:
    add(tone(NOTE(m),.35,.22,'tri'),t,0.28)
# final chord ring-out
for k,m in enumerate([45,57,60,64,69]): add(lp(tone(NOTE(m),1.0,.5,'saw',.002),5),FINAL,0.16,(k-2)*0.25)
add(kick(),FINAL,1.0); add(clap(),FINAL,0.5)
# --- SFX on the real events ---
def whoosh(d=.28):
    n=int(d*SR); x=rng.standard_normal(n); t=np.arange(n)/n
    return lp(x,3)*np.sin(np.pi*t)**2*0.35
for cut in CUTS: add(whoosh(),cut-0.28,0.6,0.2)
def click():
    n=int(.08*SR); x=rng.standard_normal(n)*env(n,.0003,.008); return x+0.6*tone(2200,.08,.01,'sine',.0003)
for c in CLICKS: add(click(),c,0.9); add(click(),c+0.09,0.5)                # shutter
def tick(f): return tone(f,.03,.012,'sine',.0005)
for k,tt in enumerate(np.arange(TICKS[0],TICKS[1],0.045)): add(tick(1800+600*((tt-TICKS[0])/(TICKS[1]-TICKS[0]))),tt,0.07,((k%2)*2-1)*0.4)  # marks appearing
def bell(f): n=int(1.4*SR); t=np.arange(n)/SR; return (np.sin(2*np.pi*f*t)+.5*np.sin(2*np.pi*f*2.76*t)+.25*np.sin(2*np.pi*f*5.4*t))*env(n,.001,.45)
add(bell(NOTE(88)),BELL,0.22); add(bell(NOTE(93)),BELL+.06,0.12)               # 246
for b in CFG.get("bells",[]): add(bell(NOTE(88)),b,0.18); add(bell(NOTE(93)),b+.06,0.1)      # other totals
for a0,a1 in CFG.get("more_ticks",[]):
    for k,tt in enumerate(np.arange(a0,a1,0.06)): add(tick(1800+600*((tt-a0)/(a1-a0))),tt,0.06,((k%2)*2-1)*0.4)
def pop(): return tone(900,.09,.03,'sine',.0005)*np.linspace(1,0,int(.09*SR))
for p_ in POPS: add(pop(),p_,0.5)
for x_ in CROSSES: add(tone(320,.12,.05,'tri'),x_,0.35)
# master: gentle glue + limiter + fades
out=np.tanh(out*1.3)/np.tanh(1.3); out/=np.max(np.abs(out))/0.89
f=int(.05*SR); out[:f]*=np.linspace(0,1,f)[:,None]; g=int(.4*SR); out[-g:]*=np.linspace(1,0,g)[:,None]
w=wave.open(sys.argv[1],'wb'); w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes((out*32767).astype('<i2').tobytes()); w.close()
print('ok', DUR)
