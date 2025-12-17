package com.app.minutestohours;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextMinutes, editTextMode;
    private AppCompatButton btnConvert, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textMinutesToHoursResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextMinutes = findViewById(R.id.editTextMinutes);
        editTextMode = findViewById(R.id.editTextMode);
        btnConvert = findViewById(R.id.btnConvertMTH);
        btnCopy = findViewById(R.id.btnCopyMTH);
        btnShare = findViewById(R.id.btnShareMTH);
        btnReset = findViewById(R.id.btnResetMTH);
        resultCard = findViewById(R.id.resultCardMinutesToHours);
        textMinutesToHoursResult = findViewById(R.id.textMinutesToHoursResult);

        resultCard.setVisibility(View.VISIBLE);
        textMinutesToHoursResult.setText("HH:MM will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertMinutes();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void convertMinutes() {
        String minutesStr = editTextMinutes.getText().toString().trim();
        String modeStr = editTextMode.getText().toString().trim().toLowerCase();

        if (minutesStr.isEmpty() || modeStr.isEmpty()) {
            Toast.makeText(this, "Enter minutes and mode.", Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(minutesStr.replaceAll("[^0-9]", ""));
            if (minutes < 0) throw new NumberFormatException();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid non-negative minutes.", Toast.LENGTH_SHORT).show();
            return;
        }

        int hours = minutes / 60;
        int mins = minutes % 60;
        String sep = ":";

        if (modeStr.contains("word")) {
            sep = " hours and ";
            resultText = hours + sep + mins + " minutes";
        } else if (modeStr.contains("compact")) {
            resultText = String.format("%02dh %02dm", hours, mins);
        } else {
            // Default HH:MM, e.g. 02:15
            resultText = String.format("%02d:%02d", hours, mins);
        }

        textMinutesToHoursResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MinutesToHours Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextMinutes.setText("");
        editTextMode.setText("");
        resultText = "";
        textMinutesToHoursResult.setText("HH:MM will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}