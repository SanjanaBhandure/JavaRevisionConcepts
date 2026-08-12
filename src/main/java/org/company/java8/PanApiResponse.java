package com.los.mvp.pan;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PanApiResponse<T>(String status, String message, int code, T data) {
    public static <T> PanApiResponse<T> success(String message, T data) {
        return new PanApiResponse<>("Success", message, 200, data);
    }
    public static <T> PanApiResponse<T> error(int code, String message, T data) {
        return new PanApiResponse<>("Error", message, code, data);
    }
}
