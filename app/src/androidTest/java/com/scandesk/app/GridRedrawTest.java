package com.scandesk.app;

import static org.junit.Assert.*;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public final class GridRedrawTest {
    @Test public void largeGridReusesLayoutAndReflectsEditsAndResizing() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
            List<OfficeTable.Cell> cells = new ArrayList<>();
            for (int r = 0; r < OfficeTable.MAX_ROWS; r++) {
                for (int c = 0; c < OfficeTable.MAX_COLUMNS; c++) {
                    cells.add(new OfficeTable.Cell(r, c, 1, 1, "单元 " + r + "-" + c));
                }
            }
            OfficeTable table = new OfficeTable("清单", 1, OfficeTable.MAX_ROWS, OfficeTable.MAX_COLUMNS, false, cells);
            TableGridView grid = new TableGridView(context, new ScanUi(context), table, (cell, view) -> {});
            Bitmap bitmap = Bitmap.createBitmap(720, 1100, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            try {
                render(grid, canvas);
                int before = hash(bitmap);
                for (int i = 0; i < 5; i++) grid.draw(canvas);
                assertEquals(before, hash(bitmap));
                long[] nanos = new long[31];
                for (int i = 0; i < nanos.length; i++) {
                    long start = SystemClock.elapsedRealtimeNanos();
                    grid.resizeRow(2, 52 + i % 2);
                    render(grid, canvas);
                    nanos[i] = SystemClock.elapsedRealtimeNanos() - start;
                }
                Arrays.sort(nanos);
                Log.i("GridRedraw", "resize_draw_median_us=" + nanos[nanos.length / 2] / 1000);
                int resized = hash(bitmap);
                assertNotEquals(before, resized);
                table.cell(1, 1).text = "ABC";
                grid.cellChanged(table.cell(1, 1));
                render(grid, canvas);
                assertNotEquals(resized, hash(bitmap));
                grid.resetDimensions();
                table.cell(1, 1).text = "单元 1-1";
                grid.cellChanged(table.cell(1, 1));
                render(grid, canvas);
                assertEquals(before, hash(bitmap));
            } finally { bitmap.recycle(); }
        });
    }

    private static void render(TableGridView grid, Canvas canvas) {
        int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        grid.measure(spec, spec);
        grid.layout(0, 0, grid.getMeasuredWidth(), grid.getMeasuredHeight());
        grid.draw(canvas);
    }

    private static int hash(Bitmap bitmap) {
        int[] pixels = new int[bitmap.getWidth() * bitmap.getHeight()];
        bitmap.getPixels(pixels, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
        return Arrays.hashCode(pixels);
    }
}
