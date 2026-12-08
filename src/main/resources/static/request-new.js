const form = document.querySelector("#request-form");
const token = sessionStorage.getItem("sessionToken");
const editId = new URLSearchParams(location.search).get("id");
// Отдельный черновик для сессии и редактируемой заявки
const draftKey = "request-draft:" + token + (editId === null ? "" : ":edit:" + editId);
let editVersion = null;
let attachedImages = [];
let readingImages = false;
if (!token) location.replace("/login.html");

const places = [
    "АБС",
    "Excel",
    "Word",
    "Бумага",
    "Чат / мессенджер",
    "Почта"
];

const departments = [
    "Фронт-офис",
    "Касса",
    "Бухгалтерия",
    "ОДБО",
    "УОД",
    "Кредитный отдел",
    "Комплаенс",
    "ИТ"
];

const problems = [
    "Ошибки в расчётах или данных",
    "Долгое ожидание клиента",
    "Повторный ручной ввод данных",
    "Нет контроля, операционный риск",
    "Конфликты и жалобы клиентов",
    "Бумажный документооборот"
];

const options = values => values
    .map(value => Array.isArray(value) ? value : [value, value])
    .map(([value, label]) => `
        <option value="${value}">${label}</option>
    `)
    .join("");

const input = (name, label, attrs = "") => `
    <label>
        ${label}
        <input name="${name}" ${attrs}>
    </label>
`;

const area = (name, label, attrs = "") => `
    <label>
        ${label}
        <textarea name="${name}" ${attrs}></textarea>
    </label>
`;

const select = (name, label, values) => `
    <label>
        ${label}
        <select name="${name}">
            ${options(values)}
        </select>
    </label>
`;

const field = (id, html) => `
    <fieldset class="field" id="${id}">
        ${html}
        <small class="error"></small>
    </fieldset>
`;

const choices = (name, label, values) => `
    <legend>${label}</legend>

    <div class="choices">
        ${values.map(value => `
            <label>
                <input type="checkbox" name="${name}" value="${value}">
                ${value}
            </label>
        `).join("")}
    </div>
`;

const section = (title, contents) => `
    <section>
        <h2>${title}</h2>
        ${contents}
    </section>
`;

