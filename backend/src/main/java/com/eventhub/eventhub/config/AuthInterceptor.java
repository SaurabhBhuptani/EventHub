package com.eventhub.eventhub.config;

import com.eventhub.eventhub.model.enums.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Session-based authentication and role authorization interceptor.
 * Allows CORS OPTIONS preflight requests immediately and returns JSON 401/403 errors.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_ID = "EVENTHUB_USER_ID";
    public static final String SESSION_USER_ROLE = "EVENTHUB_USER_ROLE";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SESSION_USER_ID) == null) {
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                    "Please log in to access this resource.", request.getRequestURI());
            return false;
        }

        Object roleAttr = session.getAttribute(SESSION_USER_ROLE);
        if (!(roleAttr instanceof Role role)) {
            writeJsonError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                    "Invalid session state. Please log in again.", request.getRequestURI());
            return false;
        }

        String path = request.getRequestURI();
        if ((path.startsWith("/api/attendee") || path.startsWith("/api/bookings")) && role != Role.ATTENDEE) {
            writeJsonError(response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                    "Attendee role is required for this endpoint.", path);
            return false;
        }

        if (path.startsWith("/api/organizer") && role != Role.ORGANIZER) {
            writeJsonError(response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                    "Organizer role is required for this endpoint.", path);
            return false;
        }

        return true;
    }

    private void writeJsonError(HttpServletResponse response,
                                int status,
                                String error,
                                String message,
                                String path) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                LocalDateTime.now(),
                status,
                escapeJson(error),
                escapeJson(message),
                escapeJson(path)
        );
        response.getWriter().write(json);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
