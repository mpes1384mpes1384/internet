package com.example.a4;

import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private CheckBox chkDialog;
    private Button btnCheck;
    private TextView txtStatus;

    private NetworkReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chkDialog = findViewById(R.id.chkDialog);
        btnCheck = findViewById(R.id.btnCheck);
        txtStatus = findViewById(R.id.txtStatus);

        // استفاده از کلاس آنونیموس به جای Lambda
        receiver = new NetworkReceiver(new NetworkReceiver.NetworkListener() {
            @Override
            public void onNetworkChange(boolean isConnected) {
                if (!chkDialog.isChecked()) {
                    txtStatus.setText(isConnected ? "اینترنت وصل است" : "اینترنت قطع است");
                }
            }
        });

        btnCheck.setOnClickListener(v -> {
            if (chkDialog.isChecked()) {
                showNetworkDialog();
            }
        });
    }

    private void showNetworkDialog() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        boolean isConnected = networkInfo != null && networkInfo.isConnected();

        new AlertDialog.Builder(this)
                .setTitle("وضعیت اینترنت")
                .setMessage(isConnected ? "اینترنت وصل است" : "اینترنت قطع است")
                .setPositiveButton("باشه", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(receiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(receiver);
    }
}