form.innerHTML = `
    ${section("О задаче", `
        ${field("type", `
            ${select("kind", "Тип задачи", [
    ["", "Выберите тип"],
    ["new", "Новый функционал"],
    ["improve", "Доработка действующего функционала"],
    ["bug", "Баг (ошибка в действующем функционале)"]
])}

            <div id="module">
                ${input(
    "kindModule",
    "В каком функционале или модуле",
    'maxlength="200"'
)}
            </div>
        `)}

        ${field(
    "title-field",
    input("title", "Название задачи", 'maxlength="200"')
)}

        ${field("contact", `
            <legend>Контактное лицо</legend>

            <div class="grid">
                ${input(
    "contactName",
    "ФИО",
    'maxlength="100" autocomplete="name" placeholder="Исакова Карина Кадыровна"'
)}

                ${input(
    "contactDept",
    "Подразделение",
    'maxlength="150"'
)}

                ${input(
    "contactPhone",
    "Телефон",
    'type="tel" maxlength="30"'
)}
            </div>
        `)}
    `)}

    <div id="process">
        ${section("Как процесс идёт сейчас", `
            ${field("steps-field", `
                <legend>Шаги процесса по порядку</legend>

                <div id="steps"></div>

                <button type="button" data-add="steps">
                    Добавить шаг
                </button>
            `)}

            ${field("participants-field", `
                ${choices(
    "participants",
    "Кто участвует в процессе",
    departments
)}

                ${input(
    "otherPart",
    "Другие подразделения через запятую",
    'maxlength="200"'
)}
            `)}

            ${field("systems-field", `
                ${choices("systems", "Системы и документы", places)}

                ${input(
    "otherSys",
    "Другие системы через запятую",
    'maxlength="200"'
)}
            `)}
        `)}

        ${section("Объём и время", `
            ${field("frequency", `
                <legend>Как часто выполняется операция</legend>

                <p>
                    Операция — одно выполнение всего процесса,
                    например подготовка одного реестра платежей.
                    Укажите количество операций за выбранный период.
                </p>

                <div class="grid">
                    ${input(
    "freqN",
    "Количество",
    'type="number" min="1" step="1"'
)}

                    ${select("freqPeriod", "Период", [
    ["day", "В день"],
    ["week", "В неделю"],
    ["month", "В месяц"],
    ["year", "В год"]
])}
                </div>

                <div id="unit-fields" hidden>
                    <p>
                        Укажите количество единиц за одну операцию:
                        например, от 10 до 20 платежей.
                        Если количество постоянно, введите одно число
                        в обоих полях.
                    </p>

                    <div class="grid">
                        ${input(
    "unitsMin",
    "Единиц от",
    'type="number" min="1" step="1"'
)}

                        ${input(
    "unitsMax",
    "Единиц до",
    'type="number" min="1" step="1"'
)}

                        ${input(
    "unitName",
    "Название единицы"
)}
                    </div>
                </div>
            `)}

            ${field("roles-field", `
                <legend>Время работы каждого участника</legend>

                <p>
                    Укажите только время активной работы.
                    «На операцию» — время на весь процесс.
                    «На единицу» — время на один платёж, документ или клиента.
                    Если нужны оба вида времени, добавьте участника
                    двумя строками. Ожидание укажите ниже.
                </p>

                <div id="roles"></div>

                <div class="actions">
                    <button type="button" data-add="roles">
                        Добавить участника
                    </button>

                    <button type="button" id="copy-roles">
                        Подставить участников из п. 5
                    </button>
                </div>
            `)}

            ${field("wait", `
                <legend>Ожидание за одну операцию</legend>

                <div class="grid">
                    ${input(
    "waitMin",
    "Минут",
    'type="number" min="0" step="any"'
)}

                    ${select("waitWho", "Кто ждёт", [
    ["client", "Клиент"],
    ["employee", "Сотрудник"],
    ["both", "Клиент и сотрудник"]
])}
                </div>
            `)}
        `)}

        ${section("Проблемы и документы", `
            ${field("problems-field", `
                ${choices(
    "problemTypes",
    "Какие проблемы возникают",
    problems
)}

                ${area("problemExample", "Пример проблемы")}
            `)}

            ${field(
    "documents-field",
    area(
        "documents",
        "Какие проводки, документы и отчёты формируются"
    )
)}
        `)}

        ${section("Каким процесс должен стать", `
            ${field(
    "tobe-field",
    area(
        "tobe",
        "Что система делает сама и что остаётся сотруднику"
    )
)}

            ${field(
    "rules-field",
    area(
        "rules",
        "Правила, тарифы, формулы, сроки и условия"
    )
)}

            ${field(
    "rules-link-field",
    input(
        "rulesLink",
        "Ссылка на инструкцию или положение",
        'type="url" maxlength="500"'
    )
)}
        `)}

        <details>
            <summary>Дополнительно</summary>

            ${field("optional", `
                ${area(
    "optClient",
    "Затрагивает ли задача клиента"
)}

                ${input(
    "optIncome",
    "Доход или объём продукта в месяц",
    'maxlength="200" placeholder="Пример: 92 000 сом в месяц, 300 ячеек."'
)}

                ${area(
    "optLosses",
    "Потери от ошибок, штрафы, жалобы"
)}

                ${input(
    "optTarget",
    "Как поймём, что стало лучше",
    'maxlength="200" placeholder="Пример: оформление за 15 минут вместо 50."'
)}

                ${input(
    "optDeadline",
    "Срок или требование регулятора",
    'maxlength="200"'
)}

                <div>
                    <strong>Ссылки и скриншоты</strong>

                    ${area(
    "optLinks",
    "Ссылки на схемы и образцы",
    'placeholder="Одна ссылка на строку."'
)}

                    <div id="process-media"></div>
                </div>
            `)}
        </details>
    </div>

    <div id="bug">
        ${section("Описание ошибки", `
            ${field(
    "bug-where",
    input(
        "bugWhere",
        "Где возникает ошибка",
        'maxlength="200"'
    )
)}

            ${field(
    "bug-steps",
    area(
        "bugSteps",
        "Шаги воспроизведения",
        'placeholder="1. Открыть… 2. Ввести… 3. Нажать…"'
    )
)}

            ${field(
    "bug-expected",
    area("bugExpected", "Что ожидалось")
)}

            ${field(
    "bug-actual",
    area(
        "bugActual",
        "Что произошло на самом деле. Скопируйте полный текст ошибки"
    )
)}

            ${field("bug-when", `
                ${input(
    "bugWhen",
    "Когда произошло",
    'type="datetime-local" aria-describedby="bug-when-hint"'
)}

                <small id="bug-when-hint">
                    Если ошибка повторяется — укажите дату и время
                    последнего случая.
                </small>
            `)}

            ${field(
    "bug-severity",
    select("bugSeverity", "Критичность", [
        ["", "Выберите критичность"],
        ["blocker", "Блокирует работу"],
        ["major", "Мешает, есть обходной путь"],
        ["minor", "Незначительная"]
    ])
)}

            ${field("bug-optional", `
                ${input(
    "bugAffected",
    "Сколько клиентов или операций затронуто",
    'maxlength="200"'
)}

                <div>
                    <strong>Ссылки и скриншоты</strong>

                    ${area(
    "bugLinks",
    "Ссылки",
    'placeholder="Одна ссылка на строку."'
)}

                    <div id="bug-media"></div>
                </div>
            `)}
        `)}
    </div>

    <div id="image-upload">
        <strong id="image-label">Прикрепить изображения</strong>

        <div class="actions">
            <button id="choose-images" type="button">
                Выбрать файлы
            </button>

            <span
                id="image-count"
                role="status"
                aria-live="polite"
                aria-label="Прикреплено изображений: 0 из 3"
            >0/3</span>
        </div>

        <input
            id="image-files"
            type="file"
            accept="image/png,image/jpeg"
            multiple
            aria-labelledby="image-label"
            hidden
        >

        <small>
            Можно прикрепить существующий или желаемый экран,
            схему процесса либо скриншот ошибки.
            До 3 изображений PNG/JPEG, каждое — не больше 2 МБ.
            Вложения необязательны: можно добавить ссылки,
            изображения или оба варианта.
        </small>

        <div id="image-list"></div>
        <p id="image-error" role="status"></p>
    </div>

    <p id="draft-warning" role="status"></p>
    <p id="message" role="alert"></p>

    <div class="actions">
        <button class="primary" type="submit">
            Отправить заявку
        </button>

        <button id="clear" type="button">
            Очистить форму
        </button>
    </div>
`;
const byId = id => document.getElementById(id);
const value = name => form.elements.namedItem(name).value.trim();
const selected = name => [...form.querySelectorAll('input[name="' + name + '"]:checked')].map(el => el.value);
const number = raw => raw.trim() === "" ? null : Number(raw);
const roleOK = row => row.role && Number.isFinite(row.min) && row.min > 0;
const stepOK = row => row.who && row.what;
const integer = n => Number.isInteger(n) && n > 0 && n <= 2147483647;
let showErrors = false;

