package github.rugeovo.bilionekeyreward.qr;

import static github.rugeovo.bilionekeyreward.qr.GridSpec.*;

import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import java.util.Collections;

public final class QrEncoder {
    private QrEncoder() {}

    public static boolean[] encode(String url) throws WriterException {
        if (url.isEmpty() || !url.chars().allMatch(c -> c >= 33 && c <= 126))
            throw new IllegalArgumentException("Expected an ASCII URL");
        ByteMatrix matrix = Encoder.encode(url, ErrorCorrectionLevel.M,
                Collections.singletonMap(EncodeHintType.QR_VERSION, VERSION)).getMatrix();
        if (matrix.getWidth() != SIZE || matrix.getHeight() != SIZE) throw new IllegalStateException();
        boolean[] bits = new boolean[SIZE * SIZE];
        for (int i = 0; i < bits.length; i++) bits[i] = matrix.get(i % SIZE, i / SIZE) == 1;
        return bits;
    }
}
