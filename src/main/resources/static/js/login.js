"use strict";

document.addEventListener(
    "DOMContentLoaded",
    () => {

        const loginForm =
            document.getElementById("loginForm");

        const emailInput =
            document.getElementById("email");

        const passwordInput =
            document.getElementById("password");

        const togglePassword =
            document.getElementById("togglePassword");

        const loginButton =
            document.getElementById("loginButton");

        const buttonText =
            document.getElementById("buttonText");

        const buttonArrow =
            document.getElementById("buttonArrow");

        const spinner =
            document.getElementById("spinner");

        const errorMessage =
            document.getElementById("errorMessage");


        // PASSWORD VISIBILITY

        togglePassword.addEventListener(
            "click",
            () => {

                const isHidden =
                    passwordInput.type === "password";

                passwordInput.type =
                    isHidden ? "text" : "password";

                togglePassword.textContent =
                    isHidden ? "Hide" : "Show";

                togglePassword.setAttribute(
                    "aria-label",
                    isHidden
                        ? "Hide password"
                        : "Show password"
                );

                togglePassword.setAttribute(
                    "aria-pressed",
                    String(isHidden)
                );
            }
        );


        // DISPLAY ERROR MESSAGE

        function showError(message) {

            errorMessage.textContent = message;

            errorMessage.hidden = false;
        }


        // CLEAR ERROR MESSAGE

        function clearError() {

            errorMessage.textContent = "";

            errorMessage.hidden = true;
        }


        // LOADING STATE

        function setLoading(isLoading) {

            loginButton.disabled = isLoading;

            emailInput.disabled = isLoading;

            passwordInput.disabled = isLoading;

            togglePassword.disabled = isLoading;

            spinner.hidden = !isLoading;

            buttonArrow.hidden = isLoading;

            buttonText.textContent =
                isLoading
                    ? "Signing in..."
                    : "Sign in to workspace";
        }


        // LOGIN FORM SUBMISSION

        loginForm.addEventListener(
            "submit",
            async (event) => {

                event.preventDefault();

                clearError();

                const email =
                    emailInput.value.trim().toLowerCase();

                const password =
                    passwordInput.value;

                if (!email || !password) {

                    showError(
                        "Please enter your email and password."
                    );

                    return;
                }

                setLoading(true);

                try {

                    // AUTHENTICATE USER

                    await API.login(email, password);


                    // RETRIEVE AUTHENTICATED USER

                    const user =
                        await API.getCurrentUser();


                    // VERIFY SUPPORTED ROLE

                    const allowedRoles = [
                        "ADMIN",
                        "FACULTY",
                        "STUDENT"
                    ];

                    if (!allowedRoles.includes(user?.role)) {

                        throw new Error(
                            "Your account role is not supported."
                        );
                    }


                    // CLEAR PASSWORD FROM FORM

                    passwordInput.value = "";


                    // REDIRECT TO DASHBOARD

                    window.location.replace(
                        "/dashboard.html"
                    );

                } catch (error) {

                    API.clearToken();

                    showError(
                        error.message || "Login failed."
                    );

                } finally {

                    setLoading(false);
                }
            }
        );


        // REMOVE ERROR WHILE TYPING

        emailInput.addEventListener(
            "input",
            clearError
        );

        passwordInput.addEventListener(
            "input",
            clearError
        );

    }
);