package net.cutepiggy.client;

/** Converts a fraction of painted area to the top UV of the visible part of a heart. */
final class HeartMask {
    private final float[] rows;
    private final float total;

    HeartMask(float[] areas) {
        rows = areas.clone();
        float sum = 0;
        for (float area : rows) sum += area;
        total = sum;
    }

    float cut(float fraction) {
        if (fraction <= 0 || total == 0) return 1;
        if (fraction >= 1) return 0;
        float remaining = total * fraction;
        for (int y = rows.length - 1; y >= 0; y--) {
            if (rows[y] > 0 && remaining <= rows[y]) {
                return (y + 1 - remaining / rows[y]) / rows.length;
            }
            remaining -= rows[y];
        }
        return 0;
    }
}
