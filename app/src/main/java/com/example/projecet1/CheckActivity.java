package com.example.projecet1;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.Nullable;

public class CheckActivity extends AppCompatActivity {

    private CheckBox checkbox;
    private Button btnShow;
    private TextView txtStatus;

    private BroadcastReceiver connectivityReceiver;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check);

        checkbox = findViewById(R.id.checkbox_mode);
        btnShow = findViewById(R.id.btnShow);
        txtStatus = findViewById(R.id.txtStatus);

        btnShow.setOnClickListener(v -> {

            boolean wifi = false;
            boolean mobile = false;

            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
                if (nc != null) {
                    wifi = nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
                    mobile = nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
                }
            } else {
                wifi = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI).isConnected();
                mobile = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).isConnected();
            }

            String status = "Wi-Fi: " + (wifi ? "Connected" : "Disconnected") +
                    "\nMobile Data: " + (mobile ? "Connected" : "Disconnected");

            if (checkbox.isChecked()) {
                new AlertDialog.Builder(CheckActivity.this)
                        .setTitle("Internet Status")
                        .setMessage(status)
                        .setPositiveButton("OK", null)
                        .show();
            } else {
                txtStatus.setText(status);
            }
        });

        checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                unregisterReceiverSafe();
                txtStatus.setText("Press button to show status in dialog.");
            } else {
                registerConnectivityReceiver();
            }
        });

        if (!checkbox.isChecked()) {
            registerConnectivityReceiver();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiverSafe();
    }

    private void registerConnectivityReceiver() {
        if (connectivityReceiver != null) return;

        connectivityReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {

                boolean wifi = false;
                boolean mobile = false;

                ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
                    if (nc != null) {
                        wifi = nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
                        mobile = nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
                    }
                } else {
                    wifi = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI).isConnected();
                    mobile = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).isConnected();
                }

                txtStatus.setText("Wi-Fi: " + (wifi ? "Connected" : "Disconnected") +
                        "\nMobile Data: " + (mobile ? "Connected" : "Disconnected"));
            }
        };

        registerReceiver(connectivityReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    private void unregisterReceiverSafe() {
        if (connectivityReceiver != null) {
            unregisterReceiver(connectivityReceiver);
            connectivityReceiver = null;
        }
    }
}
