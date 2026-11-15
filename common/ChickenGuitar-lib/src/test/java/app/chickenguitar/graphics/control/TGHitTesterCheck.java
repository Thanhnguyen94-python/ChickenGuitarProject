package app.chickenguitar.graphics.control;

import app.chickenguitar.util.TGKeyScaleUtil;

/**
 * Kiem thu THUAN LOGIC phan de sai nhat cua lop do toa do: bac tren khuong nhac
 * <-> cao do MIDI, va goi y ngan dan theo giong (T13 muc 1).
 *
 * <p>Du an chua co ha tang test (4 module co src/test nhung khong module nao
 * khai bao junit - xem docs/TASKS.md). Nen day la mot {@code main()} tran, chay
 * bang javac/java, khong qua Gradle. Thu muc nay KHONG nam trong sourceSet nao
 * cua Gradle ({@code ChickenGuitar-android/build.gradle} chi lay
 * {@code ChickenGuitar-lib/src/main/java}), nen file nay khong anh huong ban build.
 *
 * <pre>
 * cd D:/01_PROJECTS/ChickenGuitar/app
 * JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
 * "$JAVA_HOME/bin/javac" -nowarn -d /tmp/libcheck  *     -sourcepath "common/ChickenGuitar-lib/src/main/java;common/ChickenGuitar-lib/src/test/java"  *     common/ChickenGuitar-lib/src/test/java/app/chickenguitar/graphics/control/TGHitTesterCheck.java
 * "$JAVA_HOME/bin/java" -cp /tmp/libcheck app.chickenguitar.graphics.control.TGHitTesterCheck
 * </pre>
 */
public class TGHitTesterCheck {
	static int fail = 0;
	static void bad(String msg) { fail++; if (fail < 25) System.out.println("FAIL " + msg); }

	public static void main(String[] args) {
		// 1. Vong tron: cao do -> bac -> cao do, chi voi not THUOC giong.
		int checked = 0;
		for (int clef = 1; clef <= 4; clef++) {
			for (int ks = 0; ks <= 14; ks++) {
				for (int midi = 24; midi <= 100; midi++) {
					if (!TGKeyScaleUtil.isInKey(midi, ks)) continue;
					int pos = TGHitTester.toScorePosition(clef, ks, midi);
					int back = TGHitTester.toMidiValue(clef, ks, pos);
					checked++;
					if (back != midi) bad("clef=" + clef + " ks=" + ks + " midi=" + midi + " pos=" + pos + " back=" + back);
				}
			}
		}
		System.out.println("vong tron thuoc giong: da thu " + checked);

		// 2. Moi bac tren khuong LUON ra mot not thuoc giong (co so cua T13).
		int steps = 0;
		for (int clef = 1; clef <= 4; clef++) {
			for (int ks = 0; ks <= 14; ks++) {
				for (int pos = -6; pos <= 26; pos++) {
					int midi = TGHitTester.toMidiValue(clef, ks, pos);
					if (midi < 0) continue;
					steps++;
					if (!TGKeyScaleUtil.isInKey(midi, ks)) bad("bac ngoai giong clef=" + clef + " ks=" + ks + " pos=" + pos + " midi=" + midi);
				}
			}
		}
		System.out.println("bac tren khuong: da thu " + steps);

		// 3. Moc da biet: khoa Sol (clef 1), hoa bieu 0, bac 0 phai la E4 = 64.
		if (TGHitTester.toMidiValue(1, 0, 0) != 64) bad("bac 0 khoa Sol khong ra 64, ra " + TGHitTester.toMidiValue(1, 0, 0));
		// Xuong mot bac (nua khoang dong) = xuong mot bac nhac: D4 = 62.
		if (TGHitTester.toMidiValue(1, 0, 1) != 62) bad("bac 1 phai la 62, ra " + TGHitTester.toMidiValue(1, 0, 1));
		// Len mot bac = F4 = 65.
		if (TGHitTester.toMidiValue(1, 0, -1) != 65) bad("bac -1 phai la 65, ra " + TGHitTester.toMidiValue(1, 0, -1));
		// Hoa bieu 1 thang (Sol truong) -> F thanh F#: 66.
		if (TGHitTester.toMidiValue(1, 1, -1) != 66) bad("ks=1 bac -1 phai la 66, ra " + TGHitTester.toMidiValue(1, 1, -1));

		// 4. Giong: dung 7 lop cao do, va Do truong = C D E F G A B.
		for (int ks = 0; ks <= 14; ks++) {
			boolean[] pc = TGKeyScaleUtil.pitchClasses(ks);
			int n = 0; for (boolean b : pc) if (b) n++;
			if (n != 7) bad("ks=" + ks + " co " + n + " lop cao do, phai 7");
		}
		boolean[] c = TGKeyScaleUtil.pitchClasses(0);
		int[] expectC = {0, 2, 4, 5, 7, 9, 11};
		for (int i = 0; i < 12; i++) {
			boolean want = false; for (int e : expectC) if (e == i) want = true;
			if (c[i] != want) bad("Do truong lop " + i + " phai " + want);
		}
		// Sol truong (1 thang) = G A B C D E F#
		boolean[] g = TGKeyScaleUtil.pitchClasses(1);
		if (!g[6] || g[5]) bad("Sol truong phai co F# (6) va khong co F (5)");
		// Fa truong (1 giang = ks 8) = F G A Bb C D E
		boolean[] f = TGKeyScaleUtil.pitchClasses(8);
		if (!f[10] || f[11]) bad("Fa truong phai co Bb (10) va khong co B (11)");

		// 5. Goi y ngan: day 2 cua guitar (B3 = 59), Do truong, tay o ngan 5.
		int fret = TGKeyScaleUtil.suggestFret(59, 0, 5, 24);
		if (fret < 0 || !TGKeyScaleUtil.isInKey(59 + fret, 0)) bad("goi y ngan khong thuoc giong: " + fret);
		if (Math.abs(fret - 5) > 1) bad("goi y ngan " + fret + " qua xa ngan 5");
		// Moi day deu phai tim duoc mot ngan thuoc giong o moi vung tay.
		int[] tuning = {64, 59, 55, 50, 45, 40};
		for (int ks = 0; ks <= 14; ks++) {
			for (int sv : tuning) {
				for (int home = 0; home <= 12; home++) {
					int ff = TGKeyScaleUtil.suggestFret(sv, ks, home, 24);
					if (ff < 0) { bad("khong co ngan nao: sv=" + sv + " ks=" + ks); continue; }
					if (!TGKeyScaleUtil.isInKey(sv + ff, ks)) bad("ngan ngoai giong sv=" + sv + " ks=" + ks + " home=" + home + " fret=" + ff);
					if (Math.abs(ff - home) > 2) bad("ngan " + ff + " xa home " + home + " (sv=" + sv + " ks=" + ks + ")");
				}
			}
		}

		System.out.println(fail == 0 ? "TAT CA DAT" : ("CO " + fail + " LOI"));
		if (fail > 0) System.exit(1);
	}
}