function addRow(container, data = {}) {
    const row = document.createElement("div");
    row.className = "row";
    row.innerHTML = '<div class="grid">' + (container === "steps"
        ? input("who", "Кто") + input("what", "Что делает") + select("where", "Где", [["", "Выберите место"], ...places, "Устно", "Другое"])
        + '<div data-other-place hidden>' + input("whereOther", "Укажите где") + '</div>'
        : input("role", "Участник") + input("min", "Минут", 'type="number" min="0" step="any"')
        + select("timeType", "Вид времени", [["per_operation", "На операцию"], ["per_unit", "На единицу"]]))
        + '</div><button type="button" data-remove>Удалить строку</button>';
    for (const el of row.querySelectorAll("input,select")) {
        if (data[el.name] != null) el.value = data[el.name];
    }
    if (container === "steps") {
        const where = row.querySelector('[name="where"]');
        const other = row.querySelector('[name="whereOther"]');
        if (data.where && ![...where.options].some(option => option.value === data.where)) {
            where.value = "Другое";
            other.value = data.where;
        }
        const syncOther = () => {
            const active = where.value === "Другое";
            row.querySelector("[data-other-place]").hidden = !active;
            other.disabled = !active;
        };
        where.addEventListener("change", syncOther);
        syncOther();
    }
    byId(container).append(row);
}

