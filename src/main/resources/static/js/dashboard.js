"use strict";

/* ==================================
   DOM UTILITIES
================================== */

const $ = id => document.getElementById(id);

function el(tag, text, className) {

    const node = document.createElement(tag);

    if (text != null) {
        node.textContent = text;
    }

    if (className) {
        node.className = className;
    }

    return node;
}

function button(text, handler, className) {

    const btn = el("button", text, className);

    btn.type = "button";

    btn.addEventListener("click", handler);

    return btn;
}


/* ==================================
   SVG ICONS
================================== */

const icons = {

    overview:
        '<rect x="3" y="3" width="7" height="7" rx="1"/>' +
        '<rect x="14" y="3" width="7" height="7" rx="1"/>' +
        '<rect x="3" y="14" width="7" height="7" rx="1"/>' +
        '<rect x="14" y="14" width="7" height="7" rx="1"/>',

    departments:
        '<rect x="5" y="3" width="14" height="18" rx="2"/>' +
        '<path d="M9 7h1m4 0h1M9 11h1m4 0h1M9 15h1m4 0h1M10 21v-3h4v3"/>',

    students:
        '<path d="M2 10l10-5 10 5-10 5-10-5z"/>' +
        '<path d="M6 12v5c3 3 9 3 12 0v-5M22 10v6"/>',

    faculty:
        '<circle cx="9" cy="7" r="4"/>' +
        '<path d="M2 21v-3a7 7 0 0 1 14 0v3M17 4a4 4 0 0 1 0 8m2 3a5 5 0 0 1 3 5"/>',

    courses:
        '<path d="M12 6c-3-3-7-3-10-2v15c4-1 7-1 10 2 3-3 6-3 10-2V4c-3-1-7-1-10 2zm0 0v15"/>',

    enrollments:
        '<rect x="5" y="4" width="14" height="17" rx="2"/>' +
        '<path d="M9 4V2h6v2M9 10h6m-6 4h6m-6 4h4"/>',

    attendance:
        '<rect x="3" y="5" width="18" height="16" rx="2"/>' +
        '<path d="M7 3v4m10-4v4M3 10h18m-13 5 3 3 5-5"/>',

    marks:
        '<path d="M3 3v18h18M8 17v-5m5 5V8m5 9V5"/>',

    announcements:
        '<path d="M3 10v5h5l12 5V5L8 10H3zm5 5 2 6h3l-2-5"/>',

    users:
        '<path d="M12 2l9 4v6c0 5-4 8-9 10-5-2-9-5-9-10V6l9-4z"/>' +
        '<path d="m8 12 3 3 5-6"/>'
};

function icon(name) {

    const wrapper = el("span");

    wrapper.innerHTML = `
        <svg viewBox="0 0 24 24"
             fill="none"
             stroke="currentColor"
             stroke-width="1.7"
             stroke-linecap="round"
             stroke-linejoin="round"
             aria-hidden="true">

            ${icons[name] || icons.overview}

        </svg>
    `;

    return wrapper;
}


/* ==================================
   FORM FIELD CONFIGURATION
================================== */

function field(key, label, type = "text", extra = {}) {

    return {
        key,
        label,
        type,
        ...extra
    };
}

function numberField(key, label, min = 1, max) {

    return field(key, label, "number", {
        min,
        max
    });
}

function choice(key, label, values) {

    return field(key, label, "select", {
        values
    });
}

function reference(key, label, source) {

    return field(key, label, "select", {
        source
    });
}


/* ==================================
   ADMIN MODULE CONFIGURATION
================================== */

