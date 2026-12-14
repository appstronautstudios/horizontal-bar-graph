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
import java.util.HashMap;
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

        addGraphToContainer(testContainer, "No Data", new HorizontalBarGraph(this));

        addGraphToContainer(testContainer, "Empty Data", new HorizontalBarGraph(this, new HashMap<>()));

        HashMap<String, Integer> singleBarData = new HashMap<>();
        singleBarData.put(generateRandomWord(), 5);
        addGraphToContainer(testContainer, "Exactly One Data Point", new HorizontalBarGraph(this, singleBarData));

        // dot chart with default colours
        ArrayList<String> fakeTitleData = new ArrayList<>();
        LinkedHashMap<String, Integer> fakeDotData = new LinkedHashMap<>();
        int dotNumColours = new Random().nextInt(10) + 10;
        for (int j = 0; j < dotNumColours; j++) {
            String randomWord = generateRandomWord();
            fakeTitleData.add(randomWord);
            fakeDotData.put(randomWord, new Random().nextInt(10));

        }

        // dot chart with default colours
        addGraphToContainer(testContainer, "Default", new HorizontalDotGraph(this, fakeDotData));

        // sorted
        addGraphToContainer(testContainer, "Sorted", new HorizontalDotGraph(this, fakeDotData, true));

        // sorted with custom colours
        addGraphToContainer(testContainer, "Sorted, Custom Colours", new HorizontalDotGraph(this, fakeDotData, true, Color.MAGENTA, Color.CYAN));

        // default colours but limited range
        addGraphToContainer(testContainer, "Limited Range (0worst -> 5+best)", new HorizontalDotGraph(this, fakeDotData, false, Color.RED, Color.GREEN, 5, 0));

        // custom colours, sorted by value, limited range and reversed best
        addGraphToContainer(testContainer, "Sorted, Custom Colours, Limited Range, Reversed  (5+worst -> 0best)", new HorizontalDotGraph(this, fakeDotData, true, Color.parseColor("#FF9800"), Color.parseColor("#795548"), 0, 5));

        // no dots
        addGraphToContainer(testContainer, "No dots", new HorizontalDotGraph(this, fakeTitleData));

        addGraphToContainer(testContainer, "No data", new HorizontalDotGraph(this));

        addGraphToContainer(testContainer, "Empty data", new HorizontalDotGraph(this, new HashMap<>()));

        HashMap<String, Integer> singleDotData = new HashMap<>();
        singleDotData.put(generateRandomWord(), 5);
        addGraphToContainer(testContainer, "Exactly One Data Point", new HorizontalDotGraph(this, singleDotData));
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