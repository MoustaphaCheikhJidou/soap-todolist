const SOAP_URL = "http://localhost:8080/ws";
const NAMESPACE = "http://example.com/soaptodolist/todo";

let allTodos = [];

function escapeXml(unsafe) {
  return unsafe
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&apos;");
}

async function sendSoapRequest(innerBody) {
  const envelope = `
    <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                      xmlns:tns="${NAMESPACE}">
      <soapenv:Header/>
      <soapenv:Body>
        ${innerBody}
      </soapenv:Body>
    </soapenv:Envelope>
  `.trim();

  const response = await fetch(SOAP_URL, {
    method: "POST",
    headers: { "Content-Type": "text/xml;charset=UTF-8" },
    body: envelope
  });

  const text = await response.text();

  if (!response.ok) {
    console.error("HTTP error:", response.status, text);
    throw new Error("HTTP " + response.status);
  }
  if (text.includes("<soap:Fault") || text.includes("<SOAP-ENV:Fault")) {
    console.error("SOAP Fault:", text);
    throw new Error("SOAP Fault");
  }

  return new window.DOMParser().parseFromString(text, "text/xml");
}

function renderTable(todos) {
  const tbody = document.getElementById("todoTableBody");

  if (!todos || todos.length === 0) {
    tbody.innerHTML = `
      <tr>
        <td colspan="5" class="text-center text-muted py-4">
          Aucune tâche pour le moment.
        </td>
      </tr>`;
    return;
  }

  tbody.innerHTML = todos.map(todo => {
    const completed = todo.completed === "true" || todo.completed === true;
    const badge = completed
      ? '<span class="badge bg-success badge-status">Terminée</span>'
      : '<span class="badge bg-warning text-dark badge-status">En cours</span>';

    const safeTitle = todo.title || "";
    const safeDesc = todo.description || "";
    const descShort = safeDesc.length > 80 ? safeDesc.substring(0, 77) + "..." : safeDesc;

    return `
      <tr data-id="${todo.id}">
        <td>${todo.id}</td>
        <td class="fw-semibold">${safeTitle}</td>
        <td title="${safeDesc.replace(/"/g, "&quot;")}">${descShort}</td>
        <td>${badge}</td>
        <td class="text-end">
          <button class="btn btn-sm btn-outline-primary me-1 btn-edit"
                  data-id="${todo.id}">Modifier</button>
          <button class="btn btn-sm btn-outline-danger btn-delete"
                  data-id="${todo.id}">Supprimer</button>
        </td>
      </tr>`;
  }).join("");

  document.querySelectorAll(".btn-edit").forEach(btn => {
    btn.addEventListener("click", () => {
      const id = btn.dataset.id;
      const todo = allTodos.find(t => String(t.id) === String(id));
      if (todo) {
        openEditModal(todo);
      }
    });
  });

  document.querySelectorAll(".btn-delete").forEach(btn => {
    btn.addEventListener("click", () => {
      const id = btn.dataset.id;
      deleteTodo(id);
    });
  });
}

async function loadTodos() {
  const tbody = document.getElementById("todoTableBody");
  tbody.innerHTML = `
    <tr>
      <td colspan="5" class="text-center text-muted py-4">
        Chargement...
      </td>
    </tr>`;

  try {
    const xml = await sendSoapRequest("<tns:getTodosRequest/>");
    const todoNodes = xml.getElementsByTagNameNS("*", "todos");

    allTodos = [];
    for (let i = 0; i < todoNodes.length; i++) {
      const node = todoNodes[i];
      const idNode = node.getElementsByTagNameNS("*", "id")[0];
      const titleNode = node.getElementsByTagNameNS("*", "title")[0];
      const descNode = node.getElementsByTagNameNS("*", "description")[0];
      const completedNode = node.getElementsByTagNameNS("*", "completed")[0];

      allTodos.push({
        id: idNode ? idNode.textContent : "",
        title: titleNode ? titleNode.textContent : "",
        description: descNode ? descNode.textContent : "",
        completed: completedNode ? completedNode.textContent : "false"
      });
    }

    applyFilter();
  } catch (e) {
    console.error(e);
    tbody.innerHTML = `
      <tr>
        <td colspan="5" class="text-center text-danger py-4">
          Erreur lors du chargement des tâches.
        </td>
      </tr>`;
  }
}

function applyFilter() {
  const filter = document.getElementById("filterSelect").value;
  let filtered = allTodos;

  if (filter === "active") {
    filtered = allTodos.filter(t => t.completed === "false" || t.completed === false);
  } else if (filter === "done") {
    filtered = allTodos.filter(t => t.completed === "true" || t.completed === true);
  }

  renderTable(filtered);
}

function openAddModal() {
  document.getElementById("todoId").value = "";
  document.getElementById("todoTitle").value = "";
  document.getElementById("todoDescription").value = "";
  document.getElementById("todoCompleted").checked = false;
  document.getElementById("modalTitle").innerText = "Ajouter une tâche";

  const modal = new bootstrap.Modal(document.getElementById("todoModal"));
  modal.show();
}

function openEditModal(todo) {
  document.getElementById("todoId").value = todo.id;
  document.getElementById("todoTitle").value = todo.title || "";
  document.getElementById("todoDescription").value = todo.description || "";
  document.getElementById("todoCompleted").checked =
    todo.completed === "true" || todo.completed === true;
  document.getElementById("modalTitle").innerText = "Modifier la tâche";

  const modal = new bootstrap.Modal(document.getElementById("todoModal"));
  modal.show();
}

async function saveTodo() {
  const id = document.getElementById("todoId").value.trim();
  const title = document.getElementById("todoTitle").value.trim();
  const description = document.getElementById("todoDescription").value.trim();
  const completed = document.getElementById("todoCompleted").checked;

  if (title === "") {
    alert("Le titre est obligatoire.");
    return;
  }

  const isNew = id === "";
  let body;

  if (isNew) {
    body = `
      <tns:createTodoRequest>
        <tns:title>${escapeXml(title)}</tns:title>
        ${description ? `<tns:description>${escapeXml(description)}</tns:description>` : ""}
      </tns:createTodoRequest>`;
  } else {
    body = `
      <tns:updateTodoRequest>
        <tns:id>${id}</tns:id>
        <tns:title>${escapeXml(title)}</tns:title>
        ${description ? `<tns:description>${escapeXml(description)}</tns:description>` : ""}
        <tns:completed>${completed}</tns:completed>
      </tns:updateTodoRequest>`;
  }

  try {
    await sendSoapRequest(body);
    bootstrap.Modal.getInstance(document.getElementById("todoModal")).hide();
    await loadTodos();
  } catch (e) {
    console.error(e);
    alert("Erreur lors de l'enregistrement");
  }
}

async function deleteTodo(id) {
  if (!confirm("Supprimer cette tâche ?")) return;

  const body = `
    <tns:deleteTodoRequest>
      <tns:id>${id}</tns:id>
    </tns:deleteTodoRequest>`;

  try {
    await sendSoapRequest(body);
    await loadTodos();
  } catch (e) {
    console.error(e);
    alert("Erreur lors de la suppression");
  }
}

window.openAddModal = openAddModal;
window.saveTodo = saveTodo;
window.applyFilter = applyFilter;

window.onload = loadTodos;