const config = {

    departments: {

        title: "Departments",

        columns: [
            "id",
            "name",
            "code"
        ],

        fields: [

            field("name", "Department name", "text", {
                maxLength: 100
            }),

            field("code", "Department code", "text", {
                maxLength: 10
            })
        ],

        crud: true
    },


    students: {

        title: "Students",

        columns: [
            "id",
            "name",
            "email",
            "registerNumber",
            "year",
            "departmentName"
        ],

        fields: [

            field("name", "Full name", "text", {
                maxLength: 100
            }),

            field("email", "Email address", "email", {
                maxLength: 150
            }),

            field("registerNumber", "Register number", "text", {
                maxLength: 30
            }),

            numberField("year", "Academic year", 1, 4),

            reference(
                "departmentId",
                "Department",
                "departments"
            )
        ],

        crud: true
    },


    faculty: {

        title: "Faculty",

        columns: [
            "id",
            "name",
            "email",
            "employeeCode",
            "designation",
            "departmentName"
        ],

        fields: [

            field("name", "Full name", "text", {
                maxLength: 100
            }),

            field("email", "Email address", "email", {
                maxLength: 150
            }),

            field("employeeCode", "Employee code", "text", {
                maxLength: 30
            }),

            field("phoneNumber", "Phone number", "tel", {
                pattern: "[6-9][0-9]{9}",
                maxLength: 10
            }),

            choice("designation", "Designation", [

                "ASSISTANT_PROFESSOR",
                "ASSOCIATE_PROFESSOR",
                "PROFESSOR",
                "HEAD_OF_DEPARTMENT"
            ]),

            reference(
                "departmentId",
                "Department",
                "departments"
            )
        ],

        crud: true
    },


    courses: {

        title: "Courses",

        columns: [
            "id",
            "name",
            "code",
            "credits",
            "semester",
            "departmentName",
            "facultyName"
        ],

        fields: [

            field("name", "Course name", "text", {
                maxLength: 150
            }),

            field("code", "Course code", "text", {
                maxLength: 20
            }),

            numberField("credits", "Credits", 1, 6),

            numberField("semester", "Semester", 1, 8),

            reference(
                "departmentId",
                "Department",
                "departments"
            ),

            reference(
                "facultyId",
                "Assigned faculty",
                "faculty"
            )
        ],

        crud: true
    },


    enrollments: {

        title: "Enrollments",

        columns: [
            "id",
            "studentName",
            "registerNumber",
            "courseName",
            "enrollmentDate",
            "status"
        ],

        fields: [

            reference(
                "studentId",
                "Student",
                "students"
            ),

            reference(
                "courseId",
                "Course",
                "courses"
            )
        ],

        create: true
    },


    users: {

        title: "User Accounts",

        columns: [
            "id",
            "email",
            "role",
            "enabled",
            "studentId",
            "facultyId"
        ]
    },


    attendance: {

        title: "Attendance",

        columns: [
            "id",
            "studentName",
            "courseName",
            "attendanceDate",
            "status"
        ],

        fields: [

            reference(
                "enrollmentId",
                "Student enrollment",
                "enrollments"
            ),

            field(
                "attendanceDate",
                "Attendance date",
                "date"
            ),

            choice("status", "Attendance status", [

                "PRESENT",
                "ABSENT"
            ])
        ],

        editFields: [

            choice("status", "Attendance status", [

                "PRESENT",
                "ABSENT"
            ])
        ],

        create: true,
        scoped: true
    },


    marks: {

        title: "Marks",

        columns: [
            "id",
            "studentName",
            "courseName",
            "examType",
            "obtainedMarks",
            "maximumMarks",
            "percentage",
            "grade",
            "result"
        ],

        fields: [

            reference(
                "enrollmentId",
                "Student enrollment",
                "enrollments"
            ),

            choice("examType", "Exam type", [

                "INTERNAL_1",
                "INTERNAL_2",
                "SEMESTER"
            ]),

            numberField(
                "obtainedMarks",
                "Obtained marks",
                0,
                100
            ),

            numberField(
                "maximumMarks",
                "Maximum marks",
                1,
                100
            )
        ],

        editFields: [

            numberField(
                "obtainedMarks",
                "Obtained marks",
                0,
                100
            ),

            numberField(
                "maximumMarks",
                "Maximum marks",
                1,
                100
            )
        ],

        create: true,
        scoped: true
    },


    announcements: {

        title: "Announcements",

        columns: [
            "id",
            "title",
            "message",
            "createdAt",
            "postedBy"
        ],

        fields: [

            field("title", "Announcement title", "text", {
                maxLength: 150
            }),

            field("message", "Announcement message", "textarea", {
                maxLength: 2000
            })
        ],

        crud: true
    }
};


