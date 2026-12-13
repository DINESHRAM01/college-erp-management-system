"use strict";

const API = (() => {

    const TOKEN_KEY = "erp_access_token";

    const BASE_URL = "/api";


    // STORE ACCESS TOKEN

    function setToken(token) {

        sessionStorage.setItem(TOKEN_KEY, token);
    }


    // RETRIEVE ACCESS TOKEN

    function getToken() {

        return sessionStorage.getItem(TOKEN_KEY);
    }


    // CLEAR ACCESS TOKEN

    function clearToken() {

        sessionStorage.removeItem(TOKEN_KEY);
    }


    // COMMON API REQUEST

    async function request(
        endpoint,
        options = {}
    ) {

        const {
            method = "GET",
            body,
            auth = true
        } = options;

        const headers = {
            "Accept": "application/json"
        };

        if (body !== undefined) {

            headers["Content-Type"] =
                "application/json";
        }

        if (auth) {

            const token = getToken();

            if (!token) {

                logout();

                throw new Error(
                    "Please sign in to continue."
                );
            }

            headers["Authorization"] =
                `Bearer ${token}`;
        }

        let response;

        try {

            response = await fetch(
                BASE_URL + endpoint,
                {
                    method: method,

                    headers: headers,

                    body: body !== undefined
                        ? JSON.stringify(body)
                        : undefined,

                    cache: "no-store"
                }
            );

        } catch (error) {

            throw new Error(
                "Unable to connect to the server. " +
                "Please check whether the application is running."
            );
        }


        // HANDLE EXPIRED OR INVALID TOKEN

        if (response.status === 401 && auth) {

            logout();

            throw new Error(
                "Your session has expired. Please sign in again."
            );
        }


        // HANDLE NO CONTENT RESPONSE

        if (response.status === 204) {

            return null;
        }


        // READ RESPONSE

        const contentType =
            response.headers.get("content-type") || "";

        let data = null;

        if (contentType.includes("application/json")) {

            data = await response.json()
                .catch(() => null);
        }


        // HANDLE API ERRORS

        if (!response.ok) {

            const defaultMessages = {

                400: "Invalid input. Please check your details.",

                401: "Invalid email or password.",

                403: "You do not have permission to perform this action.",

                404: "The requested resource was not found.",

                409: "This record already exists or is in use.",

                500: "Something went wrong. Please try again."
            };

            const message =
                response.status >= 500
                    ? defaultMessages[500]
                    : data?.message
                    || defaultMessages[response.status]
                    || "Request failed.";

            const error = new Error(message);

            error.status = response.status;

            error.validationErrors =
                data?.validationErrors || {};

            throw error;
        }

        return data;
    }


    // LOGIN

    async function login(email, password) {

        const data = await request(
            "/auth/login",
            {
                method: "POST",

                auth: false,

                body: {
                    email,
                    password
                }
            }
        );

        if (!data?.accessToken) {

            throw new Error(
                "Invalid authentication response."
            );
        }

        setToken(data.accessToken);

        return data;
    }


    // CURRENT USER

    async function getCurrentUser() {

        return request("/auth/me");
    }


    // LOGOUT

    function logout() {

        clearToken();

        window.location.replace("/index.html");
    }


    // EXPOSE REUSABLE METHODS

    return {

        request,

        login,

        logout,

        getToken,

        clearToken,

        getCurrentUser,

        get(endpoint) {

            return request(endpoint);
        },

        post(endpoint, body) {

            return request(endpoint, {
                method: "POST",
                body
            });
        },

        put(endpoint, body) {

            return request(endpoint, {
                method: "PUT",
                body
            });
        },

        patch(endpoint, body) {

            return request(endpoint, {
                method: "PATCH",
                body
            });
        },

        delete(endpoint) {

            return request(endpoint, {
                method: "DELETE"
            });
        }
    };

})();