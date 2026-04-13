package com.elder.health.util;

import lombok.Data;

@Data
public class R<T> {
    private int code;
    private String message;
    private String msg;
    private T data;
    private long timestamp;

    private static <T> void fillMessage(R<T> r, String text) {
        r.message = text;
        r.msg = text;
        r.timestamp = System.currentTimeMillis();
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 200;
        fillMessage(r, "success");
        r.data = data;
        return r;
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> fail(String msg) {
        R<T> r = new R<>();
        r.code = 500;
        fillMessage(r, msg);
        return r;
    }

    public static <T> R<T> fail(int code, String msg) {
        R<T> r = new R<>();
        r.code = code;
        fillMessage(r, msg);
        return r;
    }
}
