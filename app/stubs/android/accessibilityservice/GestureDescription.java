package android.accessibilityservice;
import android.graphics.Path;
public final class GestureDescription {
    public static class StrokeDescription {
        public StrokeDescription(Path p, long inicio, long duracao, boolean continua) {}
        public long getDuration() { return 0; }
        public StrokeDescription continueStroke(Path p, long inicio, long duracao, boolean continua) { return null; }
    }
    public static class Builder {
        public Builder addStroke(StrokeDescription s) { return this; }
        public GestureDescription build() { return null; }
    }
}
