package com.ray.consentra;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class WalletConnectActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        connectWallet();
    }

    private void connectWallet() {

        String walletConnectUri = "wc:your-session@2?relay-protocol=irn";

        String metamaskUrl =
                "https://metamask.app.link/wc?uri=" + Uri.encode(walletConnectUri);

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(metamaskUrl));

        startActivity(intent);
    }
}