function rows(container) {
    return [...byId(container).children].map(row => Object.fromEntries(
        [...row.querySelectorAll("input,select")].map(el => [el.name, el.value.trim()])
    ));
}

function data() {
    const names = ["kind", "kindModule", "title", "contactName", "contactDept", "contactPhone", "otherPart", "otherSys", "freqPeriod", "waitWho", "problemExample", "documents", "tobe", "rules", "rulesLink", "optClient", "optIncome", "optLosses", "optTarget", "optDeadline", "optLinks", "unitName", "bugWhere", "bugSteps", "bugExpected", "bugActual", "bugWhen", "bugSeverity", "bugAffected", "bugLinks"];
    const result = Object.fromEntries(names.map(name => [name, value(name)]));
    for (const name of ["freqN", "waitMin", "unitsMin", "unitsMax"]) result[name] = number(value(name));
    for (const name of ["participants", "systems", "problemTypes"]) result[name] = selected(name);
    result.attachments = attachedImages;
    result.steps = rows("steps");
    result.roleTimes = rows("roles").map(row => ({ ...row, min: number(row.min) }));
    return result;
}

function checks(d) {
    const common = [
        ["type", "Тип задачи", d.kind && (d.kind === "new" || d.kindModule)],
        ["title-field", "Название задачи", d.title],
        ["contact", "Контактное лицо", d.contactName && d.contactDept && d.contactPhone]
    ];
    return common.concat(d.kind === "bug" ? [
        ["bug-where", "Где возникает ошибка", d.bugWhere], ["bug-steps", "Шаги воспроизведения", d.bugSteps],
        ["bug-expected", "Ожидаемый результат", d.bugExpected], ["bug-actual", "Фактический результат", d.bugActual],
        ["bug-when", "Дата и время ошибки", d.bugWhen && Number.isFinite(new Date(d.bugWhen).getTime())],
        ["bug-severity", "Критичность", d.bugSeverity]
    ] : [
        ["steps-field", "Шаги процесса", d.steps.some(stepOK)
            && d.steps.every(step => ((!step.who && !step.what) || stepOK(step))
                && (step.where !== "Другое" || step.whereOther))],
        ["participants-field", "Участники", d.participants.length || d.otherPart], ["systems-field", "Системы", d.systems.length || d.otherSys],
        ["frequency", "Частота операции", integer(d.freqN) && d.freqPeriod && (!d.roleTimes.filter(roleOK).some(r => r.timeType === "per_unit")
            || (integer(d.unitsMin) && integer(d.unitsMax) && d.unitsMin <= d.unitsMax && d.unitName))],
        ["roles-field", "Время по участникам", d.roleTimes.some(roleOK)
            && d.roleTimes.every(row => (!row.role && row.min === null) || roleOK(row))],
        ["wait", "Время ожидания", Number.isFinite(d.waitMin) && d.waitMin >= 0 && d.waitWho],
        ["problems-field", "Проблемы и пример", d.problemTypes.length && d.problemExample],
        ["documents-field", "Документы", d.documents], ["tobe-field", "Целевой процесс", d.tobe], ["rules-field", "Правила и расчёты", d.rules]
    ]);
}

