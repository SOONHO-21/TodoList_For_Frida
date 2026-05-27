package com.example.todolist_for_frida;

import android.content.Context;

import java.io.File;

public class EmulatorDetector {

    private final Context mContext;

    public EmulatorDetector(Context context) {
        mContext = context;
    }

    public boolean checkFiles() {
        return checkFiles(Constants.knownGenyFiles)
                || checkFiles(Constants.knownAndyFiles)
                || checkFiles(Constants.knownNoxFiles)
                || checkFiles(Constants.knownQemuPipes)
                || checkFiles(Constants.knownX86Files);
    }

    private boolean checkFiles(String[] files) {
        for (String file : files) {
            File f = new File(file);

            if (f.exists()) {
                return true;
            }
        }

        return false;
    }

    public boolean checkProperties() {
        for (String propertyName : Constants.knownEmulatorProperties.keySet()) {
            String propertyValue = Utils.getProp(mContext, propertyName);
            String propertySeek = Constants.knownEmulatorProperties.get(propertyName);

            if ("".equals(propertySeek) && propertyValue != null && !"".equals(propertyValue)) {
                return true;
            }

            if (!"".equals(propertySeek)
                    && propertySeek != null
                    && propertyValue != null
                    && propertyValue.contains(propertySeek)) {
                return true;
            }
        }

        return false;
    }

    public boolean isEmulator() {
        // 파일만 검사
//        return checkFiles() || checkProperties();
        // 속성만 검사
//        return checkProperties();
        // 파일 & 속성 검사
        return checkFiles() || checkProperties();
    }
}
