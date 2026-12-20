
document.addEventListener("DOMContentLoaded", async function () {

    const token = localStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    let allTransactions = [];

    let totalIncome = 0;
    let totalExpense = 0;

    try {

        const response = await fetch("/api/dashboard", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (response.status === 401 || response.status === 403) {

            localStorage.removeItem("token");

            window.location.href = "login.html";

            return;
        }

        if (!response.ok) {
            throw new Error("Dashboard loading failed");
        }

        const data = await response.json();

        // DASHBOARD TOTALS
        totalIncome = Number(data.totalIncome || 0);

        totalExpense = Number(data.totalExpense || 0);

        document.getElementById("totalIncome").textContent =
            "₹" + totalIncome.toFixed(2);

        document.getElementById("totalExpense").textContent =
            "₹" + totalExpense.toFixed(2);

        document.getElementById("balance").textContent =
            "₹" + Number(data.balance || 0).toFixed(2);

        document.getElementById("topCategory").textContent =
            data.topSpendingCategory || "-";

        // RECENT TRANSACTIONS
        const tbody = document.getElementById("recentTransactions");

        tbody.innerHTML = "";

        const transactions = data.recentTransactions || [];

        // Sort latest transactions first
        transactions.sort((a, b) =>
            new Date(b.transactionDate) - new Date(a.transactionDate)
        );

        // Store transactions for PDF
        allTransactions = transactions;

        if (transactions.length === 0) {

            tbody.innerHTML = `
                <tr>
                    <td colspan="4" style="text-align:center;">
                        No recent transactions found
                    </td>
                </tr>
            `;

        } else {

            let currentDate = "";

            transactions.forEach(transaction => {

                const transactionDate = transaction.transactionDate
                    ? new Date(
                        transaction.transactionDate + "T00:00:00"
                    ).toLocaleDateString("en-GB", {
                        day: "numeric",
                        month: "long",
                        year: "numeric"
                    })
                    : "Unknown Date";

                // DATE HEADING
                if (transactionDate !== currentDate) {

                    currentDate = transactionDate;

                    const dateRow = document.createElement("tr");

                    dateRow.className = "transaction-date-heading";

                    const dateCell = document.createElement("td");

                    dateCell.colSpan = 4;

                    dateCell.textContent = transactionDate;

                    dateCell.style.fontWeight = "bold";

                    dateRow.appendChild(dateCell);

                    tbody.appendChild(dateRow);

                }

                // TRANSACTION ROW
                const row = document.createElement("tr");

                [
                    transaction.type || "-",

                    "₹" + Number(transaction.amount || 0).toFixed(2),

                    transaction.description || "-",

                    transaction.category || "-"

                ].forEach(value => {

                    const cell = document.createElement("td");

                    cell.textContent = value;

                    row.appendChild(cell);

                });

                tbody.appendChild(row);

            });

        }

    } catch (error) {

        console.error(error);

        alert("Unable to load dashboard. Please try again.");

    }

    // DOWNLOAD DASHBOARD TRANSACTIONS PDF
    document.getElementById("downloadDashboardPdfBtn")
        .addEventListener("click", function () {

            if (allTransactions.length === 0) {

                alert("No recent transactions available to download.");

                return;

            }

            if (!window.jspdf || !window.jspdf.jsPDF) {

                alert("PDF library not loaded. Please check your internet connection.");

                return;

            }

            const { jsPDF } = window.jspdf;

            const doc = new jsPDF({
                orientation: "landscape",
                unit: "mm",
                format: "a4"
            });

            // PDF HEADING
            doc.setFontSize(22);

            doc.setFont("helvetica", "bold");

            doc.text("FINORA", 14, 18);

            doc.setFontSize(15);

            doc.text("Recent Transaction Report", 14, 28);

            doc.setFontSize(10);

            doc.setFont("helvetica", "normal");

            doc.text(
                "Generated Date: " +
                new Date().toLocaleDateString("en-IN"),
                14,
                36
            );

            doc.text(
                "Total Transactions: " + allTransactions.length,
                14,
                42
            );

            // PREPARE TRANSACTION DATA
            const tableData = allTransactions.map(transaction => {

                const formattedDate = transaction.transactionDate
                    ? new Date(
                        transaction.transactionDate + "T00:00:00"
                    ).toLocaleDateString("en-IN")
                    : "-";

                const formattedAmount =
                    "Rs. " +
                    Number(transaction.amount || 0).toLocaleString("en-IN", {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2
                    });

                return [

                    transaction.id ?? "-",

                    transaction.type || "-",

                    formattedAmount,

                    transaction.description || "-",

                    transaction.category || "-",

                    formattedDate

                ];

            });

            // TRANSACTION TABLE
            doc.autoTable({

                startY: 48,

                head: [[
                    "Transaction ID",
                    "Type",
                    "Amount",
                    "Description",
                    "Category",
                    "Date"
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
                    0: { cellWidth: 30 },
                    1: { cellWidth: 30 },
                    2: { cellWidth: 35 },
                    3: { cellWidth: 65 },
                    4: { cellWidth: 45 },
                    5: { cellWidth: 35 }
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
                        "Finora - Transaction Report | Page " + pageNumber,
                        14,
                        doc.internal.pageSize.height - 8
                    );

                }

            });

            // TOTAL INCOME AND EXPENSE
            const finalY = doc.lastAutoTable.finalY + 12;

            let summaryY = finalY;

            if (summaryY > doc.internal.pageSize.height - 25) {

                doc.addPage();

                summaryY = 20;

            }

            doc.setFontSize(12);

            doc.setFont("helvetica", "bold");

            doc.text(
                "Total Income: Rs. " +
                totalIncome.toLocaleString("en-IN", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                }),
                14,
                summaryY
            );

            doc.text(
                "Total Expense: Rs. " +
                totalExpense.toLocaleString("en-IN", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                }),
                14,
                summaryY + 9
            );

            // SAVE PDF
            doc.save("Finora-Dashboard-Transactions.pdf");

        });

    // LOGOUT
    const logoutBtn = document.getElementById("logoutBtn");

    if (logoutBtn) {

        logoutBtn.addEventListener("click", function (event) {

            event.preventDefault();

            localStorage.removeItem("token");

            window.location.href = "login.html";

        });

    }

});
