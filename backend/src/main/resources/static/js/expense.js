
document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    const headers = {
        "Content-Type": "application/json",
        "Authorization": "Bearer " + token
    };

    let allExpenses = [];

    let monthlyBudget = 0;
    let remainingBudget = 0;
    let totalSpent = 0;

    const monthNames = [
        "JANUARY", "FEBRUARY", "MARCH",
        "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER",
        "OCTOBER", "NOVEMBER", "DECEMBER"
    ];

    // FORMAT AMOUNT
    function formatAmount(amount) {

        return "₹" + Number(amount || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

    }

    // LOAD CATEGORIES
    async function loadCategories() {

        try {

            let response = await fetch("http://localhost:8080/api/categories", {
                method: "GET",
                headers: headers
            });

            if (!response.ok) {
                throw new Error("Unable to load categories");
            }

            let categories = await response.json();

            const defaultCategories = [
                "Food",
                "Transport",
                "Shopping",
                "Entertainment",
                "Medical",
                "Education",
                "Bills",
                "Travel",
                "Others"
            ];

            const existingNames = categories.map(category =>
                category.name.toLowerCase()
            );

            for (const name of defaultCategories) {

                if (!existingNames.includes(name.toLowerCase())) {

                    await fetch("http://localhost:8080/api/categories", {
                        method: "POST",
                        headers: headers,
                        body: JSON.stringify({
                            name: name
                        })
                    });

                }

            }

            response = await fetch("http://localhost:8080/api/categories", {
                method: "GET",
                headers: headers
            });

            if (!response.ok) {
                throw new Error("Unable to reload categories");
            }

            categories = await response.json();

            const categorySelect = document.getElementById("categoryId");

            categorySelect.innerHTML =
                '<option value="">Select Category</option>';

            categories.forEach(category => {

                const option = document.createElement("option");

                option.value = category.id;
                option.textContent = category.name;

                categorySelect.appendChild(option);

            });

        } catch (error) {

            console.error("Category Error:", error);

        }

    }

    // LOAD EXPENSES
    async function loadExpenses() {

        try {

            const response = await fetch(
                "http://localhost:8080/api/expenses",
                {
                    method: "GET",
                    headers: headers
                }
            );

            if (!response.ok) {
                throw new Error("Unable to load expenses");
            }

            const expenses = await response.json();

            // Store all expense records for PDF download
            allExpenses = expenses;

            const expenseList = document.getElementById("expenseList");

            expenseList.innerHTML = "";

            // Sort latest expenses first
            expenses.sort((a, b) =>
                new Date(b.expenseDate) - new Date(a.expenseDate)
            );

            if (expenses.length === 0) {

                expenseList.innerHTML = `
                    <tr>
                        <td colspan="4" style="text-align:center;">
                            No expenses found
                        </td>
                    </tr>
                `;

                return;
            }

            let currentDate = "";

            expenses.forEach(expense => {

                const date = expense.expenseDate;

                if (date !== currentDate) {

                    currentDate = date;

                    const dateRow = document.createElement("tr");

                    dateRow.className = "expense-date-heading";

                    const dateCell = document.createElement("td");

                    dateCell.colSpan = 4;

                    const formattedDate = new Date(date + "T00:00:00")
                        .toLocaleDateString("en-IN");

                    dateCell.textContent = formattedDate;

                    dateRow.appendChild(dateCell);

                    expenseList.appendChild(dateRow);

                }

                const row = document.createElement("tr");

                row.innerHTML = `
                    <td>${formatAmount(expense.amount)}</td>

                    <td>${expense.description || "-"}</td>

                    <td>${expense.category || "-"}</td>

                    <td>
                        <button onclick="deleteExpense(${expense.id})">
                            Delete
                        </button>
                    </td>
                `;

                expenseList.appendChild(row);

            });

        } catch (error) {

            console.error("Expense Error:", error);

        }

    }

    // LOAD MONTHLY BUDGET
    async function loadMonthlyBudget() {

        try {

            const response = await fetch(
                "http://localhost:8080/api/budgets",
                {
                    method: "GET",
                    headers: headers
                }
            );

            if (!response.ok) {
                throw new Error("Unable to load budget");
            }

            const budgets = await response.json();

            const currentMonth = monthNames[new Date().getMonth()];

            const currentYear = new Date().getFullYear();

            const currentBudget = budgets.find(budget => {

                const budgetMonth = String(budget.month).toUpperCase();

                return (
                    (budgetMonth === currentMonth ||
                        Number(budgetMonth) === new Date().getMonth() + 1) &&
                    Number(budget.year) === currentYear
                );

            });

            if (currentBudget) {

                monthlyBudget = Number(currentBudget.amount);

            } else {

                monthlyBudget = 0;

            }

            totalSpent = allExpenses.reduce((sum, expense) => {

                const expenseDate = new Date(
                    expense.expenseDate + "T00:00:00"
                );

                if (
                    expenseDate.getMonth() === new Date().getMonth() &&
                    expenseDate.getFullYear() === currentYear
                ) {

                    return sum + Number(expense.amount || 0);

                }

                return sum;

            }, 0);

            remainingBudget = monthlyBudget - totalSpent;

            document.getElementById("monthlyBudget").textContent =
                formatAmount(monthlyBudget);

            document.getElementById("remainingBudget").textContent =
                formatAmount(remainingBudget);

            document.getElementById("totalSpent").textContent =
                formatAmount(totalSpent);

            let percentage = 0;

            if (monthlyBudget > 0) {

                percentage = (totalSpent / monthlyBudget) * 100;

            }

            document.getElementById("spendingProgressBar").style.width =
                Math.min(percentage, 100) + "%";

            document.getElementById("spendingPercentage").textContent =
                percentage.toFixed(1) + "% used";

            const budgetMessage =
                document.getElementById("budgetMessage");

            if (monthlyBudget === 0) {

                budgetMessage.textContent =
                    "No monthly budget set for this month.";

            } else if (remainingBudget < 0) {

                budgetMessage.textContent =
                    "Warning! You have exceeded your monthly budget.";

                budgetMessage.style.color = "#dc2626";

            } else if (percentage >= 80) {

                budgetMessage.textContent =
                    "Warning! You are close to your monthly budget limit.";

                budgetMessage.style.color = "#d97706";

            } else {

                budgetMessage.textContent =
                    "You are within your monthly budget.";

                budgetMessage.style.color = "#0d9b70";

            }

        } catch (error) {

            console.error("Budget Error:", error);

        }

    }

    // ADD EXPENSE
    document.getElementById("expenseForm")
        .addEventListener("submit", async function (event) {

            event.preventDefault();

            const expenseData = {

                amount: Number(
                    document.getElementById("amount").value
                ),

                description:
                document.getElementById("description").value,

                categoryId: Number(
                    document.getElementById("categoryId").value
                ),

                expenseDate:
                document.getElementById("expenseDate").value

            };

            try {

                const response = await fetch(
                    "http://localhost:8080/api/expenses",
                    {
                        method: "POST",
                        headers: headers,
                        body: JSON.stringify(expenseData)
                    }
                );

                const message =
                    document.getElementById("expenseMessage");

                if (response.ok) {

                    message.textContent = "Expense added successfully!";

                    message.style.color = "green";

                    document.getElementById("expenseForm").reset();

                    await loadExpenses();

                    await loadMonthlyBudget();

                } else {

                    const errorText = await response.text();

                    message.textContent =
                        errorText || "Failed to add expense.";

                    message.style.color = "red";

                }

            } catch (error) {

                console.error("Add Expense Error:", error);

                document.getElementById("expenseMessage").textContent =
                    "Something went wrong.";

            }

        });

    // DELETE EXPENSE
    window.deleteExpense = async function (id) {

        if (!confirm("Are you sure you want to delete this expense?")) {
            return;
        }

        try {

            const response = await fetch(
                "http://localhost:8080/api/expenses/" + id,
                {
                    method: "DELETE",
                    headers: headers
                }
            );

            if (response.ok) {

                alert("Expense deleted successfully!");

                await loadExpenses();

                await loadMonthlyBudget();

            } else {

                alert("Failed to delete expense.");

            }

        } catch (error) {

            console.error("Delete Expense Error:", error);

            alert("Something went wrong.");

        }

    };

    // DOWNLOAD COMPLETE EXPENSE DETAILS PDF
    document.getElementById("downloadExpensePdfBtn")
        .addEventListener("click", function () {

            if (allExpenses.length === 0) {

                alert("No expense records available to download.");

                return;

            }

            if (!window.jspdf || !window.jspdf.jsPDF) {

                alert("PDF library not loaded. Check your internet connection.");

                return;

            }

            const { jsPDF } = window.jspdf;

            const doc = new jsPDF({
                orientation: "landscape",
                unit: "mm",
                format: "a4"
            });

            // PDF TITLE
            doc.setFontSize(22);

            doc.setFont("helvetica", "bold");

            doc.text("FINORA", 14, 18);

            doc.setFontSize(15);

            doc.text("Complete Expense Details", 14, 28);

            doc.setFontSize(10);

            doc.setFont("helvetica", "normal");

            doc.text(
                "Generated Date: " +
                new Date().toLocaleDateString("en-IN"),
                14,
                36
            );

            doc.text(
                "Total Records: " + allExpenses.length,
                14,
                42
            );

            // PREPARE ALL EXPENSE DATA
            const tableData = allExpenses.map(expense => {

                const formattedDate = expense.expenseDate
                    ? new Date(expense.expenseDate + "T00:00:00")
                        .toLocaleDateString("en-IN")
                    : "-";

                const formattedAmount =
                    "Rs. " +
                    Number(expense.amount || 0).toLocaleString("en-IN", {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2
                    });

                return [

                    expense.id ?? "-",

                    formattedAmount,

                    expense.description || "-",

                    expense.category || "-",

                    formattedDate

                ];

            });

            // CREATE EXPENSE TABLE
            doc.autoTable({

                startY: 48,

                head: [[
                    "Expense ID",
                    "Amount",
                    "Description",
                    "Category",
                    "Expense Date"
                ]],

                body: tableData,

                theme: "grid",

                styles: {
                    font: "helvetica",
                    fontSize: 9,
                    cellPadding: 4,
                    overflow: "linebreak"
                },

                headStyles: {
                    fillColor: [13, 155, 112],
                    textColor: 255,
                    fontStyle: "bold"
                },

                columnStyles: {
                    0: { cellWidth: 25 },
                    1: { cellWidth: 40 },
                    2: { cellWidth: 75 },
                    3: { cellWidth: 55 },
                    4: { cellWidth: 45 }
                },

                margin: {
                    top: 15,
                    right: 14,
                    bottom: 20,
                    left: 14
                },

                didDrawPage: function () {

                    const pageNumber = doc.internal.getNumberOfPages();

                    doc.setFontSize(8);

                    doc.text(
                        "Finora - Expense Report | Page " + pageNumber,
                        14,
                        doc.internal.pageSize.height - 8
                    );

                }

            });

            // CALCULATE TOTAL EXPENSE
            const totalExpense = allExpenses.reduce(
                (sum, expense) =>
                    sum + Number(expense.amount || 0),
                0
            );

            // DISPLAY TOTAL AFTER TABLE
            let finalY = doc.lastAutoTable.finalY + 12;

            if (finalY > doc.internal.pageSize.height - 15) {

                doc.addPage();

                finalY = 20;

            }

            doc.setFontSize(13);

            doc.setFont("helvetica", "bold");

            doc.text(
                "Total Expense: Rs. " +
                totalExpense.toLocaleString("en-IN", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                }),
                14,
                finalY
            );

            // SAVE PDF
            doc.save("Finora-Complete-Expense-Details.pdf");

        });

    // LOGOUT
    document.getElementById("logoutBtn")
        .addEventListener("click", function (event) {

            event.preventDefault();

            localStorage.removeItem("token");

            window.location.href = "login.html";

        });

    // INITIAL LOAD
    async function initializeExpensePage() {

        await loadCategories();

        await loadExpenses();

        await loadMonthlyBudget();

    }

    initializeExpensePage();

});
