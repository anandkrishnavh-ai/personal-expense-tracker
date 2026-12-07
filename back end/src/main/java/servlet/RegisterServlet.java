package servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import exception.InvalidUserException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RegularUser;
import model.User;
import repository.UserRepository;
import service.PasswordUtil;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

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

            String hashedPassword = PasswordUtil.hashPassword(password);
            User newUser = new RegularUser(username, hashedPassword);
            newUser.register();

            UserRepository userRepository = (UserRepository)
                    getServletContext().getAttribute(AppContext.USER_REPOSITORY);

            if (userRepository.findByUsername(username).isPresent()) {
                throw new InvalidUserException("Username already exists");
            }

            userRepository.save(newUser);

            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", true)
                    .put("message", "Account created"));

        } catch (InvalidUserException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", false)
                    .put("message", e.getMessage()));

        } catch (Exception e) {
            getServletContext().log("Registration error", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(response.getWriter(), mapper.createObjectNode()
                    .put("success", false)
                    .put("message", "Unable to create account"));
        }
    }
}
