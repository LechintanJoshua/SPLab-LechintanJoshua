const $ = (id) => document.getElementById(id);

let currentCollectionId = null;
let selectedGroupId = null;
const collapsedGroups = new Set();

async function api(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    throw new Error((data && data.error) || `Request failed (${res.status})`);
  }
  return data;
}

function showStatus(msg, isError = false) {
  const el = $("statusMsg");
  el.textContent = msg;
  el.className = `status ${isError ? "err" : "ok"}`;
}

function switchTab(formId) {
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.tab === formId);
  });
  ["addElementForm", "addGroupForm", "addCollectionForm"].forEach((id) => {
    $(id).classList.toggle("hidden", id !== formId);
  });
}

function collectGroups(node, list = [], depth = 0) {
  if (!node) return list;
  if (node.nodeType === "GROUP") {
    list.push({ id: node.id, title: node.title, type: node.subtitle, depth });
  }
  (node.children || []).forEach((child) => collectGroups(child, list, depth + 1));
  return list;
}

function populateGroupDropdowns(fullTree) {
  const groups = collectGroups(fullTree);
  const elemSel = $("elemGroupSelect");
  const parentSel = $("groupParentSelect");
  const prevElem = elemSel.value;

  elemSel.innerHTML = "";
  parentSel.innerHTML = "";

  const colOpt = document.createElement("option");
  colOpt.value = "COLLECTION";
  colOpt.textContent = `Collection: ${fullTree.title}`;
  parentSel.appendChild(colOpt);

  groups.forEach((g) => {
    const indent = "\u00A0\u00A0".repeat(g.depth);
    const label = `${indent}[${g.type}] ${g.title}`;

    const opt1 = document.createElement("option");
    opt1.value = g.id;
    opt1.textContent = label;
    elemSel.appendChild(opt1);

    const opt2 = document.createElement("option");
    opt2.value = g.id;
    opt2.textContent = label;
    parentSel.appendChild(opt2);
  });

  if (selectedGroupId && groups.some((g) => String(g.id) === String(selectedGroupId))) {
    elemSel.value = String(selectedGroupId);
    parentSel.value = String(selectedGroupId);
  } else if (prevElem && groups.some((g) => String(g.id) === prevElem)) {
    elemSel.value = prevElem;
  } else if (groups.length > 0) {
    const firstCombo = groups.find((g) => g.type === "COMBO") || groups[0];
    elemSel.value = String(firstCombo.id);
  }
}

function renderSummary(s) {
  $("summaryScope").textContent = s.targetName;
  $("sumValue").textContent = `$${Number(s.totalValue).toFixed(2)}`;
  $("sumSprays").textContent = s.totalSprays;
  $("sumGroups").textContent = s.groupCount;
  $("sumBottles").textContent = s.bottleCount;
  $("sumSpraySpecs").textContent = s.spraySpecCount;
  $("sumNotesPhotos").textContent = `${s.noteCount} / ${s.photoCount}`;
}

async function deleteElement(node) {
  try {
    await api(`/api/collections/${currentCollectionId}/elements/${node.id}`, { method: "DELETE" });
    if (String(selectedGroupId) === String(node.id)) selectedGroupId = null;
    showStatus(`Removed "${node.title}".`);
    await loadViewAndSummary();
  } catch (err) {
    showStatus(err.message, true);
  }
}

function renderLeafRow(node) {
  const row = document.createElement("div");
  row.className = "leaf-row";

  const main = document.createElement("div");
  main.className = "leaf-main";

  if (node.nodeType === "PHOTO" && node.imageUrl) {
    const img = document.createElement("img");
    img.src = node.imageUrl;
    img.alt = node.title || "Bottle";
    img.className = "bottle-thumb";
    main.appendChild(img);
  }

  const label = document.createElement("span");
  if (node.nodeType === "NOTE") {
    label.className = "leaf-note";
    label.textContent = node.detail;
  } else {
    label.className = "leaf-text";
    label.textContent = node.title;
  }
  main.appendChild(label);

  const actions = document.createElement("div");
  actions.className = "leaf-actions";

  if (node.nodeType === "SPRAYS" || node.nodeType === "VALUE") {
    const pill = document.createElement("span");
    pill.className = `badge ${node.nodeType === "VALUE" ? "badge-gold" : "badge-teal"}`;
    pill.textContent = node.detail;
    actions.appendChild(pill);
  } else if (node.nodeType === "PHOTO") {
    const pill = document.createElement("span");
    pill.className = "badge";
    pill.textContent = "Photo";
    actions.appendChild(pill);
  }

  const delBtn = document.createElement("button");
  delBtn.type = "button";
  delBtn.className = "btn-danger btn-xs";
  delBtn.textContent = "×";
  delBtn.title = `Remove ${node.title}`;
  delBtn.onclick = () => deleteElement(node);
  actions.appendChild(delBtn);

  row.append(main, actions);
  return row;
}

