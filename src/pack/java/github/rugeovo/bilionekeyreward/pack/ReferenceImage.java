package github.rugeovo.bilionekeyreward.pack;

import static github.rugeovo.bilionekeyreward.qr.GridSpec.*;
import static github.rugeovo.bilionekeyreward.qr.QrEncoder.encode;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class ReferenceImage {
    static void write(Path image) throws Exception {
        String text = "https://example.invalid/login?key=0123456789abcdef0123456789abcdef";
        boolean[] bits = encode(text);
        int side = WIDTH * 6;
        BufferedImage qr = new BufferedImage(side,side,BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) {
            int r = y / 6 - MARGIN, c = x / 6 - MARGIN;
            boolean black = r >= 0 && r < SIZE && c >= 0 && c < SIZE && bits[r*SIZE+c];
            qr.setRGB(x,y,black ? 0 : 0xffffff);
        }
        ImageIO.write(qr, "png", image.toFile());
    }
}
