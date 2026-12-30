package com.example.gradechecker;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "GradeChecker";
    private static final String KEY_GRADE = "grade";
    private EditText etMark;
    private TextView tvGrade;
    private ArrayList<String> history = new ArrayList<>();
    private LinearLayout historyBox;  // findViewById in onCreate
    private static final String KEY_HISTORY = "history";

    private void addHistoryRow(String line) {
        TextView tv = new TextView(this);
        tv.setText(line);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setPadding(0, dp(4), 0, dp(4));
        historyBox.addView(tv, 0);   // newest on top
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putStringArrayList(KEY_HISTORY, history);
        super.onSaveInstanceState(outState);
        outState.putString(KEY_GRADE,
                tvGrade.getText().toString());
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etMark = findViewById(R.id.etMark);
        tvGrade = findViewById(R.id.tvGrade);
        historyBox = findViewById(R.id.historyBox);
        if (savedInstanceState != null) {
            ArrayList<String> saved =
                    savedInstanceState.getStringArrayList(KEY_HISTORY);
            if (saved != null) {
                history = saved;
                for (String line : history) addHistoryRow(line);
            }

            tvGrade.setText(
                    savedInstanceState.getString(KEY_GRADE, ""));
        }

        Button btnCheck = findViewById(R.id.btnCheck);

        btnCheck.setOnClickListener(v -> {
            String text = etMark.getText().toString();
            if (text.isEmpty()) {
                etMark.setError("Enter a mark");
                return;
            }
            int mark = Integer.parseInt(text);

            Log.d(TAG, "mark = " + mark);
            AlertDialog wait = new MaterialAlertDialogBuilder(this)
                    .setView(R.layout.dialog_wait)
                    .setCancelable(false).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                wait.dismiss();   // when the work ends
                String grade = toGrade(mark);
                tvGrade.setText("Grade: " + grade);

                Intent intent = new Intent(MainActivity.this,
                        ResultActivity.class);
                intent.putExtra(ResultActivity.EXTRA_MARK, mark);
                intent.putExtra(ResultActivity.EXTRA_GRADE, grade);
                String line = mark + " -> " + grade;
                history.add(line);
                addHistoryRow(line);
                startActivity(intent);
            }, 1500);            // 1.5 seconds
        });
        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear the mark?")
                        .setMessage("The box will be emptied.")
                        .setPositiveButton("Clear", (d, w) -> {
                            etMark.setText("");
                            tvGrade.setText("");
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        Log.d(TAG, "Main onCreate");
    }

    // last line of onCreate():  Log.d(TAG, "Main onCreate");

    @Override
    protected void onStart(){
        super.onStart();   Log.d(TAG, "Main onStart");
    }
    @Override
    protected void onResume() {
        super.onResume();  Log.d(TAG, "Main onResume");
    }
    @Override
    protected void onPause() {
        super.onPause();   Log.d(TAG, "Main onPause");
    }
    @Override
    protected void onStop() {
        super.onStop();    Log.d(TAG, "Main onStop");
    }
    @Override
    protected void onDestroy() {
        super.onDestroy(); Log.d(TAG, "Main onDestroy");
    }


    private String toGrade(int mark) {
        if (mark >= 80) return "A";
        else if (mark >= 65) return "B";
        else if (mark >= 50) return "C";
        else if (mark >= 40) return "D";
        else return "F (fail)";
    }

}