const format = new Intl.NumberFormat("ru-RU", { maximumFractionDigits: 2 });
// Оценка трудозатрат с учётом частоты и времени на единицу
function workload(d) {
    const hours = byId("hours"), breakdown = byId("breakdown");
    hours.textContent = "—";
    breakdown.replaceChildren();
    const multiplier = { day: 21, week: 4.33, month: 1, year: 1 / 12 }[d.freqPeriod];
    const valid = d.roleTimes.filter(roleOK);
    const ranged = valid.some(r => r.timeType === "per_unit");
    if (!integer(d.freqN) || !multiplier || !valid.length
        || (ranged && (!integer(d.unitsMin) || !integer(d.unitsMax) || d.unitsMin > d.unitsMax || !d.unitName))) {
        breakdown.textContent = "Заполните раздел 3.";
        return;
    }
    const middle = ranged ? (d.unitsMin + d.unitsMax) / 2 : 0;
    const totals = new Map();
    const minutesAt = units => valid.reduce((sum, r) => sum + r.min * (r.timeType === "per_unit" ? units : 1), 0);
    for (const r of valid) totals.set(r.role, (totals.get(r.role) ?? 0) + r.min * (r.timeType === "per_unit" ? middle : 1));
    const minutes = minutesAt(middle);
    const monthly = min => min * d.freqN * multiplier / 60;
    hours.textContent = (ranged ? "По среднему объёму: " : "") + format.format(monthly(minutes)) + " ч/мес";
    function line(text) {
        const p = document.createElement("p");
        p.textContent = text;
        breakdown.append(p);
    }
    if (ranged) line("На одну операцию: " + format.format(minutesAt(d.unitsMin)) + "–" + format.format(minutesAt(d.unitsMax)) + " мин; по среднему объёму — " + format.format(minutes) + " мин.");
    if (ranged) line("Диапазон: " + format.format(monthly(minutesAt(d.unitsMin))) + "–" + format.format(monthly(minutesAt(d.unitsMax))) + " ч/мес");
    const bar = document.createElement("div");
    bar.className = "bar";
    bar.setAttribute("aria-hidden", "true");
    breakdown.append(bar);
    const colors = ["#14665e", "#317caa", "#a35b25", "#7054a6"];
    let index = 0;
    for (const [role, min] of totals) {
        const share = min / minutes * 100;
        const segment = document.createElement("span");
        segment.style.width = share + "%";
        segment.style.background = colors[index++ % colors.length];
        bar.append(segment);
        line(role + ": " + format.format(monthly(min)) + " ч/мес (" + format.format(share) + "%)");
    }
    line(format.format(monthly(minutes) * 12) + " ч/год");
    line("Общее время работы участников на одну операцию: " + format.format(minutes) + " мин");
    line("Сумма времени всех участников, без учёта ожидания.");
}

function go(id) {
    const target = byId(id);
    target.scrollIntoView({ block: "start", behavior: "smooth" });
    [...target.querySelectorAll("input, select, textarea, button")].find(el => el.getClientRects().length)?.focus({ preventScroll: true });
}

