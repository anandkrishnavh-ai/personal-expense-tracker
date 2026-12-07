package servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import exception.AuthenticationException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import repository.UserRepository;
import service.PasswordUtil;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            JsonNode body = mapper.readTree(request.getInputStream());

            String username = body.has("username")
                    ? body.get("username").asText().trim() : "";

            String password = body.has("password")
                    ? body.get("password").asText() : "";

            if (username.isEmpty() || password.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                        .put("success", false)
                        .put("message", "Username and password are required"));
                return;
            }

            UserRepository userRepository = (UserRepository)
                    getServletContext().getAttribute(AppContext.USER_REPOSITORY);

            Optional<User> userOpt = userRepository.findByUsername(username);

            if (userOpt.isEmpty()) {
                throw new AuthenticationException("Invalid username or password");
            }

            User user = userOpt.get();
            String storedPassword = user.getPassword();

            if (PasswordUtil.isHashed(storedPassword)) {
                if (!PasswordUtil.verifyPassword(password, storedPassword)) {
                    throw new AuthenticationException("Invalid username or password");
                }
            } else {
                if (!password.equals(storedPassword)) {
                    throw new AuthenticationException("Invalid username or password");
                }

                user.setPassword(PasswordUtil.hashPassword(password));
                userRepository.save(user);
            }

            user.setLoggedIn(true);

            HttpSession session = request.getSession(true);
request.changeSessionId();

session.setAttribute("userId", user.getId());
session.setAttribute("username", user.getUsername());
session.setAttribute("role", user.getRole());

session.setMaxInactiveInterval(30 * 60);
            
            

            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", true)
                    .put("message", "Login successful"));

        } catch (AuthenticationException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", false)
                    .put("message", "Invalid username or password"));

        } catch (Exception e) {
            getServletContext().log("Login error", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", false)
                    .put("message", "Unable to process login"));
        }
    }
}
