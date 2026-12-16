package github.rugeovo.bilionekeyreward.integration.intermenu;

import github.rugeovo.bilionekeyreward.qr.GridSpec;
import github.rugeovo.bilionekeyreward.qr.QrEncoder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QrColorsTest {
    private final QrColors colors = QrColors.INSTANCE;

    @Test void interMenuPlaceholdersFollowTheCurrentMatrixInRowOrder() throws Exception {
        var placeholders = colors.getPlaceholders();
        assertEquals(GridSpec.SIZE * GridSpec.SIZE, placeholders.size());
        for (String key : new String[]{"first", "second"}) {
            boolean[] pixels = QrEncoder.encode("https://example.invalid/login?key=" + key);
            for (int i = 0; i < pixels.length; i++) {
                assertEquals("{" + QrColors.METHOD + ":" + i + "}", placeholders.get(i));
                assertEquals(pixels[i] ? "0" : "16777215", colors.resolve(pixels, Integer.toString(i)));
            }
            for (String invalid : new String[]{"", "-1", "x", Integer.toString(pixels.length)}) {
                assertNull(colors.resolve(pixels, invalid));
            }
        }
    }
}
