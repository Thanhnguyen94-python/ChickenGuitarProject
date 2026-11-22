"""Sinh cu chi DA CHAM cho Galaxy Tab bang `uinput` (T37).

Vi sao can: `adb shell input motionevent` chi co MOT con tro (BAY 19), va
`sendevent` vao /dev/input/event11 bi SELinux chan tren may Samsung nay
(`Permission denied`, user `shell` khong du quyen, khong co root).
Duong di DUOC: lenh `/system/bin/uinput` - no tao mot man hinh cam ung AO, va
/dev/uinput thi user `shell` ghi duoc (nhom `uhid`).

Cach dung:
    python gen_multitouch.py            # khong lam gi, day la thu vien
    >>> lines = gesture([slin(900,700,400,700,22), slin(1300,700,800,700,22)])
    # ghi ra file .json, day sang may, roi:
    #   adb -s <dev> shell "uinput - < /data/local/tmp/g.json & sleep 4; ...; wait"

HAI BAY da tra gia, doc truoc khi sua file nay:

1. **Toa do bi XOAY.** May o ngang nhung bang cam ung bao toa do theo khung
   DOC (1440x2304). Do tren may: `screenX = rawY`, `screenY = 1439 - rawX`.
   Dung `slin()` / `conv()` de viet bang toa do MAN HINH (khop `screencap`).
   Bo qua chuyen nay thi cu keo ngang thanh cu keo doc, va "khong thay gi xay
   ra" - da mat mot luot vi no.

2. **Do tre sau `register` CHINH LA do lech dong ho cua su kien.** Moi su kien
   bom vao deu mang dau thoi gian cua luc DANG KY thiet bi. De 1500ms sau
   register thi `MotionEvent.getDownTime()` cham 1500ms so voi hien tai, va
   `GestureDetector` ban nhan-giu NGAY LAP TUC (no hen gio theo downTime+500ms,
   da qua tu lau). Ket qua: moi cu cham deu bat ra luoi cong cu.
   -> Giu do tre sau `register` o **250ms**: du de Android nhan ra thiet bi, va
   van duoi nguong nhan-giu 500ms.
"""

import json,sys
SLOT,TRK,PX,PY,MAJ,BTN,SYN = 47,57,53,54,48,330,0
def register(maxx=1439,maxy=2303):
    return json.dumps({
     "id":1,"command":"register","name":"ClaudeVirtualTouch","vid":0x18d1,"pid":0x4f80,
     "bus":"usb","port":"usb:1",
     "configuration":[{"type":100,"data":[1,3]},{"type":101,"data":[330,325,333]},
       {"type":103,"data":[47,48,53,54,57]},{"type":110,"data":[1]}],
     "abs_info":[
       {"code":47,"info":{"value":0,"minimum":0,"maximum":9,"fuzz":0,"flat":0,"resolution":0}},
       {"code":48,"info":{"value":0,"minimum":0,"maximum":255,"fuzz":0,"flat":0,"resolution":0}},
       {"code":53,"info":{"value":0,"minimum":0,"maximum":maxx,"fuzz":0,"flat":0,"resolution":0}},
       {"code":54,"info":{"value":0,"minimum":0,"maximum":maxy,"fuzz":0,"flat":0,"resolution":0}},
       {"code":57,"info":{"value":0,"minimum":0,"maximum":65535,"fuzz":0,"flat":0,"resolution":0}}]})
def inj(ev): return json.dumps({"id":1,"command":"inject","events":ev})
def dly(ms): return json.dumps({"id":1,"command":"delay","duration":ms})

def gesture(paths, step_ms=30, hold_ms=120):
    """paths: list of list[(x,y)] - one list per finger, all same length."""
    o=[register(),dly(250)]   # 250ms, KHONG duoc tang: xem BAY 2 o dau file
    n=len(paths); steps=len(paths[0])
    # downs, one finger at a time
    for i in range(n):
        x,y=paths[i][0]
        ev=[3,SLOT,i, 3,TRK,10+i, 3,PX,int(x), 3,PY,int(y), 3,MAJ,20]
        if i==0: ev += [1,BTN,1, 1,325,1]
        if i==1: ev += [1,333,1]
        ev += [0,0,0]
        o.append(inj(ev)); o.append(dly(hold_ms))
    for s in range(1,steps):
        ev=[]
        for i in range(n):
            x,y=paths[i][s]
            ev += [3,SLOT,i, 3,PX,int(x), 3,PY,int(y)]
        ev += [0,0,0]
        o.append(inj(ev)); o.append(dly(step_ms))
    o.append(dly(hold_ms))
    for i in range(n-1,-1,-1):
        ev=[3,SLOT,i, 3,TRK,-1]
        if i==1: ev += [1,333,0]
        if i==0: ev += [1,BTN,0, 1,325,0]
        ev += [0,0,0]
        o.append(inj(ev)); o.append(dly(60))
    o.append(dly(700))
    return "\n".join(o)+"\n"

def lin(x0,y0,x1,y1,steps):
    return [(x0+(x1-x0)*k/(steps-1.0), y0+(y1-y0)*k/(steps-1.0)) for k in range(steps)]

def conv(pts):
    """Doi toa do MAN HINH (screencap, 2304x1440) sang toa do RAW cua thiet bi ao.
    Da do tren may: screenX = rawY ; screenY = 1439 - rawX."""
    return [(1439 - sy, sx) for (sx, sy) in pts]

def slin(x0,y0,x1,y1,steps):
    return conv(lin(x0,y0,x1,y1,steps))
