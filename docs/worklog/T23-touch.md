# T23-touch — diem dung

Pham vi dot nay: (1) not mo lech khoi dau ngon tay, (2) chip che do de len vong,
(3) kiem chung hoan tac. KHONG dung vao TGHitTester.findStringAndFret (T25).

## Da xong va da commit
- (chua co commit nao)

## Da kiem chung tren may that (Galaxy Tab S10 FE, 2304x1440, density 280 = 1.75px/dp)
- **Hoan tac CHAY DUNG** cho ca hai truong hop nghi ngo:
  - Keo not tu vong tha vao o nhip 1 -> bam Undo -> o nhip tro ve dau lang. Redo lay lai duoc.
  - Gai PALM_MUTE o vong 2 roi cham vao not -> "P.M" hien -> Undo -> "P.M" bien mat, not con nguyen.
  => Quan sat cu cua luot truoc la nham, KHONG phai loi. Khong sua gi.

## Dang lam
Buoc 1: not mo lech khoi ngon tay (P1).

## Quyet dinh da chot (khong ban lai)
- **Lech DIEM DO, khong lech phan ve.** `updateDrag` do hit-test tai
  (finger + offset); not mo van ve tai `hit.getSnapX/SnapY` nhu cu. Nho vay
  "thay o dau = tha vao do" dung theo dinh nghia, khong co cach nao lech.
- Huong lech mac dinh: **LEN va RA XA mep dat vong** (vong ben phai -> len-trai).
  Lat khi diem do cham vung cam: tren (thanh cong cu + chip) -> lech xuong;
  trai/phai -> lat ngang.
- **CHI CO MOT duong keo not.** `TGRadialNoteMenuView.forwardToDrag()` goi thang
  `TGNoteDragController.updateDrag`. Brief ghi "hai duong keo" la sai.
- Chip che do (T24) doi sang **mep NGUOC VOI vong**: vong phai -> chip trai.
  Chip van thuong tru, khong an cho ban nhac, va khong bao gio con de len vong.

## Buoc tiep theo
1. Sua TGNoteDragController: them offset + vung cam + vach chi diem (beat/day).
2. Sua TGRadialNoteMenuView: bao huong lech cho drag controller + doi ben chip.
3. Build, cai, chup anh keo o giua / sat mep phai / sat mep tren / sat mep duoi.
4. Do gfxinfo trong luc keo.

## Chua thu
- Dien thoai man hinh hep; Android duoi 12.
