
package servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import exception.InvalidAmountException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Income;
import repository.IncomeRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/income")
public class IncomeServlet extends HttpServlet {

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

    private IncomeRepository getRepository() {
        return (IncomeRepository) getServletContext()
                .getAttribute(AppContext.INCOME_REPOSITORY);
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

            List<Income> incomeList = getRepository().findByUserId(userId);
            ArrayNode array = mapper.createArrayNode();

            for (Income income : incomeList) {
                ObjectNode item = array.addObject();
                item.put("id", income.getId());
                item.put("source", income.getSource());
                item.put("amount", income.getAmount());
                item.put("date", income.getDate() != null
                        ? income.getDate().toString() : "");
                item.put("description", income.getDescription() != null
                        ? income.getDescription() : "");
            }

            ObjectNode result = mapper.createObjectNode();
            result.put("success", true);
            result.set("income", array);

            mapper.writeValue(response.getWriter(), result);

        } catch (Exception e) {
            getServletContext().log("Error retrieving income", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to retrieve income");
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

            String source = body.path("source").asText("").trim();
            String amountText = body.path("amount").asText("").trim();
            String dateText = body.path("date").asText("").trim();
            String description = body.path("description").asText("").trim();

            if (source.isEmpty() || amountText.isEmpty() || dateText.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false,
                        "Source, amount and date are required");
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Amount must be a number");
                return;
            }

            LocalDate incomeDate;
            try {
                incomeDate = LocalDate.parse(dateText);
            } catch (DateTimeParseException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Invalid date format");
                return;
            }

            Income income = new Income(
                    userId, source, amount, incomeDate, description
            );

            getRepository().save(income);
            sendMessage(response, true, "Income added");

        } catch (InvalidAmountException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendMessage(response, false, e.getMessage());

        } catch (Exception e) {
            getServletContext().log("Error adding income", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to add income");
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
                sendMessage(response, false, "Valid income id is required");
                return;
            }

            boolean deleted = getRepository()
                    .deleteByIdAndUserId(id, userId);

            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Income not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Income deleted");

        } catch (Exception e) {
            getServletContext().log("Error deleting income", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to delete income");
        }
    }
}

