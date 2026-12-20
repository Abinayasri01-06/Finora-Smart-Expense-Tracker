
function getResponseData(responseText) {
    try {
        return JSON.parse(responseText);
    } catch {
        return { message: responseText };
    }
}

// LOGIN
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;
        const message = document.getElementById("loginMessage");

        try {
            const response = await fetch("/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ email, password })
            });

            const responseText = await response.text();
            const data = getResponseData(responseText);

            if (response.ok && data.token) {
                localStorage.setItem("token", data.token);
                message.style.color = "green";
                message.textContent = "Login successful!";
                window.location.href = "dashboard.html";
            } else {
                message.style.color = "red";
                message.textContent = data.message || "Login failed";
            }

        } catch (error) {
            message.style.color = "red";
            message.textContent = "Unable to connect to server.";
            console.error(error);
        }
    });
}

// REGISTER
const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const name = document.getElementById("name").value;
        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;
        const message = document.getElementById("registerMessage");

        try {
            const response = await fetch("/api/auth/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ name, email, password })
            });

            const responseText = await response.text();
            const data = getResponseData(responseText);

            if (response.ok) {
                message.style.color = "green";
                message.textContent = "Registration successful!";

                setTimeout(function () {
                    window.location.href = "login.html";
                }, 1500);

            } else {
                message.style.color = "red";
                message.textContent = data.message || "Registration failed";
            }

        } catch (error) {
            message.style.color = "red";
            message.textContent = "Unable to connect to server.";
            console.error(error);
        }
    });
}

// PASSWORD SHOW / HIDE
document.querySelectorAll(".toggle-password").forEach(button => {

    button.addEventListener("click", function () {

        const input = document.getElementById(this.dataset.target);

        if (!input) return;

        const icon = this.querySelector("i");

        if (input.type === "password") {

            input.type = "text";

            icon.className = "fa-solid fa-eye-slash";

            this.setAttribute("aria-label", "Hide password");

        } else {

            input.type = "password";

            icon.className = "fa-regular fa-eye";

            this.setAttribute("aria-label", "Show password");
        }
    });
});
