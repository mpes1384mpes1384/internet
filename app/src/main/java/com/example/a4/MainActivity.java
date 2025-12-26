package com.example.a4;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private CheckBox chkDialog;
    private Button btnCheck;
    private TextView txtStatus;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chkDialog = findViewById(R.id.chkDialog);
        btnCheck = findViewById(R.id.btnCheck);
        txtStatus = findViewById(R.id.txtStatus);

        connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        btnCheck.setOnClickListener(v -> {
            if (chkDialog.isChecked()) {
                showNetworkDialog();
            }
        });

        startRealtimeNetworkMonitor();
    }

    private void showNetworkDialog() {
        boolean isConnected = isInternetConnected();
        new AlertDialog.Builder(this)
                .setTitle("وضعیت اینترنت")
                .setMessage(isConnected ? "اینترنت وصل است" : "اینترنت قطع است")
                .setPositiveButton("باشه", null)
                .show();
    }

    private boolean isInternetConnected() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connectivityManager.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities caps =
                    connectivityManager.getNetworkCapabilities(network);
            return caps != null &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }
        return false;
    }

    private void startRealtimeNetworkMonitor() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

            networkCallback = new ConnectivityManager.NetworkCallback() {

                @Override
                public void onAvailable(Network network) {
                    runOnUiThread(() -> {
                        if (!chkDialog.isChecked()) {
                            txtStatus.setText("اینترنت وصل است");
                        }
                    });
                }

                @Override
                public void onLost(Network network) {
                    runOnUiThread(() -> {
                        if (!chkDialog.isChecked()) {
                            txtStatus.setText("اینترنت قطع است");
                        }
                    });
                }
            };

            connectivityManager.registerDefaultNetworkCallback(networkCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP &&
                networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }
}
