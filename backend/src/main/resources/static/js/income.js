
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

    // Store all income records for PDF download
    let allIncomes = [];

    function formatAmount(amount) {
        return "₹" + Number(amount || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    function formatDate(date) {

        if (!date) return "Unknown Date";

        const parts = date.split("-");

        if (parts.length !== 3) return date;

        const formatted = new Date(
            Number(parts[0]),
            Number(parts[1]) - 1,
            Number(parts[2])
        );

        return formatted.toLocaleDateString("en-GB", {
            day: "numeric",
            month: "long",
            year: "numeric"
        });
    }

    // Load only INCOME type categories
    async function loadIncomeCategories() {

        const response = await fetch("/api/categories", { headers });

        if (response.status === 401 || response.status === 403) {
            alert("Categories API Error: " + response.status);
            return;
        }

        if (!response.ok) {
            throw new Error(
                "Unable to load income categories. Status: " + response.status
            );
        }

        const categories = await response.json();

        const categorySelect = document.getElementById("categoryId");

        categorySelect.innerHTML = `
            <option value="">Select Income Category</option>
        `;

        categories
            .filter(category =>
                String(category.type || "").toUpperCase() === "INCOME"
            )
            .forEach(category => {

                const option = document.createElement("option");

                option.value = category.id;
                option.textContent = category.name;

                categorySelect.appendChild(option);

            });
    }

    function updateIncomeSummary(incomes) {

        const now = new Date();

        const currentMonth = now.getMonth() + 1;
        const currentYear = now.getFullYear();

        let totalIncome = 0;
        let thisMonthIncome = 0;

        incomes.forEach(income => {

            const amount = Number(income.amount) || 0;

            totalIncome += amount;

            if (income.incomeDate) {

                const parts = income.incomeDate.split("-");

                const year = Number(parts[0]);
                const month = Number(parts[1]);

                if (year === currentYear && month === currentMonth) {
                    thisMonthIncome += amount;
                }
            }

        });

        document.getElementById("totalIncome").textContent =
            formatAmount(totalIncome);

        document.getElementById("thisMonthIncome").textContent =
            formatAmount(thisMonthIncome);

        document.getElementById("incomeTransactions").textContent =
            incomes.length;
    }

    async function loadIncome() {

        const response = await fetch("/api/incomes", { headers });

        if (response.status === 401 || response.status === 403) {
            alert("Income API Error: " + response.status);
            return;
        }

        if (!response.ok) {
            throw new Error(
                "Unable to load income. Status: " + response.status
            );
        }

        const incomes = await response.json();

        // Save all income records
        allIncomes = [...incomes];

        const tbody = document.getElementById("incomeList");

        tbody.innerHTML = "";

        // Update summary cards
        updateIncomeSummary(allIncomes);

        // Latest date first
        const sortedIncomes = [...allIncomes].sort((a, b) =>
            (b.incomeDate || "").localeCompare(a.incomeDate || "")
        );

        let currentDate = "";

        sortedIncomes.forEach(income => {

            const incomeDate = income.incomeDate || "Unknown Date";

            // Date heading
            if (incomeDate !== currentDate) {

                const dateRow = document.createElement("tr");

                const dateCell = document.createElement("td");

                dateCell.colSpan = 5;

                dateCell.textContent = formatDate(incomeDate);

                dateCell.style.fontWeight = "bold";
                dateCell.style.backgroundColor = "#e8eef7";
                dateCell.style.padding = "12px";

                dateRow.appendChild(dateCell);

                tbody.appendChild(dateRow);

                currentDate = incomeDate;
            }

            const row = document.createElement("tr");

            [
                formatAmount(income.amount),
                income.source || "-",
                income.categoryName || "-",
                income.description || "-"
            ].forEach(value => {

                const cell = document.createElement("td");

                cell.textContent = value;

                row.appendChild(cell);

            });

            const action = document.createElement("td");

            const button = document.createElement("button");

            button.textContent = "Delete";

            button.addEventListener("click", () =>
                deleteIncome(income.id)
            );

            action.appendChild(button);

            row.appendChild(action);

            tbody.appendChild(row);

        });

    }

    // Delete Income
    async function deleteIncome(id) {

        if (!confirm("Delete this income?")) return;

        const response = await fetch("/api/incomes/" + id, {
            method: "DELETE",
            headers
        });

        if (response.status === 401 || response.status === 403) {
            alert("Delete Income API Error: " + response.status);
            return;
        }

        if (response.ok) {

            await loadIncome();

        } else {

            alert("Unable to delete income. Status: " + response.status);

        }

    }

    // Download Income PDF
    function downloadIncomePDF() {

        if (allIncomes.length === 0) {
            alert("No income records available to download.");
            return;
        }

        if (!window.jspdf || !window.jspdf.jsPDF) {
            alert("PDF library could not be loaded. Check your internet connection.");
            return;
        }

        const { jsPDF } = window.jspdf;

        const doc = new jsPDF({
            orientation: "landscape",
            unit: "mm",
            format: "a4"
        });

        if (typeof doc.autoTable !== "function") {
            alert("PDF table library could not be loaded.");
            return;
        }

        // Calculate total income
        const totalIncome = allIncomes.reduce((total, income) => {
            return total + Number(income.amount || 0);
        }, 0);

        // PDF heading
        doc.setFontSize(20);

        doc.setTextColor(81, 69, 232);

        doc.text("Finora - Income Details Report", 14, 18);

        doc.setFontSize(10);

        doc.setTextColor(100, 100, 100);

        doc.text(
            "Generated on: " + new Date().toLocaleDateString("en-GB"),
            14,
            26
        );

        // Summary information
        doc.setFontSize(12);

        doc.setTextColor(30, 30, 30);

        doc.text(
            "Total Income: Rs. " +
            totalIncome.toLocaleString("en-IN", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }),
            14,
            36
        );

        doc.text(
            "Total Transactions: " + allIncomes.length,
            14,
            43
        );

        // Prepare all income records
        const tableData = [...allIncomes]
            .sort((a, b) =>
                (b.incomeDate || "").localeCompare(a.incomeDate || "")
            )
            .map(income => [

                income.id ?? "-",

                "Rs. " + Number(income.amount || 0).toLocaleString("en-IN", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                }),

                income.source || "-",

                income.categoryName || "-",

                income.description || "-",

                formatDate(income.incomeDate)

            ]);

        // PDF table
        doc.autoTable({

            startY: 50,

            head: [[
                "Income ID",
                "Amount",
                "Source",
                "Category",
                "Description",
                "Income Date"
            ]],

            body: tableData,

            theme: "grid",

            headStyles: {
                fillColor: [81, 69, 232],
                textColor: 255,
                fontStyle: "bold",
                halign: "center"
            },

            styles: {
                fontSize: 9,
                cellPadding: 4,
                overflow: "linebreak"
            },

            columnStyles: {
                0: { cellWidth: 22 },
                1: { cellWidth: 32 },
                2: { cellWidth: 38 },
                3: { cellWidth: 35 },
                4: { cellWidth: 85 },
                5: { cellWidth: 45 }
            },

            alternateRowStyles: {
                fillColor: [245, 247, 251]
            },

            margin: {
                left: 14,
                right: 14
            }

        });

        // Save PDF
        doc.save("Finora-Income-Details.pdf");

    }

    // Add Income
    document.getElementById("incomeForm").addEventListener(
        "submit",
        async function (event) {

            event.preventDefault();

            const categoryId =
                document.getElementById("categoryId").value;

            const message =
                document.getElementById("incomeMessage");

            if (!categoryId) {

                message.style.color = "red";

                message.textContent =
                    "Please select an income category.";

                return;
            }

            const income = {

                amount: Number(
                    document.getElementById("amount").value
                ),

                source:
                document.getElementById("source").value,

                categoryId: Number(categoryId),

                description:
                document.getElementById("description").value,

                incomeDate:
                document.getElementById("incomeDate").value

            };

            try {

                const response = await fetch("/api/incomes", {

                    method: "POST",

                    headers,

                    body: JSON.stringify(income)

                });

                if (response.status === 401 || response.status === 403) {

                    alert("Add Income API Error: " + response.status);

                    return;
                }

                if (response.ok) {

                    message.style.color = "green";

                    message.textContent =
                        "Income added successfully!";

                    this.reset();

                    await loadIncome();

                } else {

                    const errorText = await response.text();

                    message.style.color = "red";

                    message.textContent =
                        errorText || "Failed to add income.";

                }

            } catch (error) {

                message.style.color = "red";

                message.textContent =
                    "Unable to connect to server.";

                console.error(error);

            }

        }
    );

    // PDF Download Button
    document.getElementById("downloadIncomePdfBtn")
        .addEventListener("click", downloadIncomePDF);

    // Logout
    document.getElementById("logoutBtn").addEventListener(
        "click",
        function () {

            localStorage.removeItem("token");

            window.location.href = "login.html";

        }
    );

    // Initialize page
    async function initializePage() {

        try {

            await loadIncomeCategories();

            await loadIncome();

        } catch (error) {

            console.error(error);

            document.getElementById("incomeMessage").textContent =
                "Unable to load income data. Please try again.";

        }

    }

    initializePage();

});
