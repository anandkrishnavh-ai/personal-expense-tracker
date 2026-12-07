
package servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Category;
import repository.CategoryRepository;

import java.io.IOException;
import java.util.List;

@WebServlet("/categories")
public class CategoriesServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    private Integer getUserId(HttpServletRequest request,
                              HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendMessage(response, false, "Please log in first");
            return null;
        }

        return (Integer) session.getAttribute("userId");
    }

    private CategoryRepository getRepository() {
        return (CategoryRepository) getServletContext()
                .getAttribute(AppContext.CATEGORY_REPOSITORY);
    }

    private void sendMessage(HttpServletResponse response,
                             boolean success, String message) throws IOException {

        ObjectNode result = mapper.createObjectNode();
        result.put("success", success);
        result.put("message", message);
        mapper.writeValue(response.getWriter(), result);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Integer userId = getUserId(request, response);
            if (userId == null) return;

            List<Category> categories = getRepository().findByUserId(userId);
            ArrayNode array = mapper.createArrayNode();

            for (Category category : categories) {
                ObjectNode item = array.addObject();
                item.put("id", category.getId());
                item.put("name", category.getName());
                item.put("description", category.getDescription() != null
                        ? category.getDescription() : "");
            }

            ObjectNode result = mapper.createObjectNode();
            result.put("success", true);
            result.set("categories", array);

            mapper.writeValue(response.getWriter(), result);

        } catch (Exception e) {
            getServletContext().log("Error retrieving categories", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to retrieve categories");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Integer userId = getUserId(request, response);
            if (userId == null) return;

            JsonNode body = mapper.readTree(request.getInputStream());

            String name = body.path("name").asText("").trim();
            String description = body.path("description").asText("");

            if (name.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Category name is required");
                return;
            }

            Category category = new Category(userId, name, description);
            getRepository().save(category);

            sendMessage(response, true, "Category added");

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendMessage(response, false, e.getMessage());

        } catch (Exception e) {
            getServletContext().log("Error adding category", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to add category");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Integer userId = getUserId(request, response);
            if (userId == null) return;

            String idText = request.getParameter("id");

            int id;
            try {
                id = Integer.parseInt(idText);
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Valid category id is required");
                return;
            }

            boolean deleted = getRepository()
                    .deleteByIdAndUserId(id, userId);

            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Category not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Category deleted");

        } catch (Exception e) {
            getServletContext().log("Error deleting category", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to delete category");
        }
    }
}