/* ==================================
   APPLICATION STATE
================================== */

let currentUser = null;

let activeModule = "overview";

let submitAction = null;

let toastTimer = null;

let navigationVersion = 0;

let modalVersion = 0;

let saving = false;


/* ==================================
   COMMON HELPERS
================================== */

function path(key) {

    return "/" + key;
}

function formatTitle(value) {

    return value

        .replace(/([A-Z])/g, " $1")

        .replace(/^./, char => char.toUpperCase());
}

function panel(title) {

    const node = el("section", null, "panel");

    if (title) {

        node.append(el("h2", title));
    }

    return node;
}


/* ==================================
   FETCH ALL RECORDS
   Supports List and PageResponse
================================== */

async function all(endpoint) {

    let page = 0;

    let records = [];

    while (true) {

        const separator =
            endpoint.includes("?") ? "&" : "?";

        const data = await API.get(

            endpoint +
            separator +
            "page=" + page +
            "&size=50&sort=id,asc"
        );

        // Normal List response

        if (Array.isArray(data)) {

            return data;
        }

        // Paginated response

        if (!Array.isArray(data?.content)) {

            throw new Error(
                "Unexpected API response."
            );
        }

        records.push(...data.content);

        if (

            data.last === true ||

            data.content.length === 0 ||

            page + 1 >= data.totalPages

        ) {

            return records;
        }

        page++;

        if (page > 1000) {

            throw new Error(
                "Too many records to load."
            );
        }
    }
}


/* ==================================
   TOAST NOTIFICATIONS
================================== */

function notify(message, isError = false) {

    const toast = $("toast");

    toast.textContent = message;

    toast.className = isError
        ? "error"
        : "";

    toast.hidden = false;

    clearTimeout(toastTimer);

    toastTimer = setTimeout(() => {

        toast.hidden = true;

    }, 4000);
}


/* ==================================
   SIDEBAR
================================== */

function closeNav() {

    $("sidebar").classList.remove("open");

    $("shade").hidden = true;

    $("menu").setAttribute(
        "aria-expanded",
        "false"
    );
}

function addNavItem(key, label) {

    const btn = button(

        "",

        () => navigate(key)
    );

    btn.dataset.key = key;

    const symbol = icon(key);

    symbol.className = "navicon";

    btn.append(

        symbol,

        el("span", label)
    );

    $("nav").append(btn);
}

function buildNavigation() {

    $("nav").replaceChildren();

    $("nav").append(
        el("p", "GENERAL")
    );

    addNavItem("overview", "Overview");

    [
        "departments",
        "students",
        "faculty",
        "courses",
        "enrollments"

    ].forEach(key => {

        addNavItem(
            key,
            config[key].title
        );
    });

    $("nav").append(
        el("p", "ACADEMIC")
    );

    [
        "attendance",
        "marks",
        "announcements",
        "users"

    ].forEach(key => {

        addNavItem(
            key,
            config[key].title
        );
    });
}


/* ==================================
   DYNAMIC DATA TABLE
================================== */

