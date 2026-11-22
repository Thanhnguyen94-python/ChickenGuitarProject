package app.chickenguitar.android.view.menu;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mot o trong luoi cong cu nhan-giu.
 *
 * <h3>Nhan la MA TAI NGUYEN, khong phai chuoi (T40)</h3>
 * Truoc T40 truong nay la {@code String} va moi nhan duoc viet cung trong
 * {@code TGContextGridDialogController} - nen mot nua luoi con tieng Anh
 * ("Context Menu", "Bend", "Palm Mute"...) va khong co cach nao dich ma khong
 * sua ma nguon. Nay no la {@code R.string.*}: dich la viec cua
 * {@code res/values-b+vi/strings.xml}, khong phai viec cua lop Java nao.
 *
 * <h3>TUI THUOC TINH va KHOA RIENG (T41 viec 3)</h3>
 * Mot o chi co {@code actionName} thi khong noi duoc "dat cuong do bang BAO
 * NHIEU". Truoc T41 ca tam o {@code ppp..fff} dung chung
 * {@code action.note.general.velocity} va chay bang
 * {@code TGActionManager.execute(name)} - tuc la lay NGU CANH MAC DINH, ma ngu
 * canh mac dinh da dien san {@code ATTRIBUTE_VELOCITY = caret.getVelocity()}.
 * Ket qua: bam o nao cung dat lai dung gia tri dang co, khong lam gi, khong bao
 * gi (BAY 29).
 *
 * <p>Nen moi o nay mang them:
 * <ul>
 *   <li>{@link #getAttributes()} - tui thuoc tinh do vao ngu canh truoc khi
 *       chay lenh. Rong thi lenh chay y nhu cu.</li>
 *   <li>{@link #getRecentKey()} - khoa de muc "Gan day" phan biet duoc hai o
 *       dung chung mot {@code actionName}. Khong truyen thi khoa chinh la
 *       {@code actionName}, nen cac o cu va cac muc "Gan day" da luu tu truoc
 *       van khop.</li>
 * </ul>
 */
public class GridMenuItem {
    private int iconResId;
    private int labelResId;
    private String actionName;
    private Integer color;
    private String recentKey;
    private Map<String, Object> attributes;

    public GridMenuItem(int iconResId, int labelResId, String actionName) {
        this(iconResId, labelResId, actionName, null);
    }

    public GridMenuItem(int iconResId, int labelResId, String actionName, Integer color) {
        this(iconResId, labelResId, actionName, color, null, null);
    }

    public GridMenuItem(int iconResId, int labelResId, String actionName, Integer color,
                        String recentKey, Map<String, Object> attributes) {
        this.iconResId = iconResId;
        this.labelResId = labelResId;
        this.actionName = actionName;
        this.color = color;
        this.recentKey = recentKey;
        this.attributes = (attributes != null)
                ? Collections.unmodifiableMap(new LinkedHashMap<String, Object>(attributes))
                : Collections.<String, Object>emptyMap();
    }

    /** O mang mot thuoc tinh duy nhat - truong hop thuong gap nhat. */
    public static GridMenuItem withAttribute(int iconResId, int labelResId, String actionName,
                                             String recentKeySuffix, String attributeName, Object attributeValue) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put(attributeName, attributeValue);
        return new GridMenuItem(iconResId, labelResId, actionName, null,
                actionName + "#" + recentKeySuffix, map);
    }

    public int getIconResId() { return iconResId; }
    public int getLabelResId() { return labelResId; }
    public String getActionName() { return actionName; }
    public Integer getColor() { return color; }

    /** Khoa dinh danh o nay trong muc "Gan day". Mac dinh = {@code actionName}. */
    public String getRecentKey() { return (recentKey != null) ? recentKey : actionName; }

    /** Thuoc tinh phai do vao ngu canh truoc khi chay lenh. Khong bao gio null. */
    public Map<String, Object> getAttributes() { return attributes; }
}
