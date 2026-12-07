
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
import model.Loan;
import repository.LoanRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/loans")
public class LoansServlet extends HttpServlet {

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

    private LoanRepository getRepository() {
        return (LoanRepository) getServletContext()
                .getAttribute(AppContext.LOAN_REPOSITORY);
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

            List<Loan> loans = getRepository().findByUserId(userId);
            ArrayNode array = mapper.createArrayNode();

            for (Loan loan : loans) {
                ObjectNode item = array.addObject();
                item.put("id", loan.getId());
                item.put("type", loan.getLoanType());
                item.put("person", loan.getPerson());
                item.put("amount", loan.getAmount());
                item.put("loanDate", loan.getLoanDate() != null
                        ? loan.getLoanDate().toString() : "");
                item.put("dueDate", loan.getDueDate() != null
                        ? loan.getDueDate().toString() : "");
                item.put("description", loan.getDescription() != null
                        ? loan.getDescription() : "");
                item.put("status", loan.getStatus());
            }

            ObjectNode result = mapper.createObjectNode();
            result.put("success", true);
            result.set("loans", array);

            mapper.writeValue(response.getWriter(), result);

        } catch (Exception e) {
            getServletContext().log("Error retrieving loans", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to retrieve loans");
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

            String loanType = body.path("loanType").asText("").trim();
            String person = body.path("person").asText("").trim();
            String amountText = body.path("amount").asText("").trim();
            String loanDateText = body.path("loanDate").asText("").trim();
            String dueDateText = body.path("dueDate").asText("").trim();
            String description = body.path("description").asText("").trim();

            if (loanType.isEmpty() || person.isEmpty()
                    || amountText.isEmpty() || loanDateText.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false,
                        "Loan type, person, amount and loan date are required");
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

            LocalDate loanDate;
            try {
                loanDate = LocalDate.parse(loanDateText);
            } catch (DateTimeParseException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Invalid loan date format");
                return;
            }

            LocalDate dueDate = null;
            if (!dueDateText.isEmpty()) {
                try {
                    dueDate = LocalDate.parse(dueDateText);
                } catch (DateTimeParseException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendMessage(response, false, "Invalid due date format");
                    return;
                }
            }

            Loan loan = new Loan(
                    userId, loanType, person, amount,
                    loanDate, dueDate, description
            );

            getRepository().save(loan);
            sendMessage(response, true, "Loan added");

        } catch (InvalidAmountException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendMessage(response, false, e.getMessage());

        } catch (Exception e) {
            getServletContext().log("Error adding loan", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to add loan");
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
            String status = body.path("status").asText("").trim();

            if (id <= 0 || status.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false, "Valid id and status are required");
                return;
            }

            if (!status.equals("Pending") && !status.equals("Paid")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                sendMessage(response, false,
                        "Status must be Pending or Paid");
                return;
            }

            boolean updated = getRepository()
                    .updateStatus(id, userId, status);

            if (!updated) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Loan not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Loan status updated");

        } catch (Exception e) {
            getServletContext().log("Error updating loan", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to update loan");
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
                sendMessage(response, false, "Valid loan id is required");
                return;
            }

            boolean deleted = getRepository()
                    .deleteByIdAndUserId(id, userId);

            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendMessage(response, false,
                        "Loan not found or does not belong to this user");
                return;
            }

            sendMessage(response, true, "Loan deleted");

        } catch (Exception e) {
            getServletContext().log("Error deleting loan", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            sendMessage(response, false, "Unable to delete loan");
        }
    }
}
