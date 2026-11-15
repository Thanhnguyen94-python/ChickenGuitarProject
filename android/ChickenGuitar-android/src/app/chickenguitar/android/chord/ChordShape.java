package app.chickenguitar.android.chord;

import java.util.ArrayList;
import java.util.List;

/**
 * The bam mot the bam hop am, theo CACH NHIN CUA NGUOI DUNG tren can dan.
 *
 * columns[k] = ngan bam o COT THU k TINH TU TRAI tren so do.
 *   columns[0] = day 6 (Mi tram, day to nhat, nam BEN TRAI)
 *   columns[5] = day 1 (Mi cao, day manh nhat, nam BEN PHAI)
 * Gia tri: -1 = khong danh (dau X), 0 = buong (dau O), >0 = so ngan tuyet doi.
 *
 * BAY QUAN TRONG - doc ky truoc khi sua:
 * TGChord luu nguoc lai. strings[0] = day 1 = Mi cao, va TGChordImpl.paintDiagram()
 * ve chi so 0 o COT NGOAI CUNG BEN PHAI:
 *     noteX = x + (stringSpacing * (countStrings()-1) - stringSpacing * i)
 * Nen quy doi la: cot thu k tu trai  <->  strings[stringCount - 1 - k].
 * Sai cho nay thi hop am ve len ban nhac bi LAT NGUOC hoan toan.
 *
 * Lop nay co tinh thuan Java (khong import gi cua Android) de con chay kiem chung
 * duoc bang engine ve PDF ngoai thiet bi.
 */
public class ChordShape {

    /** So cot (day) tren so do. */
    public static final int COLUMNS = 6;
    /** So ngan hien cung luc tren can dan - khop voi TGChordImpl.MAX_FRETS - 1. */
    public static final int WINDOW_FRETS = 5;
    /** Ngan cao nhat cho phep bam. */
    public static final int MAX_FRET = 22;

    public String name;
    public final int[] columns;
    /** true = do nguoi dung tu them, false = co san trong thu vien. */
    public boolean userDefined;

    public ChordShape(String name, int[] columns) {
        this.name = name;
        this.columns = new int[COLUMNS];
        for (int i = 0; i < COLUMNS; i++) {
            this.columns[i] = (columns != null && i < columns.length) ? columns[i] : -1;
        }
    }

    public ChordShape(String name) {
        this(name, new int[]{-1, -1, -1, -1, -1, -1});
    }

    public ChordShape copy() {
        ChordShape c = new ChordShape(this.name, this.columns);
        c.userDefined = this.userDefined;
        return c;
    }

    /**
     * Doi tu cot-tren-man-hinh sang mang strings[] cua TGChord.
     * Day la cho duy nhat lam viec lat thu tu - moi noi khac chi dung columns[].
     */
    public int[] toChordStrings(int stringCount) {
        int[] strings = new int[stringCount];
        for (int i = 0; i < stringCount; i++) {
            strings[i] = -1;
        }
        for (int k = 0; k < COLUMNS && k < stringCount; k++) {
            strings[stringCount - 1 - k] = this.columns[k];
        }
        return strings;
    }

    /** Doi nguoc: tu mang strings[] cua TGChord ve cot-tren-man-hinh. */
    public static ChordShape fromChordStrings(String name, int[] strings) {
        int[] cols = new int[COLUMNS];
        for (int k = 0; k < COLUMNS; k++) {
            int idx = strings.length - 1 - k;
            cols[k] = (idx >= 0 && idx < strings.length) ? strings[idx] : -1;
        }
        return new ChordShape(name, cols);
    }

    /**
     * Tinh ngan dau giong het TGChordImpl.calculateFirstFret() de so do trong hop
     * thoai va so do ve tren ban nhac luon trung nhau.
     */
    public int computeFirstFret() {
        int min = -1;
        int max = -1;
        boolean zero = false;
        for (int v : this.columns) {
            if (v == 0) {
                zero = true;
            } else if (v > 0) {
                min = (min < 0) ? v : Math.min(min, v);
                max = Math.max(max, v);
            }
        }
        if (min < 0) {
            return 1;
        }
        int first = (zero && max < WINDOW_FRETS + 1) ? 1 : min;
        return Math.max(first, 1);
    }

