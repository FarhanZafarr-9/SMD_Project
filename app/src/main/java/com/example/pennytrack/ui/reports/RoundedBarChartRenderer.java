package com.example.pennytrack.ui.reports;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;

import com.github.mikephil.charting.animation.ChartAnimator;
import com.github.mikephil.charting.buffer.BarBuffer;
import com.github.mikephil.charting.interfaces.dataprovider.BarDataProvider;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.renderer.BarChartRenderer;
import com.github.mikephil.charting.utils.Transformer;
import com.github.mikephil.charting.utils.Utils;
import com.github.mikephil.charting.utils.ViewPortHandler;

/** Bar renderer with rounded tops, matching the report mockup. */
public class RoundedBarChartRenderer extends BarChartRenderer {

    private final Path path = new Path();
    private final RectF rect = new RectF();

    public RoundedBarChartRenderer(BarDataProvider chart, ChartAnimator animator,
                                   ViewPortHandler viewPortHandler) {
        super(chart, animator, viewPortHandler);
    }

    @Override
    protected void drawDataSet(Canvas c, IBarDataSet dataSet, int index) {
        Transformer trans = mChart.getTransformer(dataSet.getAxisDependency());

        BarBuffer buffer = mBarBuffers[index];
        buffer.setPhases(mAnimator.getPhaseX(), mAnimator.getPhaseY());
        buffer.setDataSet(index);
        buffer.setInverted(mChart.isInverted(dataSet.getAxisDependency()));
        buffer.setBarWidth(mChart.getBarData().getBarWidth());
        buffer.feed(dataSet);
        trans.pointValuesToPixel(buffer.buffer);

        boolean singleColor = dataSet.getColors().size() == 1;
        if (singleColor) mRenderPaint.setColor(dataSet.getColor());

        for (int j = 0; j < buffer.size(); j += 4) {
            if (!mViewPortHandler.isInBoundsLeft(buffer.buffer[j + 2])) continue;
            if (!mViewPortHandler.isInBoundsRight(buffer.buffer[j])) break;

            if (!singleColor) mRenderPaint.setColor(dataSet.getColor(j / 4));

            float left = buffer.buffer[j];
            float top = buffer.buffer[j + 1];
            float right = buffer.buffer[j + 2];
            float bottom = buffer.buffer[j + 3];
            float radius = Math.min((right - left) / 2f, Utils.convertDpToPixel(7f));

            rect.set(left, top, right, bottom);
            path.reset();
            path.moveTo(rect.left, rect.bottom);
            path.lineTo(rect.left, rect.top + radius);
            path.quadTo(rect.left, rect.top, rect.left + radius, rect.top);
            path.lineTo(rect.right - radius, rect.top);
            path.quadTo(rect.right, rect.top, rect.right, rect.top + radius);
            path.lineTo(rect.right, rect.bottom);
            path.close();
            c.drawPath(path, mRenderPaint);
        }
    }
}
