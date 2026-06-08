package com.cricket.scorer.network;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import retrofit2.Response;

public class NetworkErrorHandler {
    private static final String TAG = "NetworkError";

    public static void handleApiError(Context context, Response<?> response) {
        if (response == null) {
            showError(context, "Network error: No response from server");
            return;
        }

        int code = response.code();
        String errorMessage;

        switch (code) {
            case 400:
                errorMessage = "Bad request. Check your input";
                break;
            case 401:
                errorMessage = "Unauthorized. Please login again";
                break;
            case 403:
                errorMessage = "Forbidden. You don't have permission";
                break;
            case 404:
                errorMessage = "Resource not found";
                break;
            case 409:
                errorMessage = "Conflict. Resource already exists";
                break;
            case 500:
                errorMessage = "Server error. Try again later";
                break;
            case 503:
                errorMessage = "Service unavailable. Try again later";
                break;
            default:
                errorMessage = "Error " + code + ". Please try again";
        }

        Log.e(TAG, "API Error: " + code + " - " + response.message());
        showError(context, errorMessage);
    }

    public static void handleNetworkError(Context context, Throwable throwable) {
        String errorMessage;

        if (throwable instanceof java.net.UnknownHostException) {
            errorMessage = "No internet connection. Please check your network";
        } else if (throwable instanceof java.net.ConnectException) {
            errorMessage = "Unable to connect to server";
        } else if (throwable instanceof java.net.SocketTimeoutException) {
            errorMessage = "Connection timeout. Try again";
        } else {
            errorMessage = throwable.getLocalizedMessage() != null
                    ? throwable.getLocalizedMessage()
                    : "Unknown error occurred";
        }

        Log.e(TAG, "Network Error: " + errorMessage, throwable);
        showError(context, errorMessage);
    }

    private static void showError(Context context, String message) {
        if (context != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    public static String getErrorMessage(Throwable throwable) {
        if (throwable instanceof java.net.UnknownHostException) {
            return "No internet connection";
        } else if (throwable instanceof java.net.SocketTimeoutException) {
            return "Request timeout";
        }
        return throwable.getLocalizedMessage() != null
                ? throwable.getLocalizedMessage()
                : "Unknown error";
    }
}