function refresh(save = true) {
    const d = data(), bug = d.kind === "bug";
    byId("module").hidden = !d.kind || d.kind === "new";
    byId("process").hidden = bug;
    byId("bug").hidden = !bug;
    const mediaTarget = byId(bug ? "bug-media" : "process-media");
    if (byId("image-upload").parentElement !== mediaTarget) mediaTarget.append(byId("image-upload"));
    byId("workload").hidden = bug;
    const needsUnits = !bug && d.roleTimes.some(row => row.timeType === "per_unit");
    byId("unit-fields").hidden = !needsUnits;
    for (const input of byId("unit-fields").querySelectorAll("input")) {
        input.disabled = !needsUnits;
        input.required = needsUnits;
    }
    const list = byId("checklist"), rules = checks(d);
    list.replaceChildren();
    for (const el of form.querySelectorAll(".field")) {
        el.classList.remove("missing");
        el.querySelector(".error").textContent = "";
    }
    for (const [id, label, ok] of rules) {
        const item = document.createElement("li"), button = document.createElement("button");
        button.type = "button";
        button.textContent = (ok ? "✓ " : "○ ") + label;
        button.addEventListener("click", () => go(id));
        item.append(button);
        list.append(item);
        if (showErrors && !ok) {
            byId(id).classList.add("missing");
            byId(id).querySelector(".error").textContent = id === "frequency"
                ? "Укажите частоту. Для времени на единицу заполните название и корректный диапазон."
                : id === "steps-field" ? "Заполните «Кто» и «Что делает» в каждой начатой строке. Для «Другое» укажите место."
                    : id === "roles-field" ? "Укажите участника и минуты больше нуля в каждой начатой строке."
                        : "Заполните это поле.";
        }
    }
    byId("count").textContent = rules.filter(([, , ok]) => ok).length + " из " + rules.length;
    if (!bug) workload(d);
    if (save && token) try {
        const draft = editVersion === null ? d : { version: editVersion, fields: d };
        // Черновик хранится в браузере
        localStorage.setItem(draftKey, JSON.stringify(draft));
        byId("draft-warning").textContent = "";
    } catch {
        byId("draft-warning").textContent = "Не удалось сохранить черновик в браузере. Не закрывайте страницу: введённые данные и картинки остаются на форме.";
    }
}

function reset() {
    form.reset();
    attachedImages = [];
    renderImages();
    form.elements.freqPeriod.value = "month";
    byId("steps").replaceChildren();
    byId("roles").replaceChildren();
    addRow("steps"); addRow("steps"); addRow("roles");
}

function fill(draft) {
    attachedImages = Array.isArray(draft.attachments) ? draft.attachments : [];
    renderImages();
    if (!draft.contactName) {
        draft = {
            ...draft, contactName: [draft.lastName, draft.firstName, draft.patronymic]
                .filter(Boolean).join(" ")
        };
    }
    for (const el of form.elements) {
        if (!(el.name in draft)) continue;
        if (el.type === "checkbox") el.checked = (draft[el.name] ?? []).includes(el.value);
        else el.value = draft[el.name] ?? "";
    }
    for (const [id, key] of [["steps", "steps"], ["roles", "roleTimes"]]) {
        byId(id).replaceChildren();
        (draft[key] ?? []).forEach(row => addRow(id, row));
    }
}

function readDraft() {
    try { return JSON.parse(localStorage.getItem(draftKey) || "null"); }
    catch { return null; }
}

function localDate(iso) {
    const date = new Date(iso);
    if (!Number.isFinite(date.getTime())) return "";
    const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 16);
}

async function loadForm() {
    reset();
    if (!token) return;
    const draft = readDraft();
    if (editId === null) {
        // Восстанавливаем черновик до подстановки данных пользователя.
        if (draft) fill(draft);
        refresh(false);
        const initialName = value("contactName"), initialDept = value("contactDept");
        try {
            const response = await fetch("/auth/me", {
                headers: { Authorization: "Bearer " + token }
            });
            if (response.ok) {
                const user = await response.json();
                if (!draft && value("contactName") === initialName)
                    form.elements.contactName.value = user.fullName ?? "";
                if (!draft && value("contactDept") === initialDept)
                    form.elements.contactDept.value = user.department ?? "";
            }
        } catch { /* The form and local draft remain available without a connection. */ }
        refresh(false);
        return;
    }
    form.hidden = true;
    document.querySelector("aside").hidden = true;
    try {
        const response = await fetch("/requests/" + encodeURIComponent(editId), {
            headers: { Authorization: "Bearer " + token }
        });
        if (!response.ok) throw new Error("Не удалось открыть заявку для изменения.");
        const request = await response.json();
        if (!["new", "clarify"].includes(request.status)) {
            throw new Error("Заявка больше недоступна для изменения.");
        }
        editVersion = request.version;
        const clarify = request.status === "clarify";
        document.querySelector("h1").textContent = (clarify ? "Дополнить заявку №" : "Изменить заявку №") + request.id;
        const note = byId("analyst-note");
        if (clarify && request.analystNote?.trim()) {
            note.textContent = "Комментарий аналитика: " + request.analystNote;
            note.hidden = false;
        }
        const initial = {
            ...request,
            bugWhen: request.bugWhen ? localDate(request.bugWhen) : "",
            steps: (request.steps ?? []).map(row => typeof row === "string" ? { what: row } : row),
            roleTimes: (request.roleTimes ?? []).map(row => ({ ...row, min: row.min ?? row.minutes }))
        };
        const attachmentResponse = await fetch("/requests/" + encodeURIComponent(editId) + "/attachments", {
            headers: { Authorization: "Bearer " + token }
        });
        if (!attachmentResponse.ok) throw new Error("Не удалось загрузить вложения. Обновите страницу перед сохранением.");
        initial.attachments = await attachmentResponse.json();
        fill(draft?.version === editVersion ? draft.fields : initial);
        form.elements.kind.disabled = true;
        byId("clear").hidden = true;
        form.querySelector('button[type="submit"]').textContent = "Сохранить заявку";
        form.hidden = false;
        document.querySelector("aside").hidden = false;
        refresh(false);
    } catch (error) {
        byId("edit-error").textContent = error.message;
        byId("edit-error").hidden = false;
    }
}

