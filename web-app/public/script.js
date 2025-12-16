const API = "/api/transfers";
let editId = null;

function clearForm() {
  editId = null;
  $("#sender").val("");
  $("#receiver").val("");
  $("#amount").val("");
  $("#status").val("Completed");
}

function renderRow(t) {
  const tr = $("<tr></tr>");

  tr.append($("<td></td>").text(t.id));
  tr.append($("<td></td>").text(t.sender_account));
  tr.append($("<td></td>").text(t.receiver_account));
  tr.append($("<td></td>").text(t.amount));
  tr.append($("<td></td>").text(t.status));

  const actions = $("<td></td>");

  const editBtn = $("<button class='rowbtn'>Edit</button>").on("click", () => {
    editId = t.id;
    $("#sender").val(t.sender_account);
    $("#receiver").val(t.receiver_account);
    $("#amount").val(t.amount);
    $("#status").val(t.status);
  });

  const delBtn = $("<button>Delete</button>").on("click", async () => {
    if (!confirm(`Delete transfer #${t.id}?`)) return;
    await $.ajax({ url: `${API}/${t.id}`, method: "DELETE" });
    load();
  });

  actions.append(editBtn, delBtn);
  tr.append(actions);

  return tr;
}

async function load() {
  const data = await $.get(API);
  const tbody = $("#tbody");
  tbody.empty();
  data.forEach(t => tbody.append(renderRow(t)));
}

$("#addBtn").on("click", async () => {
  const body = {
    sender_account: $("#sender").val().trim(),
    receiver_account: $("#receiver").val().trim(),
    amount: Number($("#amount").val()),
    status: $("#status").val().trim() || "Completed"
  };

  if (!body.sender_account || !body.receiver_account || !body.amount) {
    alert("Fill sender, receiver, amount");
    return;
  }

  await $.ajax({
    url: API,
    method: "POST",
    contentType: "application/json",
    data: JSON.stringify(body)
  });

  clearForm();
  load();
});

$("#updateBtn").on("click", async () => {
  if (!editId) return alert("Select a row first (Edit)");

  const body = {
    sender_account: $("#sender").val().trim(),
    receiver_account: $("#receiver").val().trim(),
    amount: Number($("#amount").val()),
    status: $("#status").val().trim() || "Completed"
  };

  await $.ajax({
    url: `${API}/${editId}`,
    method: "PUT",
    contentType: "application/json",
    data: JSON.stringify(body)
  });

  clearForm();
  load();
});

$("#clearBtn").on("click", clearForm);

$(document).ready(load);