    /** Ngan thap nhat co bam (bo qua day buong / day cam). */
    public int lowestPressedFret() {
        int min = -1;
        for (int v : this.columns) {
            if (v > 0) {
                min = (min < 0) ? v : Math.min(min, v);
            }
        }
        return min;
    }

    /** Ngan cao nhat co bam. */
    public int highestPressedFret() {
        int max = -1;
        for (int v : this.columns) {
            if (v > max) {
                max = Math.max(max, v);
            }
        }
        return max;
    }

    /**
     * Do xoe cua ban tay co vuot qua cua so 5 ngan khong.
     * Engine se XOA am tham not nam ngoai luoi, nen phai chan tu truoc.
     */
    public boolean fitsInWindow(int candidateFret) {
        int min = candidateFret;
        int max = candidateFret;
        for (int v : this.columns) {
            if (v > 0) {
                min = Math.min(min, v);
                max = Math.max(max, v);
            }
        }
        return (max - min) < WINDOW_FRETS;
    }

    public boolean isEmpty() {
        for (int v : this.columns) {
            if (v >= 0) {
                return false;
            }
        }
        return true;
    }

    /** Chuoi kieu "x32010" de hien thi gon tren the chon nhanh. */
    public String toCompactString() {
        StringBuilder sb = new StringBuilder();
        for (int v : this.columns) {
            if (v < 0) {
                sb.append('x');
            } else if (v < 10) {
                sb.append((char) ('0' + v));
            } else {
                sb.append('(').append(v).append(')');
            }
        }
        return sb.toString();
    }

    /**
     * Thu vien the bam co san. Thu tu trong mang doc TU TRAI SANG PHAI tren so do:
     * day 6 (Mi tram) truoc, day 1 (Mi cao) sau - dung kieu viet "x32010" quen thuoc.
     */
    public static List<ChordShape> builtInLibrary() {
        List<ChordShape> list = new ArrayList<ChordShape>();
        add(list, "C",     -1, 3, 2, 0, 1, 0);
        add(list, "Cm",    -1, 3, 5, 5, 4, 3);
        add(list, "C7",    -1, 3, 2, 3, 1, 0);
        add(list, "Cmaj7", -1, 3, 2, 0, 0, 0);
        add(list, "D",     -1, -1, 0, 2, 3, 2);
        add(list, "Dm",    -1, -1, 0, 2, 3, 1);
        add(list, "D7",    -1, -1, 0, 2, 1, 2);
        add(list, "Dm7",   -1, -1, 0, 2, 1, 1);
        add(list, "E",      0, 2, 2, 1, 0, 0);
        add(list, "Em",     0, 2, 2, 0, 0, 0);
        add(list, "E7",     0, 2, 0, 1, 0, 0);
        add(list, "Em7",    0, 2, 0, 0, 0, 0);
        add(list, "F",      1, 3, 3, 2, 1, 1);
        add(list, "Fm",     1, 3, 3, 1, 1, 1);
        add(list, "F7",     1, 3, 1, 2, 1, 1);
        add(list, "Fmaj7", -1, -1, 3, 2, 1, 0);
        add(list, "G",      3, 2, 0, 0, 0, 3);
        add(list, "Gm",     3, 5, 5, 3, 3, 3);
        add(list, "G7",     3, 2, 0, 0, 0, 1);
        add(list, "A",     -1, 0, 2, 2, 2, 0);
        add(list, "Am",    -1, 0, 2, 2, 1, 0);
        add(list, "A7",    -1, 0, 2, 0, 2, 0);
        add(list, "Am7",   -1, 0, 2, 0, 1, 0);
        add(list, "B",     -1, 2, 4, 4, 4, 2);
        add(list, "Bm",    -1, 2, 4, 4, 3, 2);
        add(list, "B7",    -1, 2, 1, 2, 0, 2);
        add(list, "Bm7",   -1, 2, 0, 2, 0, 2);
        return list;
    }

    private static void add(List<ChordShape> list, String name, int s6, int s5, int s4, int s3, int s2, int s1) {
        list.add(new ChordShape(name, new int[]{s6, s5, s4, s3, s2, s1}));
    }
}
