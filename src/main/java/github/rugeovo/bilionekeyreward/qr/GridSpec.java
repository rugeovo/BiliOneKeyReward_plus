package github.rugeovo.bilionekeyreward.qr;

public final class GridSpec {
    private GridSpec() {}
    public static final int VERSION = 8;
    public static final int SIZE = 17 + VERSION * 4;
    public static final int MARGIN = 4;
    public static final String MODEL = "qr" + SIZE;
    public static final int WIDTH = SIZE + 2 * MARGIN;
}
