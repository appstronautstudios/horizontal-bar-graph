package com.appstronautstudios.horizontalbargraph;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TableRow;
import android.widget.TextView;

import com.appstronautstudios.generalutils.AppstronautUtils;
import com.appstronautstudios.generalutils.Boxer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class HorizontalBarGraph extends LinearLayout {

    public HorizontalBarGraph(Context context) {
        this(context, new HashMap<>());
    }

    /**
     * @param context   context
     * @param barCounts key/value pairs of segment titles and their counts
     */
    public HorizontalBarGraph(Context context, HashMap<String, Integer> barCounts) {
        this(context, barCounts, false, false, -1);
    }

    public HorizontalBarGraph(Context context, HashMap<String, Integer> barCounts, boolean showPercentInSegment, boolean showPercentInLegend, int valueMinimum) {
        super(context);

        int[] colourSet = AppstronautUtils.getColourSet(null, barCounts.size(), true);
        ArrayList<GraphSegment> segments = new ArrayList<>();
        int i = 0;
        for (String key : barCounts.keySet()) {
            segments.add(new GraphSegment(key, Boxer.unbox(barCounts.get(key)), colourSet[i]));
            i++;
        }
        configureWithData(segments, showPercentInSegment, showPercentInLegend, valueMinimum);
    }

    /**
     * Create a HorizontalBarGraph with pre-defined segments each with their own name, colour and
     * count
     *
     * @param context  context
     * @param segments BarSegment components. Order does not matter - will be sorted
     */
    public HorizontalBarGraph(Context context, List<GraphSegment> segments) {
        this(context, segments, -1);
    }

    public HorizontalBarGraph(Context context, List<GraphSegment> segments, int valueMinimum) {
        this(context, segments, false, false, valueMinimum);
    }

    public HorizontalBarGraph(Context context, List<GraphSegment> segments, boolean showValueAsNumber, boolean showValueInSegment, int valueMinimum) {
        super(context);

        configureWithData(segments, showValueAsNumber, showValueInSegment, valueMinimum);
    }

    private void configureWithData(List<GraphSegment> segments, boolean showValueAsNumber, boolean showValueInSegment, int valueMinimum) {
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        LinearLayout container = (LinearLayout) inflate(getContext(), R.layout.view_horizontal_bar_breakdown, null);
        container.setLayoutParams(params);

        LinearLayout barContainer = container.findViewById(R.id.bar_layout);
        LinearLayout legendContainer = container.findViewById(R.id.legend_container);
        TextView emptyTextTV = container.findViewById(R.id.no_data_tv);

        addView(container);

        // clear first
        barContainer.removeAllViews();
        legendContainer.removeAllViews();

        // get total count for generating percentages
        int totalCount = 0;
        for (GraphSegment segment : segments) {
            totalCount += segment.value();
        }

        // sort segments by value first label second
        Collections.sort(segments, new Comparator<GraphSegment>() {
            @Override
            public int compare(GraphSegment s1, GraphSegment s2) {
                int result = Integer.compare(s2.value(), s1.value()); // Descending
                if (result != 0) {
                    return result;
                } else {
                    return s1.label().compareTo(s2.label()); // Ascending Alpha
                }
            }
        });

        // config
        if (totalCount > 0) {
            for (GraphSegment segment : segments) {
                if (segment.value() <= valueMinimum)
                    continue; // don't graph segments that are below cutoff

                float percent = ((float) segment.value() / totalCount);
                String percentString = AppstronautUtils.getNumberString(percent * 100, 1, false) + "%";
                String countString = String.valueOf(segment.value());

                // scaled bar segment. Only add if has value
                if (segment.value() > 0) {
                    TextView barView = (TextView) inflate(getContext(), R.layout.view_horizontal_bar_segment, null);
                    barView.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.MATCH_PARENT, percent));
                    barView.setBackground(new ColorDrawable(segment.colour()));
                    if (showValueInSegment) {
                        barView.setText(showValueAsNumber ? countString : percentString);
                    }
                    barContainer.addView(barView);

                    // spacer. Only add if has value
                    Space space = new Space(getContext());
                    space.setLayoutParams(new TableRow.LayoutParams(4, TableRow.LayoutParams.MATCH_PARENT));
                    barContainer.addView(space);
                }

                // create legend segment with colour, title and percent
                View legendSegment = inflate(getContext(), R.layout.view_horizontal_bar_legend, null);
                CircleImageView typeLegend = legendSegment.findViewById(R.id.type_legend);
                TextView typeTitle = legendSegment.findViewById(R.id.type_title);
                TextView typePercent = legendSegment.findViewById(R.id.type_percent);

                typeLegend.setImageDrawable(new ColorDrawable(segment.colour()));
                typeTitle.setText(segment.label());
                typePercent.setText(showValueAsNumber ? countString : percentString);
                legendContainer.addView(legendSegment);
            }
            emptyTextTV.setVisibility(View.GONE);
            barContainer.setVisibility(View.VISIBLE);
        } else {
            //show no data view
            emptyTextTV.setVisibility(View.VISIBLE);
            barContainer.setVisibility(View.GONE);
        }
    }
}