function renderGroupBlock(node) {
  const isSeason = node.subtitle === "SEASON";
  const isSelected = String(node.id) === String(selectedGroupId);
  const isCollapsed = collapsedGroups.has(node.id);

  const block = document.createElement("div");
  block.className = `group-block ${isSeason ? "season" : "combo"}${isSelected ? " selected" : ""}`;

  const head = document.createElement("div");
  head.className = "group-head";

  const left = document.createElement("div");
  left.className = "group-left";

  const toggle = document.createElement("button");
  toggle.type = "button";
  toggle.className = "toggle-btn";
  toggle.textContent = isCollapsed ? "▸" : "▾";
  toggle.onclick = () => {
    if (collapsedGroups.has(node.id)) collapsedGroups.delete(node.id);
    else collapsedGroups.add(node.id);
    loadViewAndSummary().catch((err) => showStatus(err.message, true));
  };

  const title = document.createElement("span");
  title.className = "group-title";
  title.textContent = node.title;

  const badge = document.createElement("span");
  badge.className = `badge ${isSeason ? "badge-gold" : "badge-teal"}`;
  badge.textContent = node.subtitle || "GROUP";

  left.append(toggle, title, badge);

  const actions = document.createElement("div");
  actions.className = "node-actions";

  const addHereBtn = document.createElement("button");
  addHereBtn.type = "button";
  addHereBtn.className = "btn-secondary btn-xs";
  addHereBtn.textContent = "+";
  addHereBtn.title = `Add inside ${node.title}`;
  addHereBtn.onclick = () => {
    if (isSeason) {
      $("groupParentSelect").value = String(node.id);
      switchTab("addGroupForm");
      $("groupName").focus();
    } else {
      $("elemGroupSelect").value = String(node.id);
      switchTab("addElementForm");
      $("elemLabel").focus();
    }
  };

  const inspectBtn = document.createElement("button");
  inspectBtn.type = "button";
  inspectBtn.className = "btn-secondary btn-xs";
  inspectBtn.textContent = isSelected ? "Scoped" : "Inspect";
  inspectBtn.onclick = () => {
    selectedGroupId = node.id;
    loadViewAndSummary().catch((err) => showStatus(err.message, true));
  };

  const delBtn = document.createElement("button");
  delBtn.type = "button";
  delBtn.className = "btn-danger btn-xs";
  delBtn.textContent = "×";
  delBtn.title = `Delete ${node.title}`;
  delBtn.onclick = () => deleteElement(node);

  actions.append(addHereBtn, inspectBtn, delBtn);
  head.append(left, actions);
  block.appendChild(head);

  if (!isCollapsed && node.children && node.children.length > 0) {
    const body = document.createElement("div");
    body.className = "group-body";
    node.children.forEach((child) => {
      body.appendChild(child.nodeType === "GROUP" ? renderGroupBlock(child) : renderLeafRow(child));
    });
    block.appendChild(body);
  }
  return block;
}

async function loadViewAndSummary() {
  if (!currentCollectionId) return;
  const fullTree = await api(`/api/collections/${currentCollectionId}/view`);
  populateGroupDropdowns(fullTree);

  let viewNode = fullTree;
  let summary;
  if (selectedGroupId) {
    try {
      [viewNode, summary] = await Promise.all([
        api(`/api/groups/${selectedGroupId}/view`),
        api(`/api/groups/${selectedGroupId}/summary`),
      ]);
      $("resetScopeBtn").classList.remove("hidden");
    } catch {
      selectedGroupId = null;
      return loadViewAndSummary();
    }
  } else {
    summary = await api(`/api/collections/${currentCollectionId}/summary`);
    $("resetScopeBtn").classList.add("hidden");
  }

  $("viewTitle").textContent = selectedGroupId ? `Subtree: ${viewNode.title}` : fullTree.title;
  $("collectionDesc").textContent = fullTree.detail || "";
  renderSummary(summary);

  const container = $("treeContainer");
  container.innerHTML = "";

  if (viewNode.nodeType === "GROUP") {
    container.appendChild(renderGroupBlock(viewNode));
  } else if (viewNode.children && viewNode.children.length > 0) {
    viewNode.children.forEach((child) => {
      container.appendChild(child.nodeType === "GROUP" ? renderGroupBlock(child) : renderLeafRow(child));
    });
  } else {
    container.innerHTML = "<p class='muted'>Empty collection. Add a Season or Combo on the right.</p>";
  }
}