function createTable(rows, columns, actions) {

    const wrapper = el(
        "div",
        null,
        "table-wrap"
    );

    const table = el("table");

    const thead = el("thead");

    const headingRow = el("tr");

    columns.forEach(key => {

        headingRow.append(

            el("th", formatTitle(key))
        );
    });

    if (actions) {

        headingRow.append(
            el("th", "Actions")
        );
    }

    thead.append(headingRow);

    table.append(thead);

    const tbody = el("tbody");

    rows.forEach(record => {

        const tr = el("tr");

        columns.forEach(key => {

            const td = el("td");

            let value = record[key];

            if (value == null) {

                value = "—";
            }

            if (
                key === "createdAt" &&
                value !== "—"
            ) {

                value = new Date(value)
                    .toLocaleString();
            }

            if (
                key === "percentage" &&
                value !== "—"
            ) {

                value = value + "%";
            }

            const badgeFields = [

                "status",
                "role",
                "result",
                "enabled"
            ];

            if (badgeFields.includes(key)) {

                const good = [

                    "PRESENT",
                    "PASS",
                    "ENROLLED",
                    true

                ].includes(value);

                const bad = [

                    "ABSENT",
                    "FAIL",
                    "CANCELLED",
                    false

                ].includes(value);

                let className = "pill";

                if (good) className += " good";

                if (bad) className += " bad";

                td.append(

                    el(
                        "span",
                        String(value),
                        className
                    )
                );

            } else {

                td.textContent = String(value);
            }

            tr.append(td);
        });

        if (actions) {

            const td = el("td");

            actions(record).forEach(action => {

                td.append(action);
            });

            tr.append(td);
        }

        tbody.append(tr);
    });

    table.append(tbody);

    wrapper.append(table);

    if (rows.length === 0) {

        wrapper.append(

            el(
                "p",
                "No records found.",
                "empty"
            )
        );
    }

    return wrapper;
}


/* ==================================
   PAGE HEADING
================================== */

function pageHeading(title, description) {

    const heading = el(
        "div",
        null,
        "page-head"
    );

    const text = el("div");

    text.append(

        el("h1", title),

        el("p", description, "muted")
    );

    heading.append(text);

    return heading;
}


/* ==================================
   ADMIN DASHBOARD OVERVIEW
================================== */

async function overview(root) {

    const hero = el(
        "section",
        null,
        "hero"
    );

    hero.append(

        el(
            "div",
            "CAMPUS ADMINISTRATION",
            "eyebrow"
        ),

        el(
            "h1",
            "Welcome back, Admin!"
        ),

        el(
            "p",
            "Your entire campus, connected in one workspace."
        )
    );

    root.append(hero);

    const keys = [

        "students",
        "faculty",
        "courses",
        "departments"
    ];

    const results = await Promise.allSettled(

        keys.map(key => all(path(key)))
    );


    // Statistics cards

    const stats = el(
        "div",
        null,
        "stats"
    );

    keys.forEach((key, index) => {

        const card = button(

            "",

            () => navigate(key),

            "stat"
        );

        const symbol = icon(key);

        symbol.className = "stat-icon";

        const result = results[index];

        const count =

            result.status === "fulfilled"

                ? result.value.length

                : "Unavailable";

        card.append(

            symbol,

            el(
                "span",
                "Total " + config[key].title,
                "muted"
            ),

            el("strong", count)
        );

        stats.append(card);
    });

    root.append(stats);


    // Department chart and recent students

    const grid = el(
        "div",
        null,
        "overview-grid"
    );

    const chart = panel(
        "Students by Department"
    );

    const recent = panel(
        "Recently Added Students"
    );

    if (

        results[0].status === "fulfilled" &&

        results[3].status === "fulfilled"

    ) {

        const students = results[0].value;

        const departments = results[3].value;

        const counts = departments.map(department => {

            const count = students.filter(student =>

                student.departmentId === department.id

            ).length;

            return {

                name: department.code,

                count
            };
        });

        const maximum = Math.max(

            1,

            ...counts.map(item => item.count)
        );

        counts.forEach(item => {

            const row = el(
                "div",
                null,
                "bar-row"
            );

            const track = el(
                "div",
                null,
                "track"
            );

            const bar = el(
                "div",
                null,
                "bar"
            );

            bar.style.width =

                (item.count / maximum * 100) + "%";

            track.append(bar);

            row.append(

                el("span", item.name),

                track,

                el("span", item.count)
            );

            chart.append(row);
        });

        if (counts.length === 0) {

            chart.append(

                el(
                    "p",
                    "No departments available.",
                    "muted"
                )
            );
        }

        const recentStudents = [...students]

            .sort((a, b) => b.id - a.id)

            .slice(0, 5);

        recent.append(

            createTable(recentStudents, [

                "name",

                "registerNumber",

                "departmentName"
            ])
        );

    } else {

        chart.append(

            el("p", "Statistics unavailable.")
        );

        recent.append(

            el("p", "Student data unavailable.")
        );
    }

    grid.append(chart, recent);

    root.append(grid);
}


