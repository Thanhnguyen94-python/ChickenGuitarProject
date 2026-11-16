# T23-touch — diem dung

Pham vi dot nay: (1) not mo lech khoi dau ngon tay, (2) chip che do de len vong,
(3) kiem chung hoan tac. KHONG dung vao TGHitTester.findStringAndFret (T25).

## Da xong va da commit
- `89bed2b` not mo lech khoi ngon tay: lech DIEM DO, ve van tai hit.getSnapX/SnapY
- `7d9683d` vong thu hep cung nhin de khong mon nao chui xuong duoi chip che do
- `3950946` sua not mo bi to bang mau NEN (vo hinh), addCircle lech tam, vung cam
  bam theo kich thuoc that cua chip thay vi mot dai 58dp co dinh

## Da kiem chung tren may that (Galaxy Tab S10 FE, 2304x1440, density 280)
- Hoan tac CHAY DUNG: tha not tu vong (ca tablature lan khuong nhac) va gai
  PALM_MUTE o vong 2 - Undo deu tra lai dung trang thai cu. Redo lay lai duoc.
- Not mo cach dau ngon tay ~47dp, co day noi + cot phach + dong day.
- Lat huong: goc tren trai (vao khuong nhac) KHONG lat - dung; goc tren phai
  (vung chip) lat xuong; mep trai lat sang phai. Co anh chup tung truong hop.
- Chip + vong: truoc khi sua mon "lien ba" cua vong 2 bi chip cat doi (co anh);
  sau khi sua khong mon nao chui xuong duoi chip.
- Khung hinh trong luc keo: 50% 6ms, 90% 16ms, 95% 18ms.

## Quyet dinh da chot (khong ban lai)
- Lech DIEM DO, khong lech phan ve => "thay o dau = tha vao do" dung dinh nghia.
- Chip GIU NGUYEN goc tren phai. Da thu doi sang goc tren trai va BO: cho do la
  cho dong duc nhat cua ban nhac (so o nhip, khoa, hoa bieu, toc do).
- CHI CO MOT duong keo not (vong goi thang vao TGNoteDragController).

## Chua thu
- Dien thoai man hinh hep; Android duoi 12.
- Keo bang ngon tay that (adb khong bam duoc van toc cao).
- Vong o mep TRAI: cham vao handle sat mep bi NGAN KEO an mat (BAY 14 trong
  ORIENT.md). Chua sua, khong thuoc pham vi dot nay.
