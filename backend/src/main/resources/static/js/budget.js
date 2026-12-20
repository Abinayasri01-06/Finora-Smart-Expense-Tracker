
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

    document.getElementById("year").value = new Date().getFullYear();

    // Currency formatting
    function formatAmount(amount) {
        return "₹" + Number(amount || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    // Update Budget Overview Cards
    function updateBudgetOverview(budgets) {

        const currentDate = new Date();

        const currentMonth = currentDate.toLocaleString("en-US", {
            month: "long"
        }).toUpperCase();

        const currentYear = currentDate.getFullYear();

        // Find current month's budget
        const currentBudget = budgets.find(budget =>
            budget.month === currentMonth &&
            Number(budget.year) === currentYear
        );

        let totalBudget = 0;
        let totalSpent = 0;
        let remainingBudget = 0;

        if (currentBudget) {

            totalBudget = Number(currentBudget.amount || 0);

            totalSpent = Number(currentBudget.totalExpense || 0);

            remainingBudget = currentBudget.remainingBudget != null
                ? Number(currentBudget.remainingBudget)
                : totalBudget - totalSpent;
        }

        // Update summary cards
        document.getElementById("totalBudget").textContent =
            formatAmount(totalBudget);

        document.getElementById("totalSpent").textContent =
            formatAmount(totalSpent);

        document.getElementById("remainingBudget").textContent =
            formatAmount(remainingBudget);

        document.getElementById("budgetMonth").textContent =
            currentDate.toLocaleString("en-US", {
                month: "long",
                year: "numeric"
            });

        // Update progress bar
        const percentage = totalBudget > 0
            ? (totalSpent / totalBudget) * 100
            : 0;

        const progressBar = document.getElementById("budgetProgressBar");

        progressBar.style.width = Math.min(percentage, 100) + "%";

        // Change color when overspending
        if (percentage > 100) {
            progressBar.style.background = "#ef4444";
        } else if (percentage >= 80) {
            progressBar.style.background = "#f59e0b";
        } else {
            progressBar.style.background = "#3b82f6";
        }

        document.getElementById("budgetPercentage").textContent =
            percentage.toFixed(1) + "% Used";

        document.getElementById("spentAmount").textContent =
            formatAmount(totalSpent) + " spent";

        document.getElementById("remainingAmount").textContent =
            formatAmount(remainingBudget) + " remaining";
    }


    // Load Budget List
    async function loadBudgets() {

        const response = await fetch("/api/budgets", {
            headers
        });

        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem("token");
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load budgets");
        }

        const budgets = await response.json();

        const tbody = document.getElementById("budgetList");

        tbody.innerHTML = "";

        // Update overview cards
        updateBudgetOverview(budgets);

        // Display budget records
        budgets.forEach(budget => {

            const row = document.createElement("tr");

            [
                formatAmount(budget.amount),
                budget.month,
                budget.year,
                formatAmount(budget.totalExpense),
                formatAmount(budget.remainingBudget),
                budget.overspending ? "Overspending" : "Within Budget"
            ].forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value;

                row.appendChild(cell);

            });

            // Delete button
            const action = document.createElement("td");

            const button = document.createElement("button");

            button.textContent = "Delete";

            button.addEventListener("click", () =>
                deleteBudget(budget.id)
            );

            action.appendChild(button);

            row.appendChild(action);

            tbody.appendChild(row);

        });
    }


    // Delete Budget
    async function deleteBudget(id) {

        if (!confirm("Delete this budget?")) return;

        try {

            const response = await fetch("/api/budgets/" + id, {
                method: "DELETE",
                headers
            });

            if (response.status === 401 || response.status === 403) {
                localStorage.removeItem("token");
                window.location.href = "login.html";
                return;
            }

            if (response.ok) {

                await loadBudgets();

            } else {

                alert("Unable to delete budget.");

            }

        } catch (error) {

            alert("Unable to connect to server.");

            console.error(error);

        }
    }


    // Add Budget
    document.getElementById("budgetForm").addEventListener("submit", async function (event) {

        event.preventDefault();

        const budget = {
            amount: Number(document.getElementById("amount").value),
            month: document.getElementById("month").value,
            year: Number(document.getElementById("year").value)
        };

        const message = document.getElementById("budgetMessage");

        try {

            const response = await fetch("/api/budgets", {
                method: "POST",
                headers,
                body: JSON.stringify(budget)
            });

            if (response.status === 401 || response.status === 403) {
                localStorage.removeItem("token");
                window.location.href = "login.html";
                return;
            }

            if (response.ok) {

                message.style.color = "green";

                message.textContent = "Budget saved successfully!";

                this.reset();

                document.getElementById("year").value =
                    new Date().getFullYear();

                await loadBudgets();

            } else {

                message.style.color = "red";

                message.textContent =
                    "Failed to save budget. Check the entered details.";

            }

        } catch (error) {

            message.style.color = "red";

            message.textContent = "Unable to connect to server.";

            console.error(error);

        }

    });


    // Logout
    document.getElementById("logoutBtn").addEventListener("click", function () {

        localStorage.removeItem("token");

        window.location.href = "login.html";

    });


    // Initial loading
    loadBudgets().catch(console.error);

});