/* ==================================
   REUSABLE CRUD MODAL FORM
================================== */

async function openEditor(

    key,

    record = null,

    override = null,

    courseId = null,

    onSaved = null

) {

    if ($("modal").open || saving) {

        return;
    }

    const module = config[key];

    const version = ++modalVersion;

    const fields = override?.fields ||

        (record && module.editFields

            ? module.editFields

            : module.fields);

    const formFields = $("fields");

    formFields.replaceChildren();

    $("formError").textContent = "";

    $("modalTitle").textContent =

        override?.title ||

        (record ? "Edit " : "Add ") + module.title;

    $("save").disabled = true;

    submitAction = null;

    $("modal").showModal();

    try {

        for (const definition of fields) {

            const label = el(
                "label",
                definition.label
            );

            let input;


            // Dropdown fields

            if (definition.type === "select") {

                input = el("select");

                input.append(

                    new Option(

                        "Select " + definition.label,

                        ""
                    )
                );

                let options = [];

                if (definition.source) {

                    let records = await all(

                        path(definition.source)
                    );

                    if (
                        definition.source === "enrollments"
                    ) {

                        records = records.filter(item =>

                            item.status === "ENROLLED" &&

                            (

                                !courseId ||

                                String(item.courseId) ===
                                String(courseId)
                            )
                        );

                        options = records.map(item => [

                            item.id,

                            item.studentName +
                            " — " +
                            item.courseName +
                            " (#" + item.id + ")"
                        ]);

                    } else {

                        options = records.map(item => [

                            item.id,

                            (item.name || item.email) +
                            " (#" + item.id + ")"
                        ]);
                    }

                } else {

                    options = definition.values.map(value => [

                        value,

                        value.replaceAll("_", " ")
                    ]);
                }

                for (const [value, text] of options) {

                    input.append(

                        new Option(text, value)
                    );
                }

            } else {

                input = el(

                    definition.type === "textarea"

                        ? "textarea"

                        : "input"
                );

                if (definition.type !== "textarea") {

                    input.type = definition.type;
                }

                for (const property of [

                    "min",

                    "max",

                    "maxLength",

                    "pattern"

                ]) {

                    if (definition[property] != null) {

                        input[property] =
                            definition[property];
                    }
                }

                if (definition.type === "number") {

                    input.step = "1";
                }

                if (definition.type === "password") {

                    input.minLength = 12;

                    input.autocomplete = "new-password";
                }

                if (definition.type === "date") {

                    const now = new Date();

                    const localDate = new Date(

                        now.getTime() -

                        now.getTimezoneOffset() * 60000
                    );

                    input.max = localDate

                        .toISOString()

                        .slice(0, 10);

                    input.value = input.max;
                }
            }


            // Ignore outdated modal requests

            if (

                version !== modalVersion ||

                !$("modal").open

            ) {

                return;
            }

            input.name = definition.key;

            input.required = true;

            if (
                record &&
                record[definition.key] != null
            ) {

                const value = String(
                    record[definition.key]
                );

                if (

                    input.tagName === "SELECT" &&

                    !Array.from(input.options)

                        .some(option => option.value === value)

                ) {

                    input.append(

                        new Option(value, value)
                    );
                }

                input.value = value;
            }

            label.append(input);

            formFields.append(label);
        }


        // Save operation

        submitAction = async () => {

            const body = {};

            fields.forEach(definition => {

                const input = $("editor")

                    .elements

                    .namedItem(definition.key);

                const value = input.value;

                body[definition.key] =

                    definition.type === "number" ||

                    definition.source

                        ? Number(value)

                        : definition.type === "password"

                            ? value

                            : value.trim();
            });


            // Validate marks before submitting

            if (

                key === "marks" &&

                body.obtainedMarks > body.maximumMarks

            ) {

                throw new Error(

                    "Obtained marks cannot exceed maximum marks."
                );
            }


            // Create user account

            if (override) {

                await API.post(

                    override.endpoint,

                    body
                );


                // Update existing record

            } else if (record) {

                const endpoint =

                    path(key) + "/" + record.id;

                if (module.editFields) {

                    await API.patch(endpoint, body);

                } else {

                    await API.put(endpoint, body);
                }


                // Create new record

            } else {

                await API.post(path(key), body);
            }
        };

        $("editor").afterSave = onSaved;

        $("save").disabled = false;

    } catch (error) {

        if (version === modalVersion) {

            $("formError").textContent = error.message;
        }
    }
}


