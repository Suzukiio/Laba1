package com.example.laba;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import org.rdr.radarbox.DSP.Complex;
import org.rdr.radarbox.DSP.FFT;
import java.util.ArrayList;

public class SecondActivity extends AppCompatActivity {

    private LineChart lineChartSine, lineChartFFT;
    private double freqq , ampl, pha,sr;
    private int nop ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_activity);

        Intent intent = getIntent();
        freqq = Double.parseDouble(intent.getStringExtra("frequency"));
        ampl = Double.parseDouble(intent.getStringExtra("amplitude"));
        pha = Double.parseDouble(intent.getStringExtra("phase"));
        nop = Integer.parseInt(intent.getStringExtra("number of points"));
        sr = Double.parseDouble(intent.getStringExtra("sample rating"));


        initViews();
        setupCharts();
        drawGraphs();
    }

    private void initViews() {
        lineChartSine = findViewById(R.id.lineChartSine);
        lineChartFFT = findViewById(R.id.lineChartFFT);
    }

    private void setupCharts() {
        setupChart(lineChartSine, "Signal");
        setupChart(lineChartFFT, "Spectrum");
    }

    private void setupChart(LineChart chart, String description) {
        chart.getDescription().setText(description);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);

        chart.getAxisRight().setEnabled(false);
    }

    private void drawGraphs() {
        ampl = Math.max(ampl, 0.1);
        freqq = Math.max(freqq, 1.0);
        nop = Math.max(nop, 64);
        if (sr < freqq * 2) {
            sr = freqq * 2.5;
        }

        double sampleRate = sr;

        drawSineWave(sampleRate);
        drawFFT(sampleRate);
    }

    private void drawSineWave(double sampleRate) {
        ArrayList<Entry> entries = new ArrayList<>();
        for (int i = 0; i < nop; i++) {
            double time = i / sampleRate;
            float y = (float)(ampl * Math.sin(2 * Math.PI * freqq * time + pha));
            entries.add(new Entry((float)time, y));
        }

        LineDataSet dataSet = createDataSet(entries, String.format("Sin %.1f Гц", freqq), Color.BLUE);
        lineChartSine.setData(new LineData(dataSet));
        lineChartSine.invalidate();
    }

    private void drawFFT(double sampleRate) {
        Complex[] signal = new Complex[nop];
        for (int i = 0; i < nop; i++) {
            double time = i / sampleRate;
            float re = (float)(ampl * Math.sin(2 * Math.PI * freqq * time + pha));
            signal[i] = new Complex(re, 0);
        }

        Complex[] fftResult = FFT.fft(signal);
        ArrayList<Entry> entries = new ArrayList<>();

        for (int i = 0; i < fftResult.length / 2; i++) {
            float freq = i * (float)sampleRate / fftResult.length;
            float magnitude = (float)(fftResult[i].abs() / (nop/2));
            if (magnitude > 0.001) {
                entries.add(new Entry(freq, magnitude));
            }
        }

        LineDataSet dataSet = createDataSet(entries, "Amplitude spectrum", Color.RED);
        lineChartFFT.setData(new LineData(dataSet));
        lineChartFFT.setVisibleXRangeMaximum((float)freqq * 3);
        lineChartFFT.invalidate();
    }

    private LineDataSet createDataSet(ArrayList<Entry> entries, String label, int color) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setLineWidth(2f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(true);
        return dataSet;
    }


    @Override
    protected void onStop() {
        if (lineChartSine != null) lineChartSine.clear();
        if (lineChartFFT != null) lineChartFFT.clear();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (lineChartSine != null) lineChartSine.clear();
        if (lineChartFFT != null) lineChartFFT.clear();
        super.onDestroy();
    }
}