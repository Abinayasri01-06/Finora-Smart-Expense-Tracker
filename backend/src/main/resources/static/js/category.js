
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

    const categoryForm = document.getElementById("categoryForm");
    const categoryList = document.getElementById("categoryList");
    const categoryMessage = document.getElementById("categoryMessage");

    const totalCategories = document.getElementById("totalCategories");
    const incomeCategories = document.getElementById("incomeCategories");
    const expenseCategories = document.getElementById("expenseCategories");

    const nameInput = document.getElementById("name");
    const descriptionInput = document.getElementById("description");
    const typeInput = document.getElementById("type");


    // Load Categories
    async function loadCategories() {

        const response = await fetch("/api/categories", {
            headers
        });

        if (response.status === 401 || response.status === 403) {

            alert("Please login again.");

            localStorage.removeItem("token");

            window.location.href = "login.html";

            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load categories");
        }

        const categories = await response.json();

        // Update category counts
        totalCategories.textContent = categories.length;

        const incomeCount = categories.filter(category =>
            String(category.type || "").toUpperCase() === "INCOME"
        ).length;

        const expenseCount = categories.filter(category =>
            String(category.type || "").toUpperCase() === "EXPENSE"
        ).length;

        incomeCategories.textContent = incomeCount;
        expenseCategories.textContent = expenseCount;

        // Clear existing rows
        categoryList.innerHTML = "";

        // Empty state
        if (categories.length === 0) {

            const row = document.createElement("tr");

            const cell = document.createElement("td");

            cell.colSpan = 4;

            cell.className = "category-empty";

            cell.textContent =
                "No categories available yet. Add your first category above.";

            row.appendChild(cell);

            categoryList.appendChild(row);

            return;
        }

        // Display categories
        categories.forEach(category => {

            const row = document.createElement("tr");

            // Category name
            const nameCell = document.createElement("td");

            nameCell.textContent = category.name;

            // Description
            const descriptionCell = document.createElement("td");

            descriptionCell.textContent =
                category.description || "-";

            // Category type
            const typeCell = document.createElement("td");

            const typeBadge = document.createElement("span");

            const categoryType =
                String(category.type || "").toUpperCase();

            typeBadge.className = "category-type-badge";

            if (categoryType === "INCOME") {

                typeBadge.classList.add("income-badge");

                typeBadge.textContent = "Income";

            } else if (categoryType === "EXPENSE") {

                typeBadge.classList.add("expense-badge");

                typeBadge.textContent = "Expense";

            } else {

                typeBadge.textContent = "Not Assigned";

            }

            typeCell.appendChild(typeBadge);

            // Actions
            const actionCell = document.createElement("td");

            // Edit button
            const editButton = document.createElement("button");

            editButton.className = "category-edit-btn";

            editButton.innerHTML =
                '<i class="fa-solid fa-pen"></i> Edit';

            editButton.addEventListener("click", function () {

                editCategory(category);

            });

            // Delete button
            const deleteButton = document.createElement("button");

            deleteButton.className = "category-delete-btn";

            deleteButton.innerHTML =
                '<i class="fa-solid fa-trash"></i> Delete';

            deleteButton.addEventListener("click", function () {

                deleteCategory(category.id);

            });

            actionCell.appendChild(editButton);

            actionCell.appendChild(deleteButton);

            row.appendChild(nameCell);

            row.appendChild(descriptionCell);

            row.appendChild(typeCell);

            row.appendChild(actionCell);

            categoryList.appendChild(row);

        });

    }


    // Edit Category
    async function editCategory(category) {

        const name = prompt(
            "Enter category name:",
            category.name
        );

        if (name === null || !name.trim()) {
            return;
        }

        const description = prompt(
            "Enter description:",
            category.description || ""
        );

        if (description === null) {
            return;
        }

        const type = prompt(
            "Enter category type (INCOME or EXPENSE):",
            category.type || "EXPENSE"
        );

        if (type === null) {
            return;
        }

        const categoryType = type.trim().toUpperCase();

        if (categoryType !== "INCOME" && categoryType !== "EXPENSE") {

            alert("Category type must be INCOME or EXPENSE.");

            return;
        }

        try {

            const response = await fetch(
                "/api/categories/" + category.id,
                {
                    method: "PUT",
                    headers,
                    body: JSON.stringify({
                        name: name.trim(),
                        description: description.trim(),
                        type: categoryType
                    })
                }
            );

            if (response.status === 401 || response.status === 403) {

                localStorage.removeItem("token");

                window.location.href = "login.html";

                return;
            }

            if (response.ok) {

                alert("Category updated successfully!");

                await loadCategories();

            } else {

                const errorData = await response.json().catch(() => ({}));

                alert(errorData.message || "Unable to update category.");

            }

        } catch (error) {

            alert("Unable to connect to server.");

            console.error(error);

        }

    }


    // Delete Category
    async function deleteCategory(id) {

        if (!confirm("Are you sure you want to delete this category?")) {
            return;
        }

        try {

            const response = await fetch(
                "/api/categories/" + id,
                {
                    method: "DELETE",
                    headers
                }
            );

            if (response.status === 401 || response.status === 403) {

                localStorage.removeItem("token");

                window.location.href = "login.html";

                return;
            }

            if (response.ok) {

                alert("Category deleted successfully!");

                await loadCategories();

            } else {

                alert(
                    "Unable to delete category. It may be used by an expense or income."
                );

            }

        } catch (error) {

            alert("Unable to connect to server.");

            console.error(error);

        }

    }


    // Add Category
    categoryForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const category = {

            name: nameInput.value.trim(),

            description: descriptionInput.value.trim(),

            type: typeInput.value

        };

        if (!category.name) {

            categoryMessage.style.color = "red";

            categoryMessage.textContent =
                "Please enter category name.";

            return;
        }

        if (!category.type) {

            categoryMessage.style.color = "red";

            categoryMessage.textContent =
                "Please select category type.";

            return;
        }

        try {

            const response = await fetch("/api/categories", {

                method: "POST",

                headers,

                body: JSON.stringify(category)

            });

            if (response.status === 401 || response.status === 403) {

                localStorage.removeItem("token");

                window.location.href = "login.html";

                return;
            }

            if (response.ok) {

                categoryMessage.style.color = "green";

                categoryMessage.textContent =
                    "Category added successfully!";

                categoryForm.reset();

                await loadCategories();

            } else {

                const errorData = await response.json().catch(() => ({}));

                categoryMessage.style.color = "red";

                categoryMessage.textContent =
                    errorData.message || "Failed to add category.";

            }

        } catch (error) {

            categoryMessage.style.color = "red";

            categoryMessage.textContent =
                "Unable to connect to server.";

            console.error(error);

        }

    });


    // Logout
    document.getElementById("logoutBtn").addEventListener(
        "click",
        function () {

            localStorage.removeItem("token");

            window.location.href = "login.html";

        }
    );


    // Initial loading
    loadCategories().catch(error => {

        console.error("Category loading error:", error);

        categoryMessage.style.color = "red";

        categoryMessage.textContent =
            "Unable to load categories.";

    });

});