form.addEventListener("input", () => refresh());
form.addEventListener("change", () => refresh());
form.addEventListener("click", event => {
    const button = event.target.closest("button");
    if (!button) return;
    if (button.dataset.add) addRow(button.dataset.add);
    else if (button.hasAttribute("data-remove")) button.closest(".row").remove();
    else if (button.id === "copy-roles") {
        const existing = new Set(rows("roles").map(r => r.role));
        for (const role of new Set([...selected("participants"), ...value("otherPart").split(",").map(s => s.trim()).filter(Boolean)])) {
            if (!existing.has(role)) addRow("roles", { role });
        }
    } else if (button.id === "clear" && confirm("Очистить форму и удалить черновик?")) {
        showErrors = false;
        reset();
        byId("message").textContent = "";
        try { localStorage.removeItem(draftKey); } catch { }
        refresh(false);
        return;
    } else return;
    refresh();
});

form.addEventListener("submit", async event => {
    event.preventDefault();
    if (!token || (editId !== null && editVersion === null)) return;
    if (readingImages) { byId("message").textContent = "Дождитесь загрузки изображений."; return; }
    const d = data(), errors = checks(d).filter(([, , ok]) => !ok);
    const message = byId("message");
    showErrors = true;
    refresh();
    if (errors.length) {
        message.textContent = "Заполните отмеченные поля: " + errors.length;
        go(errors[0][0]);
        return;
    }
    if (d.kind !== "bug" && !form.elements.rulesLink.validity.valid) {
        byId("rules-link-field").classList.add("missing");
        byId("rules-link-field").querySelector(".error").textContent = "Введите корректный URL.";
        go("rules-link-field");
        return;
    }
    const bug = d.kind === "bug";
    const payload = Object.fromEntries(Object.entries(d).filter(([key]) => bug
        ? key.startsWith("bug") || ["kindModule", "title", "contactName", "contactDept", "contactPhone", "attachments"].includes(key)
        : !key.startsWith("bug")));
    payload.attachments = attachedImages.map(file => file.id != null
        ? { id: file.id } : { name: file.name, base64: file.base64 });
    if (bug) payload.bugWhen = new Date(d.bugWhen).toISOString();
    else {
        // Пустые строки не отправляем на сервер
        payload.steps = d.steps.filter(stepOK).map(({ whereOther, ...step }) => ({
            ...step,
            where: step.where === "Другое" ? whereOther : step.where
        }));
        payload.roleTimes = d.roleTimes.filter(roleOK);
        if (d.kind === "new") payload.kindModule = "";
    }
    const submit = form.querySelector('button[type="submit"]');
    submit.disabled = true;
    message.textContent = "";
    try {
        const editing = editVersion !== null;
        if (editing) payload.kind = d.kind;
        const endpoint = editing ? "/requests/" + encodeURIComponent(editId) + "?version=" + editVersion
            : bug ? "/requests/bug" : "/requests/process";
        const response = await fetch(endpoint, {
            method: editing ? "PUT" : "POST", headers: { "Content-Type": "application/json", Authorization: "Bearer " + token },
            body: JSON.stringify(payload)
        });
        if (!response.ok) {
            const errorBody = await response.json().catch(() => null);
            const reason = typeof errorBody?.message === "string" ? errorBody.message
                : typeof errorBody?.detail === "string" ? errorBody.detail : null;
            message.textContent = response.status === 401 || response.status === 403
                ? "Нет доступа. Проверьте вход. Черновик сохранён."
                : response.status === 409 ? "Заявка изменилась или больше недоступна для редактирования. Черновик сохранён."
                    : response.status === 400 ? (reason || "Сервер отклонил данные. Проверьте поля заявки.")
                        : "Сервер не смог сохранить заявку. Введённые данные остались на форме.";
            return;
        }
        try { localStorage.removeItem(draftKey); } catch { }
        sessionStorage.setItem("requestNotice", editing ? "Изменения сохранены. Заявка отправлена повторно." : "Заявка отправлена");
        location.replace("/employee.html");
    } catch {
        message.textContent = "Нет связи с сервером. Введённые данные остались на форме.";
    } finally { submit.disabled = false; }
});

