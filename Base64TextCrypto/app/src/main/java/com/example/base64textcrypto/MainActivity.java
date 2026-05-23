package com.example.base64textcrypto;

import android.app.Activity;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;
import android.graphics.Typeface;
import android.graphics.Color;

import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private EditText inputText;
    private EditText outputText;

    /*
     * کلید ثابت داخل برنامه
     * اگر خواستی کلید را عوض کنی، فقط مقدار این رشته را تغییر بده.
     */
    private static final String FIXED_KEY = "MyFixedSecretKey_ChangeThis_2026";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setTitle("Base64 Text Crypto");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));
        root.setBackgroundColor(Color.parseColor("#F5F5F5"));

        TextView title = new TextView(this);
        title.setText("Base64 Text Crypto");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#222222"));
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        TextView subtitle = new TextView(this);
        subtitle.setText("Encrypt / Decrypt with fixed internal key");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.parseColor("#666666"));
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subtitleParams.setMargins(0, dp(4), 0, dp(18));
        root.addView(subtitle, subtitleParams);

        TextView inputLabel = new TextView(this);
        inputLabel.setText("Input Text");
        inputLabel.setTextSize(16);
        inputLabel.setTypeface(Typeface.DEFAULT_BOLD);
        inputLabel.setTextColor(Color.parseColor("#333333"));
        root.addView(inputLabel);

        inputText = new EditText(this);
        inputText.setHint("متن را اینجا وارد کن...");
        inputText.setMinLines(5);
        inputText.setGravity(Gravity.TOP | Gravity.START);
        inputText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        inputText.setBackgroundColor(Color.WHITE);
        inputText.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        );
        inputParams.setMargins(0, dp(8), 0, dp(14));
        root.addView(inputText, inputParams);

        LinearLayout buttonsLayout = new LinearLayout(this);
        buttonsLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonsLayout.setGravity(Gravity.CENTER);

        Button encryptButton = new Button(this);
        encryptButton.setText("Encrypt");
        LinearLayout.LayoutParams btnParams1 = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        btnParams1.setMargins(0, 0, dp(6), 0);
        buttonsLayout.addView(encryptButton, btnParams1);

        Button decryptButton = new Button(this);
        decryptButton.setText("Decrypt");
        LinearLayout.LayoutParams btnParams2 = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        btnParams2.setMargins(dp(6), 0, 0, 0);
        buttonsLayout.addView(decryptButton, btnParams2);

        root.addView(buttonsLayout);

        TextView outputLabel = new TextView(this);
        outputLabel.setText("Output");
        outputLabel.setTextSize(16);
        outputLabel.setTypeface(Typeface.DEFAULT_BOLD);
        outputLabel.setTextColor(Color.parseColor("#333333"));
        LinearLayout.LayoutParams outputLabelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        outputLabelParams.setMargins(0, dp(14), 0, 0);
        root.addView(outputLabel, outputLabelParams);

        outputText = new EditText(this);
        outputText.setHint("خروجی اینجا نمایش داده می‌شود...");
        outputText.setMinLines(5);
        outputText.setGravity(Gravity.TOP | Gravity.START);
        outputText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        outputText.setBackgroundColor(Color.WHITE);
        outputText.setPadding(dp(10), dp(10), dp(10), dp(10));
        outputText.setTextIsSelectable(true);
        LinearLayout.LayoutParams outputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
        );
        outputParams.setMargins(0, dp(8), 0, dp(14));
        root.addView(outputText, outputParams);

        Button copyButton = new Button(this);
        copyButton.setText("Copy Output");
        root.addView(copyButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        setContentView(root);

        encryptButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                encryptInput();
            }
        });

        decryptButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                decryptInput();
            }
        });

        copyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyOutput();
            }
        });
    }

    private void encryptInput() {
        String plainText = inputText.getText().toString();

        if (plainText.isEmpty()) {
            showToast("متن ورودی خالی است");
            return;
        }

        try {
            String encrypted = encryptText(plainText);
            outputText.setText(encrypted);
            showToast("Encrypt انجام شد");
        } catch (Exception e) {
            outputText.setText("");
            showToast("خطا در Encrypt");
        }
    }

    private void decryptInput() {
        String encryptedText = inputText.getText().toString().trim();

        if (encryptedText.isEmpty()) {
            showToast("متن ورودی خالی است");
            return;
        }

        try {
            String decrypted = decryptText(encryptedText);
            outputText.setText(decrypted);
            showToast("Decrypt انجام شد");
        } catch (Exception e) {
            outputText.setText("");
            showToast("متن واردشده معتبر نیست یا قابل Decrypt نیست");
        }
    }

    private String encryptText(String plainText) {
        byte[] inputBytes = plainText.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = FIXED_KEY.getBytes(StandardCharsets.UTF_8);

        byte[] encryptedBytes = xorBytes(inputBytes, keyBytes);

        return Base64.encodeToString(encryptedBytes, Base64.NO_WRAP);
    }

    private String decryptText(String base64Text) {
        byte[] encryptedBytes = Base64.decode(base64Text, Base64.NO_WRAP);
        byte[] keyBytes = FIXED_KEY.getBytes(StandardCharsets.UTF_8);

        byte[] decryptedBytes = xorBytes(encryptedBytes, keyBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    private byte[] xorBytes(byte[] inputBytes, byte[] keyBytes) {
        byte[] result = new byte[inputBytes.length];

        for (int i = 0; i < inputBytes.length; i++) {
            result[i] = (byte) (inputBytes[i] ^ keyBytes[i % keyBytes.length]);
        }

        return result;
    }

    private void copyOutput() {
        String text = outputText.getText().toString();

        if (text.isEmpty()) {
            showToast("خروجی خالی است");
            return;
        }

        ClipboardManager clipboardManager =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clipData = ClipData.newPlainText("Crypto Output", text);

        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(clipData);
            showToast("خروجی کپی شد");
        } else {
            showToast("خطا در کپی کردن");
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
