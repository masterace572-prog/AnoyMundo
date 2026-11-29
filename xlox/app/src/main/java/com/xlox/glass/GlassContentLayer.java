package com.xlox.glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;
import android.util.AttributeSet;
import android.widget.FrameLayout;

/**
 * The single shared content layer for a screen. On glass tiers (API 31+,
 * hardware canvas) it records itself into a {@link RenderNode} every draw and
 * replays that node to the screen — so glass elements can re-sample the same
 * display list without any CPU readback. Below 31 (or without hardware
 * acceleration) it is a plain FrameLayout with zero overhead.
 *
 * There is exactly one content layer per screen; glass views sample it and
 * are never nested inside each other.
 */
public final class GlassContentLayer extends FrameLayout {

    /** Called on the UI thread right after the layer re-records itself. */
    public interface ContentListener {
        void onContentRecorded();
    }

    private boolean recording;
    private RenderNode node;
    private int nodeWidth = -1;
    private int nodeHeight = -1;
    private ContentListener listener;

    public GlassContentLayer(Context context) {
        super(context);
    }

    public GlassContentLayer(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GlassContentLayer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /** Starts/stops self-recording. Only call with true on API 31+. */
    public void setRecording(boolean recording) {
        this.recording = recording;
        if (!recording) node = null;
    }

    public void setContentListener(ContentListener listener) {
        this.listener = listener;
    }

    /** The latest recorded content. Null unless recording on API 31+. */
    public RenderNode recordedNode() {
        return node;
    }

    @Override
    public void draw(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= 31 && recording && canvas.isHardwareAccelerated()) {
            if (node == null) node = new RenderNode("glassContent");
            if (nodeWidth != getWidth() || nodeHeight != getHeight()) {
                nodeWidth = getWidth();
                nodeHeight = getHeight();
            }
            Canvas recordingCanvas = node.beginRecording(nodeWidth, nodeHeight);
            try {
                super.draw(recordingCanvas);
            } finally {
                node.endRecording();
            }
            canvas.drawRenderNode(node);
            if (listener != null) listener.onContentRecorded();
            return;
        }
        super.draw(canvas);
    }
}