/* ==================================
   DELETE AND STATUS OPERATIONS
================================== */

async function mutate(action, message, reload) {

    try {

        await action();

    } catch (error) {

        notify(error.message, true);

        return;
    }

    notify(message);

    try {

        await reload();

    } catch (error) {

        notify(

            "Operation completed, but refresh failed: " +
            error.message,

            true
        );
    }
}


/* ==================================
   ADMIN MODULE VIEW
   Search, Pagination and CRUD
================================== */

async function moduleView(root, key) {

    const module = config[key];

    const heading = pageHeading(

        module.title,

        "Manage campus " +

        module.title.toLowerCase() +

        " and academic records."
    );

    root.append(heading);

    const container = panel();

    root.append(container);

    let rows = [];

    let page = 0;

    let courseId = null;

    let reloadVersion = 0;

    const pageSize = 10;


    // Search toolbar

    const toolbar = el(
        "div",
        null,
        "toolbar"
    );

    const search = el(
        "input",
        null,
        "search"
    );

    search.type = "search";

    search.placeholder = "Search records...";

    search.setAttribute(

        "aria-label",

        "Search records"
    );

    toolbar.append(search);


    // Course filter for attendance and marks

    if (module.scoped) {

        const courseSelect = el("select");

        courseSelect.setAttribute(

            "aria-label",

            "Select course"
        );

        courseSelect.append(

            new Option("Select a course", "")
        );

        const courses = await all("/courses");

        courses.forEach(course => {

            courseSelect.append(

                new Option(

                    course.name +

                    " (#" + course.id + ")",

                    course.id
                )
            );
        });

        toolbar.append(courseSelect);

        courseSelect.addEventListener(

            "change",

            async () => {

                courseId = courseSelect.value;

                rows = [];

                page = 0;

                draw();

                try {

                    await reload();

                } catch (error) {

                    notify(error.message, true);
                }
            }
        );
    }

    container.append(toolbar);


    // Add record button

    if (module.crud || module.create) {

        heading.append(

            button(

                "+ Add Record",

                () => {

                    if (module.scoped && !courseId) {

                        notify(

                            "Please select a course first.",

                            true
                        );

                        return;
                    }

                    openEditor(

                        key,

                        null,

                        null,

                        courseId,

                        reload
                    );
                },

                "primary"
            )
        );
    }


    // Student and Faculty account creation

    if (key === "users") {

        ["student", "faculty"].forEach(role => {

            heading.append(

                button(

                    "+ " + formatTitle(role) + " Account",

                    () => openEditor(

                        key,

                        null,

                        {

                            title:

                                "Create " + role + " account",

                            endpoint:

                                "/users/" + role,

                            fields: [

                                reference(

                                    role + "Id",

                                    formatTitle(role),

                                    role === "student"

                                        ? "students"

                                        : "faculty"
                                ),

                                field(

                                    "password",

                                    "Temporary password",

                                    "password",

                                    { maxLength: 72 }
                                )
                            ]
                        },

                        null,

                        reload
                    ),

                    "primary"
                )
            );
        });
    }

    const tableArea = el("div");

    container.append(tableArea);


    // Row actions

    function rowActions(record) {

        const actions = [];

        if (module.crud || module.editFields) {

            actions.push(

                button(

                    "Edit",

                    () => openEditor(

                        key,

                        record,

                        null,

                        courseId,

                        reload
                    )
                )
            );
        }

        if (module.crud) {

            actions.push(

                button(

                    "Delete",

                    () => {

                        if (confirm(

                            "Delete this record? " +

                            "This action cannot be undone."

                        )) {

                            mutate(

                                () => API.delete(

                                    path(key) + "/" + record.id
                                ),

                                "Record deleted successfully.",

                                reload
                            );
                        }
                    },

                    "danger"
                )
            );
        }


        // Enrollment cancellation and reactivation

        if (

            key === "enrollments" &&

            record.status !== "COMPLETED"

        ) {

            const cancel =

                record.status === "ENROLLED";

            const action = cancel

                ? "cancel"

                : "reactivate";

            actions.push(

                button(

                    formatTitle(action),

                    () => {

                        if (confirm(

                            formatTitle(action) +

                            " this enrollment?"

                        )) {

                            mutate(

                                () => API.patch(

                                    "/enrollments/" +

                                    record.id +

                                    "/" +

                                    action
                                ),

                                "Enrollment updated successfully.",

                                reload
                            );
                        }
                    }
                )
            );
        }

        return actions;
    }


    // Render table and pagination

    function draw() {

        const query = search.value

            .trim()

            .toLowerCase();

        const filtered = rows.filter(record =>

            module.columns.some(column =>

                String(record[column] ?? "")

                    .toLowerCase()

                    .includes(query)
            )
        );

        const totalPages = Math.max(

            1,

            Math.ceil(filtered.length / pageSize)
        );

        page = Math.min(

            Math.max(page, 0),

            totalPages - 1
        );

        const visibleRows = filtered.slice(

            page * pageSize,

            page * pageSize + pageSize
        );

        const hasActions =

            module.crud ||

            module.editFields ||

            key === "enrollments";

        const table = createTable(

            visibleRows,

            module.columns,

            hasActions ? rowActions : null
        );

        const pagination = el(

            "div",

            null,

            "pager"
        );

        const controls = el("div");

        const previous = button(

            "Previous",

            () => {

                page--;

                draw();
            }
        );

        const next = button(

            "Next",

            () => {

                page++;

                draw();
            }
        );

        previous.disabled = page === 0;

        next.disabled = page >= totalPages - 1;

        controls.append(previous, next);

        pagination.append(

            el(

                "span",

                filtered.length +

                " records · Page " +

                (page + 1) +

                " of " +

                totalPages,

                "muted"
            ),

            controls
        );

        tableArea.replaceChildren(

            table,

            pagination
        );
    }


    // Reload module records

    async function reload() {

        const requestVersion = ++reloadVersion;

        const selectedCourse = courseId;

        let data;

        if (module.scoped) {

            data = selectedCourse

                ? await all(

                    path(key) +

                    "/course/" +

                    selectedCourse
                )

                : [];

        } else {

            data = await all(path(key));
        }

        if (

            requestVersion !== reloadVersion ||

            selectedCourse !== courseId

        ) {

            return;
        }

        rows = data;

        draw();
    }


    // Search event

    search.addEventListener("input", () => {

        page = 0;

        draw();
    });

    await reload();
}


