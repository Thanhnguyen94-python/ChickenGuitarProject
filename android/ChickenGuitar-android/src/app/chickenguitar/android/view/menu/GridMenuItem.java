package app.chickenguitar.android.view.menu;

/**
 * Mot o trong luoi cong cu nhan-giu.
 *
 * <h3>Nhan la MA TAI NGUYEN, khong phai chuoi (T40)</h3>
 * Truoc T40 truong nay la {@code String} va moi nhan duoc viet cung trong
 * {@code TGContextGridDialogController} - nen mot nua luoi con tieng Anh
 * ("Context Menu", "Bend", "Palm Mute"...) va khong co cach nao dich ma khong
 * sua ma nguon. Nay no la {@code R.string.*}: dich la viec cua
 * {@code res/values-b+vi/strings.xml}, khong phai viec cua lop Java nao.
 */
public class GridMenuItem {
    private int iconResId;
    private int labelResId;
    private String actionName;
    private Integer color;

    public GridMenuItem(int iconResId, int labelResId, String actionName) {
        this(iconResId, labelResId, actionName, null);
    }

    public GridMenuItem(int iconResId, int labelResId, String actionName, Integer color) {
        this.iconResId = iconResId;
        this.labelResId = labelResId;
        this.actionName = actionName;
        this.color = color;
    }

    public int getIconResId() { return iconResId; }
    public int getLabelResId() { return labelResId; }
    public String getActionName() { return actionName; }
    public Integer getColor() { return color; }
}
