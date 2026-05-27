package com.example.todolist_for_frida;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public class DebuggingDetector {

    private final Context mContext;

    public DebuggingDetector(Context context) {
        mContext = context;
    }

    public Boolean checkProcStatus() {
        File f = new File("/proc/self/status");

        try {
            FileInputStream fio = new FileInputStream(f);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(fio))) {
                String line;

                while ((line = br.readLine()) != null) {
                    if (line.contains("TracerPid:")) {
                        return Integer.parseInt(line.substring(11).trim()) != 0;
                    }
                }
            } catch (IOException ignore) {
            }
        } catch (FileNotFoundException ignore) {
        }

        return false;
    }

    public boolean checkPath() {
        String dirName = "/data/local/tmp";

        try {
            AtomicBoolean found = new AtomicBoolean(false);
            Files.list(new File(dirName).toPath())
                    .limit(200)
                    .forEach(path -> {
                        if (path.toString().toLowerCase(Locale.ROOT).contains("gdb")) {
                            found.set(true);
                        }
                    });

            if (found.get()) {
                return true;
            }
        } catch (IOException ignore) {
        }

        return false;
    }

    public boolean checkProp() {
        String propertyValue = Utils.getProp(mContext, "ro.debuggable");
        return propertyValue != null && propertyValue.equals("1");
    }
}