async function loadCollections(preferredId = null) {
  const cols = await api("/api/collections");
  const sel = $("collectionSelect");
  sel.innerHTML = "";

  if (cols.length === 0) {
    currentCollectionId = null;
    $("viewTitle").textContent = "Tree View";
    $("collectionDesc").textContent = "";
    $("treeContainer").innerHTML = "<p class='muted'>No collections yet. Create one using + Collection.</p>";
    $("elemGroupSelect").innerHTML = "";
    $("groupParentSelect").innerHTML = "";
    $("resetScopeBtn").classList.add("hidden");
    renderSummary({
      targetName: "-",
      totalValue: 0,
      totalSprays: 0,
      groupCount: 0,
      noteCount: 0,
      photoCount: 0,
      spraySpecCount: 0,
      bottleCount: 0,
    });
    $("deleteCollectionBtn").disabled = true;
    return;
  }

  $("deleteCollectionBtn").disabled = false;
  cols.forEach((c) => {
    const opt = document.createElement("option");
    opt.value = c.id;
    opt.textContent = c.title;
    sel.appendChild(opt);
  });

  const target = preferredId && cols.some((c) => String(c.id) === String(preferredId)) ? preferredId : cols[0].id;
  currentCollectionId = target;
  sel.value = String(target);
  await loadViewAndSummary();
}

function updateElementFields() {
  const type = $("elemType").value;
  $("elemLabelWrap").classList.toggle("hidden", type === "NOTE");
  $("photoPresetWrap").classList.toggle("hidden", type !== "PHOTO");
  $("elemValueWrap").classList.toggle("hidden", type !== "NOTE" && type !== "PHOTO");
  $("elemSpraysWrap").classList.toggle("hidden", type !== "SPRAYS");
  $("elemAmountWrap").classList.toggle("hidden", type !== "VALUE");

  if (type === "PHOTO") {
    $("elemValue").placeholder = "/images/bottle-amber.svg";
    if (!$("elemValue").value) $("elemValue").value = $("photoPreset").value;
  } else if (type === "NOTE") {
    $("elemValue").placeholder = "Top, heart & base notes...";
    if ($("elemValue").value.startsWith("/images/")) $("elemValue").value = "";
  }
}

document.querySelectorAll(".tab-btn").forEach((btn) => {
  btn.addEventListener("click", () => switchTab(btn.dataset.tab));
});

$("elemType").addEventListener("change", updateElementFields);
$("photoPreset").addEventListener("change", (e) => {
  if (e.target.value) $("elemValue").value = e.target.value;
});

$("collectionSelect").addEventListener("change", (e) => {
  currentCollectionId = e.target.value;
  selectedGroupId = null;
  loadViewAndSummary().catch((err) => showStatus(err.message, true));
});

$("refreshBtn").addEventListener("click", () => {
  loadCollections(currentCollectionId).catch((err) => showStatus(err.message, true));
});

$("resetScopeBtn").addEventListener("click", () => {
  selectedGroupId = null;
  loadViewAndSummary().catch((err) => showStatus(err.message, true));
});

$("deleteCollectionBtn").addEventListener("click", async () => {
  if (!currentCollectionId) return;
  try {
    await api(`/api/collections/${currentCollectionId}`, { method: "DELETE" });
    selectedGroupId = null;
    showStatus("Collection deleted.");
    await loadCollections();
  } catch (err) {
    showStatus(err.message, true);
  }
});

$("addCollectionForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const created = await api("/api/collections", {
      method: "POST",
      body: JSON.stringify({ name: $("colName").value, description: $("colDesc").value }),
    });
    e.target.reset();
    selectedGroupId = null;
    showStatus(`Created collection "${created.title}".`);
    await loadCollections(created.id);
  } catch (err) {
    showStatus(err.message, true);
  }
});

$("addGroupForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  if (!currentCollectionId) return;
  try {
    const parentVal = $("groupParentSelect").value;
    const url =
      parentVal === "COLLECTION"
        ? `/api/collections/${currentCollectionId}/groups`
        : `/api/groups/${parentVal}/groups`;
    const created = await api(url, {
      method: "POST",
      body: JSON.stringify({ name: $("groupName").value, groupType: $("groupType").value }),
    });
    $("groupName").value = "";
    showStatus(`Added group "${created.title}".`);
    await loadViewAndSummary();
  } catch (err) {
    showStatus(err.message, true);
  }
});

$("addElementForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const groupId = $("elemGroupSelect").value;
  if (!groupId) return showStatus("Select a target group first.", true);
  const type = $("elemType").value;
  try {
    await api(`/api/groups/${groupId}/elements`, {
      method: "POST",
      body: JSON.stringify({
        type,
        label: $("elemLabel").value.trim() || null,
        value: $("elemValue").value,
        sprays: type === "SPRAYS" ? Number($("elemSprays").value) : null,
        amount: type === "VALUE" ? Number($("elemAmount").value) : null,
      }),
    });
    $("elemLabel").value = "";
    $("elemAmount").value = "";
    if (type === "NOTE") $("elemValue").value = "";
    showStatus(`Added ${type} element.`);
    await loadViewAndSummary();
  } catch (err) {
    showStatus(err.message, true);
  }
});

updateElementFields();
loadCollections().catch((err) => showStatus(err.message, true));