/* ==================================
   ADMIN MODULE NAVIGATION
================================== */

async function navigate(key) {

    if (currentUser?.role !== "ADMIN") {

        return;
    }

    if (key !== "overview" && !config[key]) {

        return;
    }

    activeModule = key;

    const version = ++navigationVersion;

    closeNav();

    $("nav")

        .querySelectorAll("button")

        .forEach(btn => {

            btn.classList.toggle(

                "active",

                btn.dataset.key === key
            );
        });

    $("crumb").textContent =

        "Workspace / " +

        (config[key]?.title || "Overview");

    $("content").replaceChildren(

        el("p", "Loading records...", "muted")
    );

    const root = el("div");

    try {

        if (key === "overview") {

            await overview(root);

        } else {

            await moduleView(root, key);
        }

        if (version === navigationVersion) {

            $("content").replaceChildren(root);
        }

    } catch (error) {

        if (version === navigationVersion) {

            $("content").replaceChildren(

                el("p", error.message, "empty"),

                button("Retry", () => navigate(key))
            );
        }
    }
}


/* ==================================
   MODAL FORM SUBMISSION
================================== */

$("editor").addEventListener(

    "submit",

    async event => {

        event.preventDefault();

        if (saving || !submitAction) {

            return;
        }

        saving = true;

        $("save").disabled = true;

        $("close").disabled = true;

        $("cancel").disabled = true;

        $("save").textContent = "Saving...";

        $("formError").textContent = "";

        try {

            await submitAction();

            const reload = $("editor").afterSave;

            $("modal").close();

            notify("Record saved successfully.");

            try {

                if (reload) {

                    await reload();

                } else {

                    await navigate(activeModule);
                }

            } catch (error) {

                notify(

                    "Record saved, but refresh failed: " +

                    error.message,

                    true
                );
            }

        } catch (error) {

            $("formError").textContent =

                error.message +

                "\n" +

                Object.values(

                    error.validationErrors || {}

                ).join("\n");

        } finally {

            saving = false;

            $("save").disabled = false;

            $("close").disabled = false;

            $("cancel").disabled = false;

            $("save").textContent = "Save Record";
        }
    }
);


