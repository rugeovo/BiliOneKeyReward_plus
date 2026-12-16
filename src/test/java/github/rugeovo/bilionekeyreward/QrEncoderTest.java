package github.rugeovo.bilionekeyreward;

import github.rugeovo.bilionekeyreward.qr.QrEncoder;
import static github.rugeovo.bilionekeyreward.qr.QrEncoder.encode;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import javax.imageio.ImageIO;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QrEncoderTest {
    @Test void referenceImageDecodes() throws Exception {
        var qr = ImageIO.read(Path.of(System.getProperty("packDir"), "reference.png").toFile());
        int side = qr.getWidth();
        RGBLuminanceSource source = new RGBLuminanceSource(side, side, qr.getRGB(0,0,side,side,null,0,side));
        Result result = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(source)));
        assertEquals("https://example.invalid/login?key=0123456789abcdef0123456789abcdef", result.getText());
    }

    @Test void capacityBoundary() throws Exception {
        assertEquals(2401, encode("a".repeat(152)).length);
        assertThrows(WriterException.class, () -> encode("a".repeat(153)));
    }

    @Test void packagedEncoderWorksWithoutExternalZxing() throws Exception {
        var jar = Path.of(System.getProperty("pluginJar")).toUri().toURL();
        try (var loader = new URLClassLoader(new java.net.URL[]{jar}, ClassLoader.getPlatformClassLoader())) {
            var grid = loader.loadClass(QrEncoder.class.getName());
            String sample = "https://example.invalid/login?key=1234567890";
            assertArrayEquals(encode(sample),(boolean[]) grid.getMethod("encode",String.class).invoke(null,sample));
            assertNull(loader.getResource("com/google/zxing/WriterException.class"));
            assertNotNull(loader.getResource("ZXing-LICENSE.txt"));
        }
    }

    @Test void neverTruncateLoginUrl() {
        assertThrows(IllegalArgumentException.class, () -> encode(""));
        assertThrows(WriterException.class, () -> encode("https://example.invalid/"+"x".repeat(180)));
    }
}
