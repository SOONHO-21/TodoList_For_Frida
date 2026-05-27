package com.example.todolist_for_frida;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Utils {

    public static String getProp(Context context, String property) {
        try {
            Process process = Runtime.getRuntime().exec("getprop " + property);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String value = reader.readLine();
            reader.close();
            process.destroy();

            return value;
        } catch (Exception ignore) {
            return null;
        }
    }
}
