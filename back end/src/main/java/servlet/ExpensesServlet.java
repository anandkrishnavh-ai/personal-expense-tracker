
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
import model.Expense;
import repository.ExpenseRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/expenses")
public class ExpensesServlet extends HttpServlet {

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

    private ExpenseRepository getRepository() {
        return (ExpenseRepository) getServletContext()
                .getAttribute(AppContext.EXPENSE_REPOSITORY);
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

            List<Expense> expenses = getRepository().findByUserId(userId);

            ArrayNode array = mapper.createArrayNode();

            for (Expense expense : expenses) {
                ObjectNode item = array.addObject();
                item.put("id", expense.getId());
                item.put("title", expense.getTitle());
                item.put("amount", expense.getAmount());
                item.put("category", expense.getCategory());
                item.put("date", expense.getDate());
            }

            ObjectNode result = mapper.createObjectNode();
            result.put("success", true);
            result.set("expenses", array);

            mapper.writeValue(response.getWriter(), result);

        } catch (Exception e) {
            getServletContext().log("Error retrieving expenses", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to retrieve expenses");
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

            String title = body.path("title").asText("").trim();
            String amountText = body.path("amount").asText("").trim();
            String category = body.path("category").asText("Other").trim();
            String date = body.path("date").asText("").trim();

            if (title.isEmpty() || amountText.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Title and amount are required");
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

            String resolvedDate = date.isEmpty()
                    ? LocalDate.now().toString() : date;

            Expense expense = new Expense(
                    userId,
                    title,
                    amount,
                    category.isEmpty() ? "Other" : category,
                    resolvedDate
            );

            getRepository().save(expense);

            sendMessage(response, true, "Expense added");

        } catch (InvalidAmountException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendMessage(response, false, e.getMessage());

        } catch (Exception e) {
            getServletContext().log("Error adding expense", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to add expense");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Integer userId = getUserId(request, response);
            if (userId == null) return;

            JsonNode body = mapper.readTree(request.getInputStream());

            int id = body.path("id").asInt(0);
            String title = body.path("title").asText("").trim();
            String amountText = body.path("amount").asText("").trim();
            String category = body.path("category").asText("Other").trim();
            String date = body.path("date").asText("").trim();

            if (id <= 0 || title.isEmpty() || amountText.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false,
                        "Valid id, title and amount are required");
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

            String resolvedDate = date.isEmpty()
                    ? LocalDate.now().toString() : date;

            Expense expense = new Expense(
                    id,
                    userId,
                    title,
                    amount,
                    category.isEmpty() ? "Other" : category,
                    resolvedDate
            );

            boolean updated = getRepository().update(expense);

            if (!updated) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Expense not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Expense updated");

        } catch (InvalidAmountException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendMessage(response, false, e.getMessage());

        } catch (Exception e) {
            getServletContext().log("Error updating expense", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to update expense");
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
                sendMessage(response, false, "Valid expense id is required");
                return;
            }

            boolean deleted = getRepository()
                    .deleteByIdAndUserId(id, userId);

            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Expense not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Expense deleted");

        } catch (Exception e) {
            getServletContext().log("Error deleting expense", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to delete expense");
        }
    }
}
