
document.addEventListener("DOMContentLoaded", function () {

    const token = localStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    const reportType = document.getElementById("reportType");
    const monthGroup = document.getElementById("monthGroup");
    const monthInput = document.getElementById("month");
    const yearInput = document.getElementById("year");
    const reportForm = document.getElementById("reportForm");
    const reportResult = document.getElementById("reportResult");

    const chartContainer = document.getElementById("chartContainer");
    const barChartContainer = document.getElementById("barChartContainer");

    const downloadPdfBtn = document.getElementById("downloadPdfBtn");
    const logoutBtn = document.getElementById("logoutBtn");

    const totalIncomeCard = document.getElementById("reportTotalIncome");
    const totalExpenseCard = document.getElementById("reportTotalExpense");
    const balanceCard = document.getElementById("reportBalance");

    const categoryCanvas = document.getElementById("categoryExpenseChart");

    let reportChart = null;
    let categoryExpenseChart = null;
    let currentReport = null;
    let categoryChartData = null;

    yearInput.value = new Date().getFullYear();
    monthInput.value = new Date().getMonth() + 1;


    // Currency formatting

    function formatAmount(amount) {

        return "₹" + Number(amount || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

    }


    // Update summary cards

    function updateSummaryCards(income, expense, balance) {

        totalIncomeCard.textContent =
            income === null ? "—" : formatAmount(income);

        totalExpenseCard.textContent =
            expense === null ? "—" : formatAmount(expense);

        balanceCard.textContent =
            balance === null ? "—" : formatAmount(balance);

    }


    // Month visibility

    function updateMonthVisibility() {

        monthGroup.style.display =
            reportType.value === "yearly" ? "none" : "block";

    }

    reportType.addEventListener("change", updateMonthVisibility);

    updateMonthVisibility();


    // Clear charts

    function clearCharts() {

        if (reportChart) {
            reportChart.destroy();
            reportChart = null;
        }

        if (categoryExpenseChart) {
            categoryExpenseChart.destroy();
            categoryExpenseChart = null;
        }

        categoryChartData = null;

        chartContainer.style.display = "none";
        barChartContainer.style.display = "none";

    }


    // Create table

    function createTable(headers, rows) {

        const table = document.createElement("table");

        table.className = "report-table";

        const thead = document.createElement("thead");

        const headerRow = document.createElement("tr");

        headers.forEach(header => {

            const th = document.createElement("th");

            th.textContent = header;

            headerRow.appendChild(th);

        });

        thead.appendChild(headerRow);

        const tbody = document.createElement("tbody");

        rows.forEach(rowData => {

            const row = document.createElement("tr");

            rowData.forEach(value => {

                const td = document.createElement("td");

                td.textContent = value;

                row.appendChild(td);

            });

            tbody.appendChild(row);

        });

        table.appendChild(thead);

        table.appendChild(tbody);

        return table;

    }


    // Display Income vs Expense bar chart

    function displayBarChart(data) {

        barChartContainer.style.display = "grid";

        if (reportChart) {
            reportChart.destroy();
        }

        const ctx = document.getElementById("reportChart");

        reportChart = new Chart(ctx, {

            type: "bar",

            data: {

                labels: ["Income", "Expense"],

                datasets: [{

                    label: "Amount (₹)",

                    data: [
                        Number(data.totalIncome || 0),
                        Number(data.totalExpense || 0)
                    ],

                    backgroundColor: [
                        "#16a34a",
                        "#ea580c"
                    ],

                    borderRadius: 8,

                    borderWidth: 0

                }]

            },

            options: {

                responsive: true,

                maintainAspectRatio: false,

                plugins: {

                    legend: {
                        display: false
                    },

                    tooltip: {

                        callbacks: {

                            label: function (context) {
                                return formatAmount(context.raw);
                            }

                        }

                    }

                },

                scales: {

                    y: {

                        beginAtZero: true,

                        ticks: {

                            callback: function (value) {
                                return "₹" + value.toLocaleString("en-IN");
                            }

                        }

                    }

                }

            }

        });

    }


    // Display Category-wise doughnut chart

    function displayCategoryChart(data) {

        if (!Array.isArray(data) || data.length === 0) {
            return;
        }

        chartContainer.style.display = "block";

        if (categoryExpenseChart) {
            categoryExpenseChart.destroy();
        }

        const labels = data.map(item =>
            item.category || "Uncategorized"
        );

        const values = data.map(item =>
            Number(item.totalExpense || 0)
        );

        // Store category data for PDF

        categoryChartData = {
            labels: labels,
            values: values
        };

        categoryExpenseChart = new Chart(categoryCanvas, {

            type: "doughnut",

            data: {

                labels: labels,

                datasets: [{

                    data: values,

                    backgroundColor: [
                        "#2563eb",
                        "#16a34a",
                        "#f59e0b",
                        "#dc2626",
                        "#9333ea",
                        "#0891b2",
                        "#db2777",
                        "#64748b"
                    ],

                    borderWidth: 2,

                    borderColor: "#ffffff"

                }]

            },

            options: {

                responsive: true,

                maintainAspectRatio: false,

                plugins: {

                    legend: {
                        display: true,
                        position: "bottom"
                    },

                    tooltip: {

                        callbacks: {

                            label: function (context) {

                                return context.label + ": " +
                                    formatAmount(context.raw);

                            }

                        }

                    }

                }

            }

        });

    }


    // Display summary report

    function displaySummaryReport(data) {

        const rows = [

            ["Total Income", formatAmount(data.totalIncome)],

            ["Total Expense", formatAmount(data.totalExpense)],

            ["Balance", formatAmount(data.balance)]

        ];

        if (data.month !== undefined && data.month !== null) {

            rows.unshift(["Month", data.month]);

        }

        rows.unshift(["Year", data.year]);

        reportResult.appendChild(

            createTable(
                ["Description", "Amount / Details"],
                rows
            )

        );

        updateSummaryCards(
            data.totalIncome,
            data.totalExpense,
            data.balance
        );

        displayBarChart(data);

        currentReport = {

            title: "Financial Report",

            headers: ["Description", "Amount / Details"],

            rows: rows

        };

    }


    // Display category report

    function displayCategoryReport(data) {

        updateSummaryCards(null, null, null);

        if (!Array.isArray(data) || data.length === 0) {

            reportResult.textContent =
                "No category report available.";

            return;

        }

        const rows = data.map(item => [

            item.category || "Uncategorized",

            formatAmount(item.totalExpense)

        ]);

        reportResult.appendChild(

            createTable(
                ["Category", "Total Expense"],
                rows
            )

        );

        const categoryTotal = data.reduce((total, item) => {

            return total + Number(item.totalExpense || 0);

        }, 0);

        totalExpenseCard.textContent = formatAmount(categoryTotal);

        displayCategoryChart(data);

        currentReport = {

            title: "Category-wise Expense Report",

            headers: ["Category", "Total Expense"],

            rows: rows

        };

    }


    // Fetch category report for monthly overview

    async function loadCategoryChart(month, year) {

        try {

            const url =
                "/api/reports/category-wise?month=" +
                month + "&year=" + year;

            const response = await fetch(url, {

                method: "GET",

                headers: {
                    "Authorization": "Bearer " + token
                }

            });

            if (!response.ok) {
                return;
            }

            const data = await response.json();

            displayCategoryChart(data);

        } catch (error) {

            console.error("Category chart error:", error);

        }

    }


    // Generate Report

    reportForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const type = reportType.value;

        const month = monthInput.value;

        const year = yearInput.value;

        let url = "/api/reports/" + type + "?year=" + year;

        if (type !== "yearly") {

            url += "&month=" + month;

        }

        reportResult.textContent = "Generating report...";

        downloadPdfBtn.style.display = "none";

        updateSummaryCards(null, null, null);

        clearCharts();

        currentReport = null;

        try {

            const response = await fetch(url, {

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

                throw new Error(
                    "Unable to generate report. Status: " +
                    response.status
                );

            }

            const data = await response.json();

            reportResult.innerHTML = "";

            if (type === "category-wise") {

                displayCategoryReport(data);

            } else {

                displaySummaryReport(data);

                if (type !== "yearly") {

                    await loadCategoryChart(month, year);

                }

            }

            if (currentReport) {

                if (type === "monthly") {

                    currentReport.title = "Monthly Financial Report";

                } else if (type === "yearly") {

                    currentReport.title = "Yearly Financial Report";

                } else if (type === "income-expense") {

                    currentReport.title = "Income & Expense Report";

                }

                currentReport.period = type === "yearly"

                    ? "Year: " + year

                    : "Month: " + month + " | Year: " + year;

                downloadPdfBtn.style.display = "inline-block";

            }

        } catch (error) {

            reportResult.textContent = error.message;

            console.error("Report Error:", error);

        }

    });


    // Download PDF

    downloadPdfBtn.addEventListener("click", function () {

        if (!currentReport) {

            alert("Please generate a report first.");

            return;

        }

        if (!window.jspdf || !window.jspdf.jsPDF) {

            alert(
                "PDF library could not be loaded. Check your internet connection."
            );

            return;

        }

        const { jsPDF } = window.jspdf;

        const doc = new jsPDF();

        doc.setFontSize(20);

        doc.text("FINORA", 14, 20);

        doc.setFontSize(15);

        doc.text(currentReport.title, 14, 32);

        doc.setFontSize(10);

        doc.text(currentReport.period || "", 14, 40);

        doc.autoTable({

            startY: 48,

            head: [currentReport.headers],

            body: currentReport.rows.map(row =>
                row.map(value =>
                    String(value).replace(/₹/g, "Rs.")
                )
            ),

            theme: "grid",

            headStyles: {
                fillColor: [30, 41, 59]
            },

            styles: {
                fontSize: 10,
                cellPadding: 4
            }

        });


        // Add charts to PDF

        const charts = [];

        // Income vs Expense chart

        if (reportChart) {

            charts.push({

                chart: reportChart,

                title: "Income vs Expense"

            });

        }


        // PDF-only Category-wise Expense chart
        // Shows actual expense amount instead of percentage

        if (categoryExpenseChart && categoryChartData) {

            const pdfCanvas = document.createElement("canvas");

            pdfCanvas.width = 900;

            pdfCanvas.height = 500;

            const pdfCategoryChart = new Chart(pdfCanvas, {

                type: "doughnut",

                data: {

                    labels: categoryChartData.labels,

                    datasets: [{

                        data: categoryChartData.values,

                        backgroundColor: [
                            "#2563eb",
                            "#16a34a",
                            "#f59e0b",
                            "#dc2626",
                            "#9333ea",
                            "#0891b2",
                            "#db2777",
                            "#64748b"
                        ],

                        borderWidth: 2,

                        borderColor: "#ffffff"

                    }]

                },

                options: {

                    responsive: false,

                    animation: false,

                    cutout: "55%",

                    plugins: {

                        legend: {

                            display: true,

                            position: "bottom"

                        },

                        tooltip: {
                            enabled: false
                        }

                    }

                },

                plugins: [{

                    id: "expenseAmountLabels",

                    afterDatasetsDraw(chart) {

                        const ctx = chart.ctx;

                        const meta = chart.getDatasetMeta(0);

                        ctx.save();

                        ctx.font = "bold 12px Arial";

                        ctx.fillStyle = "#ffffff";

                        ctx.textAlign = "center";

                        ctx.textBaseline = "middle";

                        meta.data.forEach((arc, index) => {

                            const position = arc.getCenterPoint();

                            const amount = formatAmount(
                                categoryChartData.values[index]
                            );

                            ctx.fillText(
                                amount,
                                position.x,
                                position.y
                            );

                        });

                        ctx.restore();

                    }

                }]

            });

            charts.push({

                image: pdfCanvas.toDataURL("image/png", 1.0),

                title: "Category-wise Expenses"

            });

            pdfCategoryChart.destroy();

        }


        // Add charts to PDF pages

        let chartY = doc.lastAutoTable.finalY + 15;

        charts.forEach(item => {

            if (chartY + 105 > 280) {

                doc.addPage();

                chartY = 20;

            }

            doc.setFontSize(14);

            doc.text(item.title, 14, chartY);

            const chartImage = item.image ||
                item.chart.canvas.toDataURL("image/png", 1.0);

            doc.addImage(
                chartImage,
                "PNG",
                14,
                chartY + 7,
                180,
                90
            );

            chartY += 110;

        });


        doc.save("Finora-Report.pdf");

    });


    // Logout

    if (logoutBtn) {

        logoutBtn.addEventListener("click", function () {

            localStorage.removeItem("token");

            window.location.href = "login.html";

        });

    }

});
