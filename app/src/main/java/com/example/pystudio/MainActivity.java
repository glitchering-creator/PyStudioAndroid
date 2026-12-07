package com.example.pystudio;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.widget.*;
import android.text.InputType;
import android.text.method.ScrollingMovementMethod;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import com.chaquo.python.PyObject;
import java.io.*;

public class MainActivity extends Activity {
    private EditText editor;
    private TextView output;
    private static final int OPEN_FILE = 10, SAVE_FILE = 11;
    private String pendingSave = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!Python.isStarted()) Python.start(new AndroidPlatform(this));
        buildUi();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(12), dp(12), dp(12), dp(10));
        page.setBackgroundColor(0xFFF4F6FA);

        TextView heading = new TextView(this);
        heading.setText("PyStudio  •  Python 3");
        heading.setTextSize(21); heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(0xFF172033);
        page.addView(heading, new LinearLayout.LayoutParams(-1, dp(42)));

        LinearLayout actions = new LinearLayout(this);
        Button run = button("▶ Run");
        Button open = button("Open");
        Button save = button("Save");
        Button clear = button("Clear output");
        actions.addView(run); actions.addView(open); actions.addView(save); actions.addView(clear);
        page.addView(actions);

        editor = new EditText(this);
        editor.setGravity(android.view.Gravity.TOP | android.view.Gravity.LEFT);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setTextSize(14);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE |
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editor.setSingleLine(false);
        editor.setHorizontallyScrolling(true);
        editor.setBackgroundColor(0xFFFFFFFF);
        editor.setPadding(dp(12), dp(12), dp(12), dp(12));
        editor.setText("print('Hello, Android!')\n\nfor i in range(5):\n    print(i)\n");
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, 0, 1f);
        ep.topMargin = dp(10); ep.bottomMargin = dp(10);
        page.addView(editor, ep);

        TextView outLabel = new TextView(this);
        outLabel.setText("OUTPUT"); outLabel.setTextColor(0xFF536176);
        outLabel.setTypeface(null, Typeface.BOLD); outLabel.setTextSize(12);
        page.addView(outLabel);

        output = new TextView(this);
        output.setText("Ready. Tap Run to execute your script.");
        output.setTextColor(0xFFE5E7EB); output.setTextSize(13);
        output.setTypeface(Typeface.MONOSPACE);
        output.setMovementMethod(new ScrollingMovementMethod());
        output.setPadding(dp(12), dp(10), dp(12), dp(10));
        output.setBackgroundColor(0xFF172033);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1, dp(150));
        op.topMargin = dp(5);
        page.addView(output, op);
        setContentView(page);

        run.setOnClickListener(v -> execute());
        clear.setOnClickListener(v -> output.setText(""));
        open.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, OPEN_FILE);
        });
        save.setOnClickListener(v -> {
            pendingSave = editor.getText().toString();
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType("text/x-python"); i.putExtra(Intent.EXTRA_TITLE, "main.py");
            startActivityForResult(i, SAVE_FILE);
        });
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        return b;
    }

    private void execute() {
        output.setText("Running…");
        final String code = editor.getText().toString();
        new Thread(() -> {
            String result;
            try {
                PyObject module = Python.getInstance().getModule("runner");
                result = module.callAttr("run_code", code).toString();
            } catch (Throwable e) {
                result = "Interpreter error:\n" + e;
            }
            final String text = result;
            runOnUiThread(() -> output.setText(text.isEmpty() ? "(no output)" : text));
        }).start();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (requestCode == OPEN_FILE) {
                StringBuilder s = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(uri)))) {
                    String line; while ((line = r.readLine()) != null) s.append(line).append('\n');
                }
                editor.setText(s.toString());
            } else if (requestCode == SAVE_FILE) {
                try (OutputStream os = getContentResolver().openOutputStream(uri);
                     OutputStreamWriter w = new OutputStreamWriter(os)) {
                    w.write(pendingSave);
                }
                Toast.makeText(this, "File saved", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "File error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
