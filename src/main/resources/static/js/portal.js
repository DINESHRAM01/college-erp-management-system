"use strict";

const Portal = (() => {

    /* ==================================
       PORTAL STATE
    ================================== */

    let user = null;

    let activePage = "overview";

    let selectedCourseId = "";

    let version = 0;

    let submitting = false;


    /* ==================================
       ROLE-BASED NAVIGATION
    ================================== */

    const facultyPages = [

        ["overview", "Overview", "overview"],

        ["profile", "My Profile", "faculty"],

        ["courses", "My Courses", "courses"],

        ["students", "Students", "students"],

        ["attendance", "Attendance", "attendance"],

        ["marks", "Marks", "marks"],

        ["announcements", "Announcements", "announcements"]
    ];

    const studentPages = [

        ["overview", "Overview", "overview"],

        ["profile", "My Profile", "students"],

        ["courses", "My Courses", "courses"],

        ["enrollments", "My Enrollments", "enrollments"],

        ["attendance", "My Attendance", "attendance"],

        ["marks", "Exam Results", "marks"],

        ["announcements", "Announcements", "announcements"]
    ];


    function isFaculty() {

        return user.role === "FACULTY";
    }


    function basePath() {

        return isFaculty()

            ? "/faculty/me"

            : "/student/me";
    }


    function getPages() {

        return isFaculty()

            ? facultyPages

            : studentPages;
    }


    /* ==================================
       COMMON UI HELPERS
    ================================== */

    function hero(title, description) {

        const node = el("section", null, "hero");

        node.append(

            el(
                "div",
                user.role + " PORTAL",
                "eyebrow"
            ),

            el("h1", title),

            el("p", description)
        );

        return node;
    }


    function stat(label, value, iconName, page) {

        const node = button(

            "",

            () => navigate(page),

            "stat"
        );

        const symbol = icon(iconName);

        symbol.className = "stat-icon";

        node.append(

            symbol,

            el("span", label, "muted"),

            el("strong", value ?? "—")
        );

        return node;
    }


    function detail(label, value) {

        const node = el(
            "div",
            null,
            "detail-item"
        );

        node.append(

            el("small", label),

            el("strong", value ?? "—")
        );

        return node;
    }


    function errorMessage(message) {

        return el("p", message, "empty");
    }


    /* ==================================
       SEARCHABLE DATA TABLE
    ================================== */

    function searchableTable(

        records,

        columns,

        actions = null

    ) {

        const container = el("div");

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

        const tableArea = el("div");

        let page = 0;

        const pageSize = 10;


        function draw() {

            const query = search.value

                .trim()

                .toLowerCase();

            const filtered = records.filter(record =>

                columns.some(column =>

                    String(record[column] ?? "")

                        .toLowerCase()

                        .includes(query)
                )
            );

            const totalPages = Math.max(

                1,

                Math.ceil(filtered.length / pageSize)
            );

            page = Math.min(page, totalPages - 1);

            const visible = filtered.slice(

                page * pageSize,

                (page + 1) * pageSize
            );

            const pager = el(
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

            pager.append(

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

                createTable(
                    visible,
                    columns,
                    actions
                ),

                pager
            );
        }

        search.addEventListener("input", () => {

            page = 0;

            draw();
        });

        container.append(toolbar, tableArea);

        draw();

        return container;
    }


    /* ==================================
       COURSE CARDS
    ================================== */

    function courseCards(courses) {

        const grid = el(
            "div",
            null,
            "portal-grid"
        );

        courses.forEach(course => {

            const card = el(
                "article",
                null,
                "course-card"
            );

            const symbol = icon("courses");

            symbol.className = "course-symbol";

            const meta = el(
                "div",
                null,
                "course-meta"
            );

            meta.append(

                el("span", course.courseCode),

                el(
                    "span",
                    course.credits + " Credits"
                ),

                el(
                    "span",
                    "Semester " + course.semester
                )
            );

            card.append(

                symbol,

                el("h3", course.courseName),

                meta
            );

            if (course.departmentName) {

                card.append(

                    el(
                        "p",
                        course.departmentName,
                        "muted"
                    )
                );
            }

            if (isFaculty()) {

                card.append(

                    button(

                        "View Students",

                        () => {

                            selectedCourseId =
                                String(course.courseId);

                            navigate("students");
                        },

                        "primary"
                    )
                );

            } else {

                card.append(

                    button(

                        "View Attendance",

                        () => {

                            selectedCourseId =
                                String(course.courseId);

                            navigate("attendance");
                        }
                    )
                );
            }

            grid.append(card);
        });

        if (courses.length === 0) {

            grid.append(

                errorMessage(
                    "No courses available."
                )
            );
        }

        return grid;
    }


    /* ==================================
       ATTENDANCE CALCULATION
    ================================== */

    function attendanceStats(records) {

        const total = records.length;

        const present = records.filter(

            item => item.status === "PRESENT"

        ).length;

        const absent = records.filter(

            item => item.status === "ABSENT"

        ).length;

        const percentage = total === 0

            ? null

            : (present / total * 100).toFixed(1);

        return {

            total,

            present,

            absent,

            percentage
        };
    }


    function attendanceSummary(records) {

        const data = attendanceStats(records);

        const container = el(
            "div",
            null,
            "attendance-summary"
        );

        const values = [

            ["Total Classes", data.total, ""],

            ["Present", data.present, "text-success"],

            ["Absent", data.absent, "text-danger"],

            [
                "Attendance",

                data.percentage === null

                    ? "—"

                    : data.percentage + "%",

                "text-primary"
            ]
        ];

        values.forEach(([label, value, color]) => {

            const node = el(
                "div",
                null,
                "summary-item"
            );

            node.append(

                el("small", label),

                el("strong", value, color)
            );

            container.append(node);
        });

        return container;
    }


    /* ==================================
       DASHBOARD OVERVIEW
    ================================== */

    async function overview(root) {

        const dashboard = await API.get(

            basePath() + "/dashboard"
        );

        const profile = dashboard.profile;

        root.append(

            hero(

                "Welcome back, " + profile.name + "!",

                isFaculty()

                    ? "Manage your courses and student performance."

                    : "Track your academic journey in one place."
            )
        );

        const stats = el(
            "div",
            null,
            "stats"
        );

        if (isFaculty()) {

            stats.append(

                stat(

                    "Assigned Courses",

                    dashboard.assignedCourses,

                    "courses",

                    "courses"
                ),

                stat(

                    "Active Enrollments",

                    dashboard.activeEnrollments,

                    "enrollments",

                    "students"
                ),

                stat(

                    "Unique Students",

                    dashboard.uniqueStudents,

                    "students",

                    "students"
                )
            );

        } else {

            const attendanceResult =

                await Promise.allSettled([

                    all("/attendance/me")
                ]);

            let percentage = "Unavailable";

            if (
                attendanceResult[0].status ===
                "fulfilled"
            ) {

                const summary = attendanceStats(

                    attendanceResult[0].value
                );

                percentage = summary.percentage === null

                    ? "—"

                    : summary.percentage + "%";
            }

            stats.append(

                stat(

                    "Active Courses",

                    dashboard.activeCourses,

                    "courses",

                    "courses"
                ),

                stat(

                    "Total Enrollments",

                    dashboard.totalEnrollments,

                    "enrollments",

                    "enrollments"
                ),

                stat(

                    "Completed Courses",

                    dashboard.completedCourses,

                    "marks",

                    "enrollments"
                ),

                stat(

                    "Attendance",

                    percentage,

                    "attendance",

                    "attendance"
                )
            );
        }

        root.append(stats);


        // Courses and announcements

        const results = await Promise.allSettled([

            all(basePath() + "/courses"),

            all("/announcements")
        ]);

        root.append(

            pageHeading(

                "My Courses",

                "Your current academic courses."
            )
        );

        if (results[0].status === "fulfilled") {

            root.append(

                courseCards(results[0].value)
            );

        } else {

            root.append(

                errorMessage(
                    "Unable to load courses."
                )
            );
        }

        const announcements = panel(
            "Latest Announcements"
        );

        if (results[1].status === "fulfilled") {

            const latest = [...results[1].value]

                .sort((a, b) =>

                    new Date(b.createdAt) -

                    new Date(a.createdAt)
                )

                .slice(0, 3);

            renderAnnouncements(
                announcements,
                latest
            );

        } else {

            announcements.append(

                errorMessage(
                    "Unable to load announcements."
                )
            );
        }

        root.append(announcements);
    }


    /* ==================================
       PERSONAL PROFILE
    ================================== */

    async function profilePage(root) {

        const profile = await API.get(

            basePath() + "/profile"
        );

        root.append(

            pageHeading(

                "My Profile",

                "View your personal and academic information."
            )
        );

        const card = el(
            "section",
            null,
            "profile-card"
        );

        const cover = el(
            "div",
            null,
            "profile-cover"
        );

        const body = el(
            "div",
            null,
            "profile-body"
        );

        const initials = profile.name

            .split(/\s+/)

            .filter(Boolean)

            .slice(0, 2)

            .map(word => word[0])

            .join("")

            .toUpperCase();

        body.append(

            el(
                "div",
                initials,
                "profile-avatar"
            ),

            el("h2", profile.name),

            el("span", user.role, "pill")
        );

        const details = el(
            "div",
            null,
            "profile-details"
        );

        details.append(

            detail("Full Name", profile.name),

            detail("Email Address", profile.email),

            detail("Department", profile.departmentName),

            detail("Department Code", profile.departmentCode)
        );

        if (isFaculty()) {

            details.append(

                detail(
                    "Employee Code",
                    profile.employeeCode
                ),

                detail(
                    "Designation",

                    profile.designation
                        ?.replaceAll("_", " ")
                ),

                detail(
                    "Phone Number",
                    profile.phoneNumber
                )
            );

        } else {

            details.append(

                detail(
                    "Register Number",
                    profile.registerNumber
                ),

                detail(
                    "Academic Year",
                    profile.year
                )
            );
        }

        body.append(details);

        card.append(cover, body);

        root.append(card);
    }


    /* ==================================
       MY COURSES
    ================================== */

    async function coursesPage(root) {

        const courses = await all(

            basePath() + "/courses"
        );

        root.append(

            pageHeading(

                "My Courses",

                isFaculty()

                    ? "View your assigned courses."

                    : "View your currently enrolled courses."
            ),

            courseCards(courses)
        );
    }


    /* ==================================
       STUDENT ENROLLMENTS
    ================================== */

    async function enrollmentsPage(root) {

        const records = await all(

            "/student/me/enrollments"
        );

        root.append(

            pageHeading(

                "My Enrollments",

                "View your complete enrollment history."
            )
        );

        const container = panel();

        container.append(

            searchableTable(records, [

                "courseName",

                "courseCode",

                "enrollmentDate",

                "status"
            ])
        );

        root.append(container);
    }


    /* ==================================
       COURSE SELECTION
    ================================== */

    function courseSelector(courses, onChange) {

        const select = el("select");

        select.setAttribute(

            "aria-label",

            "Select course"
        );

        select.append(

            new Option("Select a course", "")
        );

        courses.forEach(course => {

            select.append(

                new Option(

                    course.courseName +

                    " (" + course.courseCode + ")",

                    course.courseId
                )
            );
        });

        const valid = courses.some(course =>

            String(course.courseId) ===

            selectedCourseId
        );

        select.value = valid

            ? selectedCourseId

            : "";

        selectedCourseId = select.value;

        select.addEventListener("change", () => {

            selectedCourseId = select.value;

            onChange();
        });

        return select;
    }


    /* ==================================
       FACULTY STUDENT LIST
    ================================== */

    async function studentsPage(root) {

        const courses = await all(

            "/faculty/me/courses"
        );

        root.append(

            pageHeading(

                "Course Students",

                "View students enrolled in your assigned courses."
            )
        );

        const container = panel();

        const toolbar = el(
            "div",
            null,
            "portal-toolbar"
        );

        const selector = courseSelector(

            courses,

            () => navigate("students")
        );

        toolbar.append(selector);

        container.append(toolbar);

        if (!selectedCourseId) {

            container.append(

                errorMessage(
                    "Select a course to view students."
                )
            );

        } else {

            const records = await all(

                "/faculty/me/courses/" +

                selectedCourseId +

                "/students"
            );

            container.append(

                searchableTable(records, [

                    "studentName",

                    "registerNumber",

                    "year",

                    "enrollmentDate"
                ])
            );
        }

        root.append(container);
    }


    /* ==================================
       FACULTY ATTENDANCE AND MARKS FORM
    ================================== */

    async function academicEditor(

        key,

        courseId,

        record = null

    ) {

        const isAttendance = key === "attendance";

        const students = record

            ? []

            : await all(

                "/faculty/me/courses/" +

                courseId +

                "/students"
            );

        if (!record && students.length === 0) {

            notify(

                "No active students in this course.",

                true
            );

            return;
        }

        if (activePage !== key || selectedCourseId !== courseId) {

            return;
        }

        const dialog = el("dialog");

        const form = el("form");

        form.style.padding = "24px";

        const heading = el(
            "div",
            null,
            "modal-head"
        );

        heading.append(

            el(

                "h2",

                (record ? "Update " : "Add ") +

                (isAttendance ? "Attendance" : "Marks")
            )
        );

        const close = button(

            "×",

            () => {

                if (!submitting) {

                    dialog.close();
                }
            }
        );

        heading.append(close);

        const fields = el("div");

        fields.style.display = "grid";

        fields.style.gap = "14px";


        // Generate form fields

        function addField(labelText, input) {

            const label = el(
                "label",
                labelText
            );

            label.style.display = "grid";

            label.style.gap = "6px";

            label.style.fontWeight = "600";

            input.required = true;

            label.append(input);

            fields.append(label);

            return input;
        }


        function selectField(label, name, values) {

            const input = el("select");

            input.name = name;

            input.append(

                new Option("Select " + label, "")
            );

            values.forEach(([value, text]) => {

                input.append(

                    new Option(text, value)
                );
            });

            return addField(label, input);
        }


        function inputField(label, name, type) {

            const input = el("input");

            input.name = name;

            input.type = type;

            return addField(label, input);
        }


        // Student selection only when creating

        if (!record) {

            selectField(

                "Student",

                "enrollmentId",

                students.map(student => [

                    student.enrollmentId,

                    student.studentName +

                    " (" + student.registerNumber + ")"
                ])
            );
        }


        // Attendance form

        if (isAttendance) {

            if (!record) {

                const date = inputField(

                    "Attendance Date",

                    "attendanceDate",

                    "date"
                );

                const now = new Date();

                const today = new Date(

                    now.getTime() -

                    now.getTimezoneOffset() * 60000

                ).toISOString().slice(0, 10);

                date.value = today;

                date.max = today;
            }

            const status = selectField(

                "Attendance Status",

                "status",

                [

                    ["PRESENT", "Present"],

                    ["ABSENT", "Absent"]
                ]
            );

            status.value = record?.status || "PRESENT";

        } else {

            // Marks form

            if (!record) {

                selectField(

                    "Exam Type",

                    "examType",

                    [

                        ["INTERNAL_1", "Internal 1"],

                        ["INTERNAL_2", "Internal 2"],

                        ["SEMESTER", "Semester Exam"]
                    ]
                );
            }

            const obtained = inputField(

                "Obtained Marks",

                "obtainedMarks",

                "number"
            );

            obtained.min = 0;

            obtained.max = 100;

            obtained.step = "any";

            obtained.value =

                record?.obtainedMarks ?? "";

            const maximum = inputField(

                "Maximum Marks",

                "maximumMarks",

                "number"
            );

            maximum.min = 1;

            maximum.max = 100;

            maximum.step = "any";

            maximum.value =

                record?.maximumMarks ?? 100;
        }

        const error = el(
            "p",
            "",
            "text-danger"
        );

        error.style.marginTop = "12px";

        error.setAttribute("role", "alert");

        const footer = el(
            "div",
            null,
            "modal-foot"
        );

        const cancel = button(

            "Cancel",

            () => {

                if (!submitting) {

                    dialog.close();
                }
            }
        );

        const save = el(
            "button",
            "Save Record",
            "primary"
        );

        save.type = "submit";

        footer.append(cancel, save);

        form.append(

            heading,

            fields,

            error,

            footer
        );

        dialog.append(form);

        document.body.append(dialog);


        // Submit to backend

        form.addEventListener(

            "submit",

            async event => {

                event.preventDefault();

                if (submitting) return;

                const data = new FormData(form);

                const body = {};

                if (!record) {

                    body.enrollmentId = Number(

                        data.get("enrollmentId")
                    );
                }

                if (isAttendance) {

                    body.status = data.get("status");

                    if (!record) {

                        body.attendanceDate =

                            data.get("attendanceDate");
                    }

                } else {

                    if (!record) {

                        body.examType =

                            data.get("examType");
                    }

                    body.obtainedMarks = Number(

                        data.get("obtainedMarks")
                    );

                    body.maximumMarks = Number(

                        data.get("maximumMarks")
                    );

                    if (

                        body.obtainedMarks >

                        body.maximumMarks

                    ) {

                        error.textContent =

                            "Obtained marks cannot exceed maximum marks.";

                        return;
                    }
                }

                submitting = true;

                save.disabled = true;

                cancel.disabled = true;

                close.disabled = true;

                save.textContent = "Saving...";

                error.textContent = "";

                try {

                    if (record) {

                        await API.patch(

                            "/" + key + "/" + record.id,

                            body
                        );

                    } else {

                        await API.post(

                            "/" + key,

                            body
                        );
                    }

                    dialog.close();

                    notify(

                        "Record saved successfully."
                    );

                    await navigate(key);

                } catch (err) {

                    error.textContent =

                        err.message;

                } finally {

                    submitting = false;

                    save.disabled = false;

                    cancel.disabled = false;

                    close.disabled = false;

                    save.textContent = "Save Record";
                }
            }
        );

        dialog.addEventListener("cancel", event => {

            if (submitting) {

                event.preventDefault();
            }
        });

        dialog.addEventListener("close", () => {

            dialog.remove();
        });

        dialog.showModal();
    }


    /* ==================================
       FACULTY ACADEMIC MANAGEMENT
    ================================== */

    async function facultyAcademicPage(root, key) {

        const isAttendance = key === "attendance";

        const title = isAttendance

            ? "Attendance Management"

            : "Marks Management";

        const heading = pageHeading(

            title,

            "Manage academic records for your assigned courses."
        );

        root.append(heading);

        const courses = await all(

            "/faculty/me/courses"
        );

        const container = panel();

        const toolbar = el(
            "div",
            null,
            "portal-toolbar"
        );

        const selector = courseSelector(

            courses,

            () => navigate(key)
        );

        toolbar.append(selector);

        container.append(toolbar);

        if (!selectedCourseId) {

            container.append(

                errorMessage(
                    "Select a course to manage records."
                )
            );

            root.append(container);

            return;
        }

        const courseId = selectedCourseId;

        const records = await all(

            "/" + key + "/course/" + courseId
        );

        heading.append(

            button(

                isAttendance

                    ? "+ Mark Attendance"

                    : "+ Enter Marks",

                () => academicEditor(

                    key,

                    courseId

                ).catch(error =>

                    notify(error.message, true)
                ),

                "primary"
            )
        );

        const columns = isAttendance

            ? [

                "studentName",

                "attendanceDate",

                "status"
            ]

            : [

                "studentName",

                "examType",

                "obtainedMarks",

                "maximumMarks",

                "percentage",

                "grade",

                "result"
            ];

        container.append(

            searchableTable(

                records,

                columns,

                record => [

                    button(

                        "Edit",

                        () => academicEditor(

                            key,

                            courseId,

                            record

                        ).catch(error =>

                            notify(error.message, true)
                        )
                    )
                ]
            )
        );

        root.append(container);
    }


    /* ==================================
       STUDENT ATTENDANCE
    ================================== */

    async function studentAttendancePage(root) {

        root.append(

            pageHeading(

                "My Attendance",

                "Monitor your attendance across academic courses."
            )
        );

        const records = await all(

            "/attendance/me"
        );

        const courses = await all(

            "/student/me/courses"
        );

        const container = panel();

        const toolbar = el(
            "div",
            null,
            "portal-toolbar"
        );

        const selector = courseSelector(

            courses,

            () => navigate("attendance")
        );

        selector.options[0].text = "All Courses";

        toolbar.append(selector);

        container.append(toolbar);

        const filtered = selectedCourseId

            ? records.filter(record =>

                String(record.courseId) ===

                selectedCourseId
            )

            : records;

        container.append(

            attendanceSummary(filtered),

            searchableTable(filtered, [

                "courseName",

                "attendanceDate",

                "status"
            ])
        );

        root.append(container);
    }


    /* ==================================
       STUDENT EXAM RESULTS
    ================================== */

    async function studentMarksPage(root) {

        root.append(

            pageHeading(

                "My Exam Results",

                "Track your marks, grades and academic performance."
            )
        );

        const records = await all(

            "/marks/me"
        );

        const performance = panel(

            "Exam Performance"
        );

        performance.classList.add(

            "portal-section"
        );

        records.forEach(record => {

            const maximum = Number(

                record.maximumMarks
            );

            const obtained = Number(

                record.obtainedMarks
            );

            const percentage = maximum > 0

                ? Math.max(

                    0,

                    Math.min(

                        100,

                        obtained / maximum * 100
                    )
                )

                : 0;

            const item = el(
                "div",
                null,
                "performance-item"
            );

            const heading = el(
                "div",
                null,
                "performance-heading"
            );

            heading.append(

                el(

                    "span",

                    record.courseName +

                    " — " +

                    String(record.examType)

                        .replaceAll("_", " ")
                ),

                el(

                    "strong",

                    percentage.toFixed(1) + "%"
                )
            );

            const track = el(

                "div",

                null,

                "performance-track"
            );

            const fill = el(

                "div",

                null,

                "performance-fill"
            );

            fill.style.width = percentage + "%";

            track.append(fill);

            item.append(heading, track);

            performance.append(item);
        });

        if (records.length === 0) {

            performance.append(

                errorMessage(
                    "No exam results published yet."
                )
            );
        }

        const table = panel("Detailed Results");

        table.append(

            searchableTable(records, [

                "courseName",

                "examType",

                "obtainedMarks",

                "maximumMarks",

                "percentage",

                "grade",

                "result"
            ])
        );

        root.append(performance, table);
    }


    /* ==================================
       ANNOUNCEMENTS
    ================================== */

    function renderAnnouncements(root, records) {

        records.forEach(record => {

            const card = el(
                "article",
                null,
                "announcement-card"
            );

            const meta = el(
                "div",
                null,
                "announcement-meta"
            );

            const date = record.createdAt

                ? new Date(

                    record.createdAt

                ).toLocaleString("en-IN")

                : "Date unavailable";

            meta.append(

                el("span", date),

                el(

                    "span",

                    "Posted by: " +

                    (record.postedBy || "Administration")
                )
            );

            card.append(

                el("h3", record.title),

                el("p", record.message),

                meta
            );

            root.append(card);
        });

        if (records.length === 0) {

            root.append(

                errorMessage(
                    "No announcements available."
                )
            );
        }
    }


    async function announcementsPage(root) {

        root.append(

            pageHeading(

                "Announcements",

                "Stay updated with important campus information."
            )
        );

        const records = await all(

            "/announcements"
        );

        records.sort((a, b) =>

            new Date(b.createdAt) -

            new Date(a.createdAt)
        );

        renderAnnouncements(root, records);
    }


    /* ==================================
       PORTAL NAVIGATION
    ================================== */

    async function navigate(page) {

        const allowed = getPages().some(

            item => item[0] === page
        );

        if (!allowed) return;

        activePage = page;

        const requestVersion = ++version;

        closeNav();

        $("nav")

            .querySelectorAll("button")

            .forEach(btn => {

                btn.classList.toggle(

                    "active",

                    btn.dataset.key === page
                );
            });

        const title = getPages().find(

            item => item[0] === page
        )[1];

        $("crumb").textContent =

            user.role + " / " + title;

        $("content").replaceChildren(

            el(

                "p",

                "Loading workspace...",

                "muted"
            )
        );

        const root = el("div");

        try {

            switch (page) {

                case "overview":

                    await overview(root);

                    break;

                case "profile":

                    await profilePage(root);

                    break;

                case "courses":

                    await coursesPage(root);

                    break;

                case "students":

                    await studentsPage(root);

                    break;

                case "enrollments":

                    await enrollmentsPage(root);

                    break;

                case "attendance":

                    if (isFaculty()) {

                        await facultyAcademicPage(

                            root,

                            "attendance"
                        );

                    } else {

                        await studentAttendancePage(root);
                    }

                    break;

                case "marks":

                    if (isFaculty()) {

                        await facultyAcademicPage(

                            root,

                            "marks"
                        );

                    } else {

                        await studentMarksPage(root);
                    }

                    break;

                case "announcements":

                    await announcementsPage(root);

                    break;
            }

            if (requestVersion === version) {

                $("content").replaceChildren(root);
            }

        } catch (error) {

            if (requestVersion === version) {

                $("content").replaceChildren(

                    errorMessage(error.message),

                    button(

                        "Retry",

                        () => navigate(page)
                    )
                );
            }
        }
    }


    /* ==================================
       INITIALIZE FACULTY / STUDENT PORTAL
    ================================== */

    async function init(authenticatedUser) {

        user = authenticatedUser;

        if (

            user.role !== "FACULTY" &&

            user.role !== "STUDENT"

        ) {

            throw new Error(

                "Unsupported portal role."
            );
        }

        $("nav").replaceChildren();

        $("nav").append(

            el(

                "p",

                user.role + " WORKSPACE"
            )
        );

        getPages().forEach(

            ([key, label, iconName]) => {

                const btn = button(

                    "",

                    () => navigate(key)
                );

                btn.dataset.key = key;

                const symbol = icon(iconName);

                symbol.className = "navicon";

                btn.append(

                    symbol,

                    el("span", label)
                );

                $("nav").append(btn);
            }
        );

        $("refresh").hidden = false;

        $("refresh").onclick = () => {

            navigate(activePage);
        };

        await navigate("overview");
    }


    return {

        init
    };

})();