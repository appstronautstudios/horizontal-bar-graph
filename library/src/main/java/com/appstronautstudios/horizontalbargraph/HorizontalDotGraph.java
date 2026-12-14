package com.appstronautstudios.horizontalbargraph;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;

import com.appstronautstudios.generalutils.Boxer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class HorizontalDotGraph extends LinearLayout {

    public HorizontalDotGraph(Context context) {
        this(context, new HashMap<>());
    }

    public HorizontalDotGraph(Context context, HashMap<String, Integer> dotCounts) {
        this(context, dotCounts, false);
    }

    public HorizontalDotGraph(Context context, HashMap<String, Integer> dotCounts, boolean sortByValue) {
        this(context, dotCounts, sortByValue, Color.RED, Color.GREEN);
    }

    public HorizontalDotGraph(Context context, HashMap<String, Integer> dotCounts, boolean sortByValue, @ColorInt int startColor, @ColorInt int endColor) {
        this(context, dotCounts, sortByValue, startColor, endColor, getBestValue(dotCounts), getWorstValue(dotCounts));
    }

    public HorizontalDotGraph(Context context, HashMap<String, Integer> dotCounts, boolean sortByValue, @ColorInt int startColor, @ColorInt int endColor, int dotBest, int dotWorst) {
        super(context);
        configureWithData(dotCounts, dotBest, dotWorst, sortByValue, startColor, endColor);
    }

    public HorizontalDotGraph(Context context, List<String> titles) {
        super(context);
        configureWithTitles(titles);
    }

    private static int getBestValue(HashMap<String, Integer> dotCounts) {
        int bestValue = 0;
        for (String key : dotCounts.keySet()) {
            int value = Boxer.unbox(dotCounts.get(key));
            if (value > bestValue) bestValue = value;
        }
        return bestValue;
    }

    private static int getWorstValue(HashMap<String, Integer> dotCounts) {
        int worstValue = 0;
        for (String key : dotCounts.keySet()) {
            int value = Boxer.unbox(dotCounts.get(key));
            if (value < worstValue) worstValue = value;
        }
        return worstValue;
    }

    private void configureWithData(HashMap<String, Integer> dotCounts, int dotBest, int dotWorst, boolean sort, @ColorInt int startColor, @ColorInt int endColor) {
        // 1. Generate the base rainbow gradient
        int[] colours = HBGUtils.generateRainbowGradient(startColor, endColor, Math.abs(dotBest - dotWorst) + 1);

        // 2. Handle the dotBest < dotWorst logic (Reversing the rainbow)
        int[] finalColours;
        if (dotBest < dotWorst) {
            int[] reversed = new int[colours.length];
            for (int i = 0; i < colours.length; i++) {
                reversed[i] = colours[colours.length - 1 - i];
            }
            finalColours = reversed;
        } else {
            finalColours = colours;
        }

        // 3. Convert to BarSegments using the correctly oriented colors
        ArrayList<GraphSegment> segments = new ArrayList<>();
        for (String key : dotCounts.keySet()) {
            int dotValue = Boxer.unbox(dotCounts.get(key));

            // Safety check to prevent IndexOutOfBounds if dotValue is outside the best/worst range
            int colorIndex = Math.min(Math.max(dotValue, 0), finalColours.length - 1);

            segments.add(new GraphSegment(key, dotValue, finalColours[colorIndex]));
        }

        // 4. Sort segments by value (descending) first, label (ascending) second
        if (sort) {
            Collections.sort(segments, new Comparator<GraphSegment>() {
                @Override
                public int compare(GraphSegment s1, GraphSegment s2) {
                    int result = Integer.compare(s2.value(), s1.value()); // High to Low
                    return (result != 0) ? result : s1.label().compareTo(s2.label());
                }
            });
        }

        configureWithData(segments);
    }

    private void configureWithData(List<GraphSegment> segments) {
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        LinearLayout container = (LinearLayout) inflate(getContext(), R.layout.view_horizontal_dot_breakdown, null);
        container.setLayoutParams(params);

        TextView emptyTextTV = container.findViewById(R.id.no_data_tv);
        addView(container);

        if (segments == null || segments.isEmpty()) {
            emptyTextTV.setVisibility(View.VISIBLE);
        } else {
            emptyTextTV.setVisibility(View.GONE);
        }

        int index = 1;
        for (GraphSegment segment : segments) {
            View legendSegment = inflate(getContext(), R.layout.view_type_dot_cell, null);
            CircleImageView typeLegend = legendSegment.findViewById(R.id.type_legend);
            TextView typeTitle = legendSegment.findViewById(R.id.type_title);
            TextView typeValue = legendSegment.findViewById(R.id.type_value);

            // Use the color already baked into the segment
            typeLegend.setImageDrawable(new ColorDrawable(segment.colour()));

            typeTitle.setText(index + ". " + segment.label());
            typeValue.setText(String.valueOf(segment.value()));

            index++;
            container.addView(legendSegment);
        }
    }

    private void configureWithTitles(List<String> titles) {
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        LinearLayout container = (LinearLayout) inflate(getContext(), R.layout.view_horizontal_dot_breakdown, null);
        container.setLayoutParams(params);

        TextView emptyTextTV = container.findViewById(R.id.no_data_tv);
        addView(container);

        if (titles == null || titles.isEmpty()) {
            emptyTextTV.setVisibility(View.VISIBLE);
        } else {
            emptyTextTV.setVisibility(View.GONE);
        }

        int index = 1;
        for (String title : titles) {
            View legendSegment = inflate(getContext(), R.layout.view_type_dot_cell, null);
            CircleImageView typeLegend = legendSegment.findViewById(R.id.type_legend);
            TextView typeTitle = legendSegment.findViewById(R.id.type_title);
            TextView typeValue = legendSegment.findViewById(R.id.type_value);

            typeLegend.setVisibility(View.GONE);
            typeValue.setVisibility(View.GONE);
            typeTitle.setText(index + ". " + title);

            index++;
            container.addView(legendSegment);
        }
    }
}