/* ==================================
   MODAL EVENT HANDLERS
================================== */

function closeModal() {

    if (!saving) {

        $("modal").close();
    }
}

$("close").onclick = closeModal;

$("cancel").onclick = closeModal;

$("modal").addEventListener("cancel", event => {

    if (saving) {

        event.preventDefault();
    }
});

$("modal").addEventListener("close", () => {

    modalVersion++;

    submitAction = null;

    $("editor").afterSave = null;

    $("fields").replaceChildren();
});


/* ==================================
   LOGOUT
================================== */

$("logout").onclick = () => {

    API.logout();
};


/* ==================================
   REFRESH DASHBOARD
================================== */

$("refresh").onclick = () => {

    navigate(activeModule);
};


/* ==================================
   RESPONSIVE MOBILE SIDEBAR
================================== */

$("menu").onclick = () => {

    const open = $("sidebar")

        .classList

        .toggle("open");

    $("shade").hidden = !open;

    $("menu").setAttribute(

        "aria-expanded",

        String(open)
    );
};

$("shade").onclick = closeNav;


/* ==================================
   APPLICATION INITIALIZATION

   UPDATED ROLE-BASED DASHBOARD
================================== */

async function init() {

    try {

        // Retrieve authenticated user from backend

        currentUser = await API.getCurrentUser();


        // Display authenticated user information

        $("identity").textContent =

            currentUser.email;

        $("role").textContent =

            currentUser.role;

        $("avatar").textContent =

            currentUser.role.charAt(0);


        // Display current date

        $("date").textContent =

            new Date().toLocaleDateString(

                "en-IN",

                {

                    day: "numeric",

                    month: "short",

                    year: "numeric"
                }
            );


        // Initialize role-based dashboard

        switch (currentUser.role) {

            case "ADMIN":

                buildNavigation();

                await navigate("overview");

                break;


            case "FACULTY":

            case "STUDENT":

                if (typeof Portal === "undefined") {

                    throw new Error(

                        "Portal script is not loaded."
                    );
                }

                await Portal.init(currentUser);

                break;


            default:

                throw new Error(

                    "Unsupported account role."
                );
        }

    } catch (error) {

        $("content").replaceChildren(

            el(

                "p",

                error.message,

                "empty"
            ),

            button(

                "Return to Login",

                () => API.logout()
            )
        );
    }
}


/* ==================================
   START APPLICATION
================================== */

init();