function renderImages() {
    const count = byId("image-count");
    count.textContent = attachedImages.length + "/3";
    count.setAttribute("aria-label", "Прикреплено изображений: " + attachedImages.length + " из 3");
    byId("choose-images").disabled = readingImages || attachedImages.length >= 3;
    const list = byId("image-list");
    list.replaceChildren();
    attachedImages.forEach((file, index) => {
        const row = document.createElement("div");
        if (file.id != null) attachmentViews.preview(row, editId, file, token);
        else {
            const image = document.createElement("img");
            image.src = "data:" + file.contentType + ";base64," + file.base64;
            image.alt = file.name;
            image.style.cssText = "display:block;max-width:220px;max-height:140px";
            const label = document.createElement("p"); label.textContent = file.name;
            row.append(label, image);
        }
        const remove = document.createElement("button");
        remove.type = "button"; remove.textContent = "Удалить изображение";
        remove.disabled = readingImages;
        remove.addEventListener("click", () => { attachedImages.splice(index, 1); renderImages(); refresh(); });
        row.append(remove); list.append(row);
    });
}

byId("choose-images").addEventListener("click", () => byId("image-files").click());

byId("image-files").addEventListener("change", async event => {
    const files = [...event.target.files];
    const error = byId("image-error");
    error.textContent = "";
    if (files.length + attachedImages.length > 3) { error.textContent = "Можно прикрепить не больше трёх изображений."; event.target.value = ""; return; }
    const oversized = files.find(file => file.size > 2097152);
    if (oversized) {
        error.textContent = "Файл «" + oversized.name + "» превышает 2 МБ. Уменьшите размер изображения и попробуйте снова.";
        event.target.value = "";
        return;
    }
    if (files.some(file => !["image/png", "image/jpeg"].includes(file.type) || file.size === 0)) {
        error.textContent = "Выберите непустое изображение PNG или JPEG."; event.target.value = ""; return;
    }
    readingImages = true;
    event.target.disabled = true;
    byId("clear").disabled = true;
    renderImages();
    try {
        const added = await Promise.all(files.map(file => new Promise((resolve, reject) => {
            // Читаем файл локально; отправка будет вместе с заявкой
            const reader = new FileReader();
            reader.onerror = reject;
            reader.onload = () => resolve({ name: file.name, contentType: file.type, base64: String(reader.result).split(",")[1] });
            reader.readAsDataURL(file);
        })));
        attachedImages.push(...added);
    } catch { error.textContent = "Не удалось прочитать изображение. Выберите файл повторно."; }
    finally {
        readingImages = false; event.target.disabled = false; event.target.value = "";
        byId("clear").disabled = false; renderImages(); refresh();
    }
});

loadForm();
