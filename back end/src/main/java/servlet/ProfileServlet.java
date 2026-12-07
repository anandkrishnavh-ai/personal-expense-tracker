package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import repository.UserRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private UserRepository getUserRepository() {
        return (UserRepository) getServletContext()
                .getAttribute(AppContext.USER_REPOSITORY);
    }

    private Integer getLoggedInUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object userId = session.getAttribute("userId");

        return userId instanceof Integer ? (Integer) userId : null;
    }

    private void sendJson(HttpServletResponse response,
                          int status,
                          Map<String, Object> data) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), data);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        Integer userId = getLoggedInUserId(request);

        if (userId == null) {
            sendJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "message", "Please log in."));
            return;
        }

        try {
            Optional<User> optionalUser = getUserRepository().findById(userId);

            if (optionalUser.isEmpty()) {
                sendJson(response, HttpServletResponse.SC_NOT_FOUND,
                        Map.of("success", false, "message", "User not found."));
                return;
            }

            User user = optionalUser.get();

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("username", user.getUsername());
            result.put("salary", user.getSalary());
            result.put("budget", user.getBudget());

            sendJson(response, HttpServletResponse.SC_OK, result);

        } catch (Exception e) {
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("success", false, "message", "Unable to load profile."));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        Integer userId = getLoggedInUserId(request);

        if (userId == null) {
            sendJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "message", "Please log in."));
            return;
        }

        try {
            Map<String, Object> data = objectMapper.readValue(
                    request.getInputStream(),
                    Map.class
            );

            double salary = Double.parseDouble(String.valueOf(data.get("salary")));
            double budget = Double.parseDouble(String.valueOf(data.get("budget")));

            if (!Double.isFinite(salary) || !Double.isFinite(budget)
                    || salary < 0 || budget < 0) {
                sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        Map.of("success", false,
                                "message", "Salary and budget must be valid non-negative numbers."));
                return;
            }

            boolean updated = getUserRepository()
                    .updateProfileById(userId, salary, budget);

            if (!updated) {
                sendJson(response, HttpServletResponse.SC_NOT_FOUND,
                        Map.of("success", false, "message", "User not found."));
                return;
            }

            sendJson(response, HttpServletResponse.SC_OK,
                    Map.of("success", true, "message", "Profile updated."));

        } catch (IllegalArgumentException e) {
            sendJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("success", false, "message", "Invalid salary or budget."));
        } catch (Exception e) {
            sendJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("success", false, "message", "Unable to update profile."));
        }
    }
}
