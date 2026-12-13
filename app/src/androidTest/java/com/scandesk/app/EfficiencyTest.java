package com.scandesk.app;

import static org.junit.Assert.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public final class EfficiencyTest {
    @Test public void readsOnlyTheScoreWindowAndReusesWholeModelOutput() {
        float[] scores = {1, 2, 3, 4};
        FloatBuffer buffer = FloatBuffer.wrap(scores);
        assertSame(scores, ChineseOcr.scoreArray(buffer));
        buffer.position(1);
        buffer.limit(3);
        assertArrayEquals(new float[]{2, 3}, ChineseOcr.scoreArray(buffer), 0);
        assertEquals(1, buffer.position());
        assertArrayEquals(new float[]{2, 3}, ChineseOcr.scoreArray(buffer.slice()), 0);
        assertArrayEquals(scores, ChineseOcr.scoreArray(FloatBuffer.wrap(scores).asReadOnlyBuffer()), 0);
        FloatBuffer direct = ByteBuffer.allocateDirect(16).asFloatBuffer();
        direct.put(scores);
        direct.rewind();
        assertArrayEquals(scores, ChineseOcr.scoreArray(direct), 0);
    }

    @Test public void unaffectedPagesSurviveDocumentRevisionsButEditsNeverUseStalePixels() {
        ScanDocument.Page a = new ScanDocument.Page("a", 0, CropQuad.FULL, ScanDocument.Filter.AUTO);
        ScanDocument.Page b = new ScanDocument.Page("b", 0, CropQuad.FULL, ScanDocument.Filter.AUTO);
        ScanDocument doc = new ScanDocument("scan", "scan", 0, 1, List.of(a, b));
        ScanDocument reordered = doc.withPages(List.of(b.rotate(), a));
        String original = MainActivity.previewKey(doc, a, false, true);
        assertEquals(original, MainActivity.previewKey(reordered, a, false, true));
        assertNotEquals(original, MainActivity.previewKey(doc, a.rotate(), false, true));
        assertNotEquals(original, MainActivity.previewKey(doc, a.filter(ScanDocument.Filter.GRAY), false, true));
        assertNotEquals(original, MainActivity.previewKey(doc, a.crop(a.crop.move(0, .2f, .2f)), false, true));
        assertNotEquals(original, MainActivity.previewKey(doc, a, true, true));
        assertNotEquals(original, MainActivity.previewKey(doc, a, false, false));
        assertNotEquals(original, MainActivity.previewKey(doc, a.flattened(), false, true));
        assertNotEquals(MainActivity.previewKey(doc, a.flattened(), false, true),
                MainActivity.previewKey(reordered, a.flattened(), false, true));
    }
}
