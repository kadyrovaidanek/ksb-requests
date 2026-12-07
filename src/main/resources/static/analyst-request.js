const el = id => document.getElementById(id);
const id = new URLSearchParams(location.search).get("id");
const token = sessionStorage.getItem("sessionToken");
const url = "/requests/analyst/" + encodeURIComponent(id);
const statuses = {new:"Новая",clarify:"На уточнении",work:"В работе",done:"БТ готово",rejected:"Отклонена"};
const kinds = {new:"Новый функционал",improve:"Доработка",bug:"Баг"};
const severity = {blocker:"Блокирует работу",major:"Мешает, есть обходной путь",minor:"Незначительная"};
const periods = {day:"в день",week:"в неделю",month:"в месяц",year:"в год"};
const waits = {client:"Клиент",employee:"Сотрудник",both:"Клиент и сотрудник"};
const format = new Intl.NumberFormat("ru-RU",{maximumFractionDigits:2});
let request;
let sections = [];

for (const [value,label] of Object.entries(statuses)) el("status").add(new Option(label,value));

function sectionData(r) {
    const common = [["О задаче", [
        ["Тип",kinds[r.kind]],["Модуль",r.kindModule],["Название",r.title],
        ["Контактное лицо",r.contactName],["Подразделение",r.contactDept],["Телефон",r.contactPhone]
    ]]];
    if(r.kind==="bug") return common.concat([["Описание ошибки",[
        ["Где",r.bugWhere],["Шаги",r.bugSteps],["Ожидалось",r.bugExpected],["Фактически",r.bugActual],
        ["Дата и время",r.bugWhen ? new Date(r.bugWhen).toLocaleString("ru-RU") : ""],["Критичность",severity[r.bugSeverity]],
        ["Затронуто",r.bugAffected],["Ссылки",r.bugLinks]
    ]]]);
    const estimate = r.workload?.middle;
    const steps = (r.steps ?? []).map(step => typeof step==="string" ? ["",step,""] : [step?.who,step?.what,step?.where]);
    const times = (r.roleTimes ?? []).map(row => [row.role,row.min ?? row.minutes,row.timeType==="per_unit"?"На единицу":"На операцию"]);
    const totals = (estimate?.roles ?? []).map(role => [role.role,format.format(role.hoursPerMonth),format.format(role.sharePercent)+"%"]);
    if(estimate) totals.push(["Итого",format.format(estimate.hoursPerMonth),""]);
    return common.concat([
        ["Текущий процесс",[["Участники",r.participants],["Другие подразделения",r.otherPart],["Системы",r.systems],["Другие системы",r.otherSys]],
            [{name:"Шаги по порядку",headers:["Кто","Что делает","Где"],rows:steps}]],
        ["Объём и время",[
            ["Частота",r.freqN == null ? "" : r.freqN+" "+(periods[r.freqPeriod] ?? r.freqPeriod)],
            ["Количество единиц",r.unitsMin == null ? "" : r.unitsMin+"–"+r.unitsMax+" · "+(r.unitName ?? "")],
            ["Ожидание",r.waitMin == null ? "" : r.waitMin+" мин · "+(waits[r.waitWho] ?? r.waitWho)],
            ["Общее время работы участников на одну операцию",estimate ? format.format(estimate.minutesPerOperation)+" мин" : null, "Сумма времени всех участников, без учёта ожидания."],
            ["Часов в месяц",estimate && format.format(estimate.hoursPerMonth)],
            ["Часов в год",estimate && format.format(estimate.hoursPerYear)],
            ["Диапазон ч/мес",r.workload && format.format(r.workload.min.hoursPerMonth)+"–"+format.format(r.workload.max.hoursPerMonth)]
        ],[{name:"Время по участникам",beforeField:2,headers:["Участник","Минуты","Вид времени"],rows:times},
            {name:"Оценка по участникам",beforeField:2,headers:["Участник","Ч/мес","Доля"],rows:totals}]],
        ["Проблемы и документы",[["Проблемы",r.problemTypes],["Пример",r.problemExample],["Документы",r.documents]]],
        ["Целевой процесс и правила",[["После автоматизации",r.tobe],["Правила",r.rules],["Инструкция",r.rulesLink]]],
        ["Дополнительно",[["Клиент",r.optClient],["Доход или объём",r.optIncome],["Потери",r.optLosses],
            ["Цель",r.optTarget],["Срок",r.optDeadline],["Ссылки",r.optLinks]]]
    ]);
}

function display(value) {
    if(Array.isArray(value)) return value.join(", ") || "—";
    return value == null || value === "" ? "—" : String(value);
}

function appendTable(parent, spec) {
    const heading = document.createElement("h3");
    heading.textContent = spec.name;
    parent.append(heading);
    const wrapper = document.createElement("div");
    wrapper.className = "table";
    const table = document.createElement("table");
    const header = table.createTHead().insertRow();
    for(const name of spec.headers) {
        const cell = document.createElement("th"); cell.scope = "col"; cell.textContent = name; header.append(cell);
    }
    const body = table.createTBody();
    for(const values of spec.rows) {
        const row = body.insertRow();
        for(const value of values) row.insertCell().textContent = display(value);
    }
    wrapper.append(table);
    parent.append(wrapper);
}

