const NS = "http://example.com/soaptodolist/todo";
const SOAP_ENDPOINT = "/ws";

function buildEnvelope(bodyXml) {
    return `<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:sch="${NS}">
  <soapenv:Header/>
  <soapenv:Body>
    ${bodyXml}
  </soapenv:Body>
</soapenv:Envelope>`;
}

function escapeXml(str) {
    if (!str) return "";
    return str
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&apos;");
}

async function callSoap(bodyXml, soapAction = "") {
    const response = await fetch(SOAP_ENDPOINT, {
        method: "POST",
        headers: {
            "Content-Type": "text/xml;charset=utf-8",
            "SOAPAction": soapAction
        },
        body: buildEnvelope(bodyXml)
    });

    if (!response.ok) {
        const text = await response.text();
        throw new Error("HTTP " + response.status + " : " + text);
    }

    const text = await response.text();
    return new window.DOMParser().parseFromString(text, "text/xml");
}

function parseTodos(doc) {
    const todosNodes = Array.from(doc.getElementsByTagNameNS(NS, "todos"));
    return todosNodes.map(node => {
        const id = node.getElementsByTagNameNS(NS, "id")[0]?.textContent ?? "";
        const title = node.getElementsByTagNameNS(NS, "title")[0]?.textContent ?? "";
        const description = node.getElementsByTagNameNS(NS, "description")[0]?.textContent ?? "";
        const completedText = node.getElementsByTagNameNS(NS, "completed")[0]?.textContent ?? "false";
        const completed = completedText === "true";
        return { id, title, description, completed };
    });
}

async function loadTodos() {
    const tableMessage = document.getElementById("tableMessage");
    tableMessage.textContent = "Chargement...";
    tableMessage.className = "message";

    try {
        const doc = await callSoap("<sch:getTodosRequest/>");
        const todos = parseTodos(doc);
        renderTodoTable(todos);

        if (todos.length === 0) {
            tableMessage.textContent = "Aucune tâche pour le moment. Ajoutez-en une à gauche.";
        } else {
            tableMessage.textContent = "";
        }
    } catch (err) {
        console.error(err);
        tableMessage.textContent = "Erreur lors du chargement des tâches.";
        tableMessage.className = "message error";
    }
}

function renderTodoTable(todos) {
    const tbody = document.querySelector("#todoTable tbody");
    tbody.innerHTML = "";

    todos.forEach(todo => {
        const tr = document.createElement("tr");

        const tdId = document.createElement("td");
        tdId.textContent = todo.id;

        const tdTitle = document.createElement("td");
        tdTitle.textContent = todo.title;

        const tdDesc = document.createElement("td");
        tdDesc.textContent = todo.description;

        const tdStatus = document.createElement("td");
        const badge = document.createElement("span");
        badge.className = "badge " + (todo.completed ? "badge-success" : "badge-muted");
        badge.textContent = todo.completed ? "Terminée" : "En cours";
        tdStatus.appendChild(badge);

        const tdActions = document.createElement("td");
        tdActions.className = "col-actions";

        const editBtn = document.createElement("button");
        editBtn.className = "btn btn-ghost";
        editBtn.textContent = "Modifier";
        editBtn.addEventListener("click", () => fillForm(todo));

        const deleteBtn = document.createElement("button");
        deleteBtn.className = "btn btn-ghost";
        deleteBtn.style.color = "#fecaca";
        deleteBtn.textContent = "Suppr.";
        deleteBtn.addEventListener("click", () => deleteTodo(todo.id));

        tdActions.appendChild(editBtn);
        tdActions.appendChild(deleteBtn);

        tr.appendChild(tdId);
        tr.appendChild(tdTitle);
        tr.appendChild(tdDesc);
        tr.appendChild(tdStatus);
        tr.appendChild(tdActions);

        tbody.appendChild(tr);
    });
}

function fillForm(todo) {
    document.getElementById("todoId").value = todo.id;
    document.getElementById("title").value = todo.title;
    document.getElementById("description").value = todo.description;
    document.getElementById("completed").checked = todo.completed;
    document.getElementById("formTitle").textContent = "Modifier une tâche";
    document.getElementById("saveBtn").textContent = "Mettre à jour";
}

function resetForm() {
    document.getElementById("todoForm").reset();
    document.getElementById("todoId").value = "";
    document.getElementById("formTitle").textContent = "Nouvelle tâche";
    document.getElementById("saveBtn").textContent = "Enregistrer";
    document.getElementById("formMessage").textContent = "";
    document.getElementById("formMessage").className = "message";
}

async function submitForm(event) {
    event.preventDefault();
    const id = document.getElementById("todoId").value.trim();
    const title = document.getElementById("title").value.trim();
    const description = document.getElementById("description").value.trim();
    const completed = document.getElementById("completed").checked;
    const messageEl = document.getElementById("formMessage");

    if (!title) {
        messageEl.textContent = "Le titre est obligatoire.";
        messageEl.className = "message error";
        return;
    }

    messageEl.textContent = "Enregistrement...";
    messageEl.className = "message";

    try {
        if (id) {
            const body = `
<sch:updateTodoRequest>
  <sch:id>${id}</sch:id>
  <sch:title>${escapeXml(title)}</sch:title>
  <sch:description>${escapeXml(description)}</sch:description>
  <sch:completed>${completed}</sch:completed>
</sch:updateTodoRequest>`;
            await callSoap(body);
        } else {
            const body = `
<sch:createTodoRequest>
  <sch:title>${escapeXml(title)}</sch:title>
  <sch:description>${escapeXml(description)}</sch:description>
</sch:createTodoRequest>`;
            await callSoap(body);
        }

        messageEl.textContent = "Tâche enregistrée avec succès.";
        messageEl.className = "message success";
        await loadTodos();
        resetForm();
    } catch (err) {
        console.error(err);
        messageEl.textContent = "Erreur lors de l'enregistrement de la tâche.";
        messageEl.className = "message error";
    }
}

async function deleteTodo(id) {
    if (!confirm("Supprimer cette tâche ?")) return;
    const tableMessage = document.getElementById("tableMessage");
    tableMessage.textContent = "Suppression...";
    tableMessage.className = "message";

    try {
        const body = `
<sch:deleteTodoRequest>
  <sch:id>${id}</sch:id>
</sch:deleteTodoRequest>`;
        await callSoap(body);
        await loadTodos();
        tableMessage.textContent = "Tâche supprimée.";
        tableMessage.className = "message success";
    } catch (err) {
        console.error(err);
        tableMessage.textContent = "Erreur lors de la suppression.";
        tableMessage.className = "message error";
    }
}

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("todoForm").addEventListener("submit", submitForm);
    document.getElementById("resetBtn").addEventListener("click", resetForm);
    document.getElementById("reloadBtn").addEventListener("click", loadTodos);

    loadTodos();
});
