package com.example.todolist_for_frida;

import android.util.Log;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import okhttp3.CertificatePinner;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class TLSPinnerSender {

    private static final String TAG = "TLSPinnerSender";

    private final OkHttpClient client;
    private final CertificatePinner certificatePinner;
    private final OkHttpClient enhancedClient;

    public TLSPinnerSender() {
        client = new OkHttpClient();

        certificatePinner = new CertificatePinner.Builder()
                .add("dreamhack.io", "sha256/QnvZVPjqAxkt5Rnr/bI96PF6dFJal/p6sGBUprcSynQ=")
                .build();

        enhancedClient = new OkHttpClient.Builder()
                .certificatePinner(certificatePinner)
                .build();
    }

    public String run(String url) {
        return send(client, url, "TLS Pinner Thread - 1", "Basic TLS request failed");
    }

    public String enhancedRun(String url) {
        return send(enhancedClient, url, "TLS Pinner Thread - 2", "Enhanced TLS request failed");
    }

    private String send(
        OkHttpClient httpClient,
        String url,
        String threadName,
        String errorMessage
    ) {
        final CountDownLatch latch = new CountDownLatch(1);
        final String[] retValue = new String[1];

        Thread t = new Thread(threadName) {
            public synchronized void run() {
                retValue[0] = null;
                Request request = new Request.Builder()
                        .url(url)
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    Log.i(TAG, threadName + " received HTTP " + response.code());
                    retValue[0] = Objects.requireNonNull(response.body()).string();
                } catch (Exception e) {
                    Log.e(TAG, errorMessage, e);
                } finally {
                    latch.countDown();
                }
            }
        };

        t.start();

        try {
            latch.await();
        } catch (InterruptedException ignore) {
        }

        return retValue[0];
    }
}