// One order for the on-screen card and the Markdown export.
function orderedEntries(fields, tables) {
    const entries = [];
    for (let index = 0; index <= fields.length; index++) {
        for (const table of tables) {
            if ((table.beforeField ?? 0) === index) entries.push({table});
        }
        if (index < fields.length) entries.push({field: fields[index]});
    }
    return entries;
}

function render() {
    sections = sectionData(request);
    el("title").textContent = "Заявка №"+request.id+" — "+request.title;
    el("details").replaceChildren();
    for(const [name,fields,tables=[]] of sections) {
        const section = document.createElement("section");
        const heading = document.createElement("h2"); heading.textContent = name; section.append(heading);
        for (const entry of orderedEntries(fields, tables)) {
            if (entry.table) { appendTable(section, entry.table); continue; }
            const [label, value, hint] = entry.field;
            const p = document.createElement("p"), strong = document.createElement("strong");
            strong.textContent = label+": "; p.append(strong);
            if (["Инструкция", "Ссылки"].includes(label) && typeof value === "string") {
                value.split(/\r?\n/).forEach((text, index) => {
                    if (index) p.append(document.createElement("br"));
                    const address = text.trim();
                    let parsed;
                    try { parsed = new URL(address); } catch { }
                    if (parsed && ["https:", "http:"].includes(parsed.protocol)) {
                        const link = document.createElement("a");
                        link.href = parsed.href;
                        link.textContent = address;
                        link.target = "_blank";
                        link.rel = "noopener noreferrer";
                        p.append(link);
                    } else p.append(display(address));
                });
            } else p.append(display(value));
            if (hint) {
                const note = document.createElement("small");
                note.textContent = hint;
                p.append(document.createElement("br"), note);
            }
            section.append(p);
        }
        el("details").append(section);
    }
    el("status").value = request.status;
    el("note").value = request.analystNote ?? "";
    el("review").hidden = false;
}

async function load() {
    if(!token){location.replace("/login.html");return;}
    if(!id || !/^\d+$/.test(id)){el("message").textContent="Неверный номер заявки.";return;}
    try {
        const response = await fetch(url,{headers:{Authorization:"Bearer "+token}});
        if(response.status===401){location.replace("/login.html");return;}
        if(response.status===403){el("message").textContent="Карточка доступна только аналитику.";return;}
        if(response.status===404){el("message").textContent="Заявка не найдена.";return;}
        if(!response.ok) throw new Error();
        request = await response.json();
        await analystSeen.init(token);
        render();
        el("attachments-section").hidden = false;
        attachmentViews.list(el("attachments"), request.id, token);
        analystSeen.mark(request.id, request.version);
        el("message").textContent="";
    } catch {el("message").textContent="Не удалось загрузить заявку.";}
}

el("review").addEventListener("submit",async event => {
    event.preventDefault();
    if(!request)return;
    const status = el("status").value, analystNote = el("note").value.trim(), result = el("result");
    if(status==="rejected" && !analystNote){result.textContent="Укажите причину отклонения.";el("note").focus();return;}
    const button = event.currentTarget.querySelector('[type="submit"]');
    button.disabled=true;
    try {
        const response = await fetch(url+"/status",{method:"PUT",headers:{Authorization:"Bearer "+token,"Content-Type":"application/json"},
            body:JSON.stringify({version:request.version,status,analystNote})});
        if(response.status===409){result.textContent="Заявка изменилась. Скопируйте комментарий и обновите страницу.";return;}
        if(response.status===401 || response.status===403){result.textContent="Нет доступа. Проверьте вход.";return;}
        if (!response.ok) {
            const error = await response.json().catch(() => null);
            result.textContent = response.status === 400 && error?.message
                ? error.message
                : "Сервер не смог сохранить статус (HTTP " + response.status + "). Комментарий остался на странице.";
            return;
        }
        // Successful status updates return 204 without a JSON body.
        request = {...request,version:request.version+1,status,analystNote};
        analystSeen.mark(request.id, request.version);
        result.textContent="Статус и комментарий сохранены.";
    } catch {result.textContent="Не удалось подтвердить сохранение. Проверьте связь и статус заявки в списке. Комментарий остался на странице.";}
    finally {button.disabled=false;}
});

function markdown(value) {
    return display(value).replace(/[&<>]/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;"}[c]))
        .replace(/[-!#*+_|`~\[\]()>]/g,c=>"\\"+c).replace(/\r?\n/g,"  ");
}

el("download").addEventListener("click",()=>{
    if(!request)return;
    const lines = ["# Заявка №"+request.id+" — "+markdown(request.title),""];
    for(const [name,fields,tables=[]] of sections){
        lines.push("## "+name,"");
        for (const entry of orderedEntries(fields, tables)) {
            if (entry.table) {
                const table = entry.table;
                lines.push("", "### "+table.name,"","| "+table.headers.join(" | ")+" |",
                    "| "+table.headers.map(()=> "---").join(" | ")+" |");
                for(const row of table.rows) lines.push("| "+row.map(markdown).join(" | ")+" |");
                lines.push("");
            } else {
                const [label, value] = entry.field;
                lines.push("- **"+label+"** — "+markdown(value));
            }
        }
        lines.push("");
    }
    lines.push("## Комментарий аналитика","",markdown(request.analystNote));
    const blob = new Blob([lines.join("\n")],{type:"text/markdown;charset=utf-8"});
    const href = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href=href;link.download="request-"+request.id+".md";link.click();
    setTimeout(()=>URL.revokeObjectURL(href),1000);
});
load();
