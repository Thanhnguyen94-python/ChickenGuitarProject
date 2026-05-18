package app.chickenguitar.android.view.menu;

public class GridMenuItem {
    private int iconResId;
    private String label;
    private String actionName;
    private Integer color;

    public GridMenuItem(int iconResId, String label, String actionName) {
        this(iconResId, label, actionName, null);
    }

    public GridMenuItem(int iconResId, String label, String actionName, Integer color) {
        this.iconResId = iconResId;
        this.label = label;
        this.actionName = actionName;
        this.color = color;
    }

    public int getIconResId() { return iconResId; }
    public String getLabel() { return label; }
    public String getActionName() { return actionName; }
    public Integer getColor() { return color; }
}