package com.appstronautstudios.horizontalbargraphdemo;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.appstronautstudios.horizontalbargraph.GraphSegment;
import com.appstronautstudios.horizontalbargraph.HorizontalBarGraph;
import com.appstronautstudios.horizontalbargraph.HorizontalDotGraph;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        configure();

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            configure();
        });
    }

    private void configure() {
        LinearLayout testContainer = findViewById(R.id.test_container);
        testContainer.removeAllViews();

        // bar chart with default colours
        LinkedHashMap<String, Integer> fakeData1 = new LinkedHashMap<>();
        int numColours = new Random().nextInt(10) + 10;
        for (int j = 0; j < numColours; j++) {
            fakeData1.put(generateRandomWord(), new Random().nextInt(10));
        }
        addGraphToContainer(testContainer, "Default Colours", new HorizontalBarGraph(this, fakeData1));

        // bar chart with custom colours
        ArrayList<GraphSegment> segments = new ArrayList<>();
        int[] customColours = new int[]{
                Color.parseColor("#f1ed92"),
                Color.parseColor("#914b55"),
                Color.parseColor("#ef95af"),
                Color.parseColor("#22fc0d"),
                Color.parseColor("#0e52be"),
                Color.parseColor("#9aa54e"),
                Color.parseColor("#107a05"),
                Color.parseColor("#a57fd1"),
                Color.parseColor("#e4ddaa"),
                Color.parseColor("#172717"),
                Color.parseColor("#4137f9")};
        for (int j = 0; j < 10; j++) {
            segments.add(new GraphSegment(generateRandomWord(), new Random().nextInt(10), customColours[j]));
        }
        addGraphToContainer(testContainer, "Custom Colours", new HorizontalBarGraph(this, segments));

        // bar chart with custom colours and cutoff
        addGraphToContainer(testContainer, "Custom Colours (minimum 3)", new HorizontalBarGraph(this, segments, 3));

        // bar chart with custom colours, percent value and percent in segments
        addGraphToContainer(testContainer, "Custom Colours w/ numbers in graph & legend", new HorizontalBarGraph(this, segments, true, true, -1));

        // bar chart with custom colours, percent value and percent in segments
        addGraphToContainer(testContainer, "Custom Colours w/ percent in graph & legend", new HorizontalBarGraph(this, segments, false, true, -1));

        // dot chart with default colours
        LinkedHashMap<String, Integer> fakeDefaultDotData = new LinkedHashMap<>();
        int dotNumColours = new Random().nextInt(10) + 10;
        for (int j = 0; j < dotNumColours; j++) {
            fakeDefaultDotData.put(generateRandomWord(), new Random().nextInt(10));
        }
        addGraphToContainer(testContainer, "Dot Graph Default", new HorizontalDotGraph(this, fakeDefaultDotData));

        // sorted
        addGraphToContainer(testContainer, "Dot Graph Sorted", new HorizontalDotGraph(this, fakeDefaultDotData, true));

        // dot chart with default colours but limited range
        addGraphToContainer(testContainer, "Dot Graph Limited Range (0-5)", new HorizontalDotGraph(this, fakeDefaultDotData, 5, 0));

        // dot chart with default colours but limited range and reversed best
        addGraphToContainer(testContainer, "Dot Graph Limited Range Reversed (5-0)", new HorizontalDotGraph(this, fakeDefaultDotData, 0, 5));
    }

    private void addGraphToContainer(LinearLayout container, String title, View graphView) {
        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(24, 24, 24, 24);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(16f);
        cardView.setCardElevation(8f);
        cardView.setUseCompatPadding(true);

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(32, 32, 32, 32);

        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextSize(18f);
        titleTv.setPadding(0, 0, 0, 16);
        titleTv.setTextColor(Color.BLACK);

        innerLayout.addView(titleTv);
        innerLayout.addView(graphView);
        cardView.addView(innerLayout);
        container.addView(cardView);
    }

    private static String generateRandomWord() {
        String randomString;
        Random random = new Random();
        char[] word = new char[random.nextInt(8) + 3];
        for (int j = 0; j < word.length; j++) {
            word[j] = (char) ('a' + random.nextInt(26));
        }
        randomString = new String(word);
        return randomString;
    }
}