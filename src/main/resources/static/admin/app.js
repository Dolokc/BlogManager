const state = {
  token: localStorage.getItem("remakehalo_token") || "",
  user: readStoredUser(),
  articles: [],
  recycle: [],
  categories: [],
  tags: [],
  view: "dashboard",
  page: 1,
  pageSize: 10,
  total: 0,
  missingText: "",
};

const viewMeta = {
  dashboard: ["仪表板", "查看内容概览与常用入口"],
  articles: ["文章管理", "创建、编辑、搜索和移入回收站"],
  categories: ["分类管理", "维护文章归档分类"],
  tags: ["标签管理", "维护文章标签索引"],
  recycle: ["回收站", "恢复或永久删除文章"],
  missing: ["功能待接入", "前端入口已经预留，等待后端接口"],
};

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

const els = {
  authScreen: $("#authScreen"),
  consoleApp: $("#consoleApp"),
  loginForm: $("#loginForm"),
  loginMessage: $("#loginMessage"),
  searchInput: $("#searchInput"),
  refreshButton: $("#refreshButton"),
  newArticleButton: $("#newArticleButton"),
  logoutButton: $("#logoutButton"),
  articleList: $("#articleList"),
  recycleList: $("#recycleList"),
  categoryGrid: $("#categoryGrid"),
  tagCloud: $("#tagCloud"),
  pageInfo: $("#pageInfo"),
  prevPageButton: $("#prevPageButton"),
  nextPageButton: $("#nextPageButton"),
  accountName: $("#accountName"),
  avatarText: $("#avatarText"),
  apiStatusDot: $("#apiStatusDot"),
  apiStatusTitle: $("#apiStatusTitle"),
  apiStatusText: $("#apiStatusText"),
  pageTitle: $("#pageTitle"),
  pageSubtitle: $("#pageSubtitle"),
  missingTitle: $("#missingTitle"),
  missingText: $("#missingText"),
  articleDrawer: $("#articleDrawer"),
  articleForm: $("#articleForm"),
  articleDrawerTitle: $("#articleDrawerTitle"),
  articleDrawerKicker: $("#articleDrawerKicker"),
  articleTagPicker: $("#articleTagPicker"),
  taxonomyDrawer: $("#taxonomyDrawer"),
  taxonomyForm: $("#taxonomyForm"),
  taxonomyTitle: $("#taxonomyTitle"),
  taxonomyKicker: $("#taxonomyKicker"),
  taxonomyDescriptionLabel: $("#taxonomyDescriptionLabel"),
  newCategoryButton: $("#newCategoryButton"),
  newTagButton: $("#newTagButton"),
  toast: $("#toast"),
};

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem("remakehalo_user") || "null");
  } catch {
    return null;
  }
}

function authHeaders(json = true) {
  const headers = {};
  if (json) headers["Content-Type"] = "application/json";
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  return headers;
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      ...authHeaders(options.json !== false),
      ...(options.headers || {}),
    },
  });
  const payload = await response.json().catch(() => null);
  if (!response.ok || !payload || payload.code !== 200) {
    if (response.status === 401) {
      clearSession();
      showLogin();
    }
    const message = payload?.msg || `请求失败：${response.status}`;
    throw new Error(message);
  }
  return payload.data;
}

function setApiStatus(mode, title, text) {
  els.apiStatusDot.className = `status-dot ${mode || ""}`.trim();
  els.apiStatusTitle.textContent = title;
  els.apiStatusText.textContent = text;
}

function toast(message) {
  els.toast.textContent = message;
  els.toast.classList.add("show");
  window.clearTimeout(toast.timer);
  toast.timer = window.setTimeout(() => els.toast.classList.remove("show"), 2600);
}

function formatDate(value) {
  if (!value) return "未记录";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString("zh-CN", {
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function escapeHtml(value = "") {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function getSearchQuery() {
  return els.searchInput.value.trim().toLowerCase();
}

function filtered(list) {
  const query = getSearchQuery();
  if (!query) return list;
  return list.filter((item) => {
    const text = [
      item.title,
      item.summary,
      item.categoryName,
      item.name,
      item.description,
      ...(item.tags || []).map((tag) => tag.name),
    ].join(" ").toLowerCase();
    return text.includes(query);
  });
}

function emptyTemplate(text, hint = "") {
  return `
    <div class="empty-state">
      <strong>${escapeHtml(text)}</strong>
      ${hint ? `<p>${escapeHtml(hint)}</p>` : ""}
    </div>
  `;
}

function coverTemplate(article) {
  if (article.coverImage) {
    return `<div class="cover"><img src="${escapeHtml(article.coverImage)}" alt=""></div>`;
  }
  return `<div class="cover cover-fallback" aria-hidden="true">Halo</div>`;
}

function articleTemplate(article, mode = "active") {
  const tags = (article.tags || [])
    .map((tag) => `<span class="chip green">${escapeHtml(tag.name)}</span>`)
    .join("");
  const primaryAction = mode === "recycle"
    ? `<button class="ghost-button" data-restore="${article.id}" type="button">恢复</button>`
    : `<button class="ghost-button" data-edit="${article.id}" type="button">编辑</button>`;
  const dangerAction = mode === "recycle"
    ? `<button class="danger-button" data-delete-forever="${article.id}" type="button">永久删除</button>`
    : `<button class="danger-button" data-trash="${article.id}" type="button">移入回收站</button>`;

  return `
    <article class="article-card">
      ${coverTemplate(article)}
      <div class="article-body">
        <h3 class="article-title">
          ${escapeHtml(article.title || "未命名文章")}
          ${article.deleted ? '<span class="chip coral">已删除</span>' : ""}
        </h3>
        <p class="article-summary">${escapeHtml(article.summary || "暂无摘要")}</p>
        <div class="tag-row">${tags || '<span class="chip">无标签</span>'}</div>
        <div class="meta-row">
          <span>${escapeHtml(article.categoryName || "未分类")}</span>
          <span>${escapeHtml(article.authorName || "未知作者")}</span>
          <span>${Number(article.viewCount || 0)} 浏览</span>
          <span>${formatDate(article.updateTime || article.createTime)}</span>
        </div>
      </div>
      <div class="article-actions">
        ${primaryAction}
        ${dangerAction}
      </div>
    </article>
  `;
}

function renderArticles() {
  const list = filtered(state.articles);
  els.articleList.innerHTML = list.length
    ? list.map((article) => articleTemplate(article)).join("")
    : emptyTemplate("暂无文章", "点击右上角“新建文章”开始创建。");
  const maxPage = Math.max(1, Math.ceil((state.total || list.length) / state.pageSize));
  els.pageInfo.textContent = `${state.page} / ${maxPage}`;
  els.prevPageButton.disabled = state.page <= 1;
  els.nextPageButton.disabled = state.page >= maxPage;
}

function renderRecycle() {
  const list = filtered(state.recycle);
  els.recycleList.innerHTML = list.length
    ? list.map((article) => articleTemplate(article, "recycle")).join("")
    : emptyTemplate("回收站为空", "移入回收站的文章会出现在这里。");
}

function renderCategories() {
  const list = filtered(state.categories);
  els.categoryGrid.innerHTML = list.length
    ? list.map((category) => `
      <article class="data-row">
        <div>
          <h3>${escapeHtml(category.name)}</h3>
          <p>${escapeHtml(category.description || "暂无描述")} · ${formatDate(category.createTime)}</p>
        </div>
        <div class="row-actions">
          <button class="ghost-button" data-edit-category="${category.id}" type="button">编辑</button>
          <button class="danger-button" data-delete-category="${category.id}" type="button">删除</button>
        </div>
      </article>
    `).join("")
    : emptyTemplate("暂无分类", "新建分类后可用于文章归档。");
}

function renderTags() {
  const list = filtered(state.tags);
  els.tagCloud.innerHTML = list.length
    ? list.map((tag) => `
      <article class="tag-item">
        <div>
          <h3>${escapeHtml(tag.name)}</h3>
          <p>${formatDate(tag.createTime)}</p>
        </div>
        <div class="row-actions">
          <button class="ghost-button" data-edit-tag="${tag.id}" type="button">编辑</button>
          <button class="danger-button" data-delete-tag="${tag.id}" type="button">删除</button>
        </div>
      </article>
    `).join("")
    : emptyTemplate("暂无标签", "新建标签后可用于文章索引。");
}

function renderMetrics() {
  $("#metricArticles").textContent = state.total || state.articles.length;
  $("#metricCategories").textContent = state.categories.length;
  $("#metricTags").textContent = state.tags.length;
  $("#metricRecycle").textContent = state.recycle.length;
}

function renderMissing() {
  els.missingTitle.textContent = "功能待接入";
  els.missingText.textContent = state.missingText || "这个页面还缺少后端接口，前端已经预留入口。";
}

function renderAll() {
  renderArticles();
  renderRecycle();
  renderCategories();
  renderTags();
  renderMetrics();
  renderMissing();
  populateArticleOptions();
}

function showConsole() {
  document.body.classList.remove("auth-only");
  els.authScreen.classList.add("hidden");
  els.consoleApp.classList.remove("hidden");
}

function showLogin() {
  document.body.classList.add("auth-only");
  els.authScreen.classList.remove("hidden");
  els.consoleApp.classList.add("hidden");
}

function setAccount(user) {
  const name = user?.nickname || user?.username || "管理员";
  els.accountName.textContent = name;
  els.avatarText.textContent = name.slice(0, 1).toUpperCase();
}

function clearSession() {
  state.token = "";
  state.user = null;
  localStorage.removeItem("remakehalo_token");
  localStorage.removeItem("remakehalo_user");
}

async function login(username, password) {
  const data = await api("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });
  state.token = data.token;
  state.user = data;
  localStorage.setItem("remakehalo_token", state.token);
  localStorage.setItem("remakehalo_user", JSON.stringify(data));
  setAccount(data);
  showConsole();
  switchView("dashboard");
  await loadAll();
}

async function loadAll() {
  if (!state.token) return;
  setApiStatus("", "同步中", "正在读取接口数据");
  try {
    const [articlePage, recycle, categories, tags] = await Promise.all([
      api(`/api/back/articles?pages=${state.page}&pageSize=${state.pageSize}`),
      api("/api/back/recycle/articles"),
      api("/api/back/categories"),
      api("/api/back/tags"),
    ]);
    state.articles = articlePage?.list || [];
    state.total = articlePage?.total || state.articles.length;
    state.recycle = recycle || [];
    state.categories = categories || [];
    state.tags = tags || [];
    setApiStatus("online", "已连接", "接口数据已同步");
  } catch (error) {
    state.articles = [];
    state.recycle = [];
    state.categories = [];
    state.tags = [];
    state.total = 0;
    setApiStatus("offline", "连接失败", error.message);
    toast(error.message);
  }
  renderAll();
}

async function bootstrap() {
  if (!state.token) {
    setApiStatus("", "未连接", "等待登录");
    showLogin();
    return;
  }

  setAccount(state.user || { username: "admin" });
  showConsole();
  switchView("dashboard");
  await loadAll();
}

function switchView(view, missingText = "") {
  state.view = view;
  if (view === "missing") state.missingText = missingText;
  $$(".nav-item").forEach((item) => item.classList.toggle("active", item.dataset.view === view));
  $$(".view").forEach((item) => item.classList.toggle("active", item.id === `view-${view}`));
  const [title, subtitle] = viewMeta[view] || viewMeta.missing;
  els.pageTitle.textContent = title;
  els.pageSubtitle.textContent = view === "missing" ? missingText : subtitle;
  renderMissing();
}

function populateArticleOptions() {
  const categorySelect = els.articleForm.elements.categoryId;
  categorySelect.innerHTML = state.categories.length
    ? state.categories.map((category) => `<option value="${category.id}">${escapeHtml(category.name)}</option>`).join("")
    : '<option value="">暂无分类</option>';

  const checkboxes = state.tags
    .map((tag) => `
      <label>
        <input type="checkbox" name="tagIds" value="${tag.id}">
        ${escapeHtml(tag.name)}
      </label>
    `)
    .join("");
  els.articleTagPicker.innerHTML = `<legend>标签</legend>${checkboxes || '<span class="chip">暂无标签</span>'}`;
}

function openArticleDrawer(article = null, detail = null) {
  els.articleForm.reset();
  populateArticleOptions();
  els.articleDrawer.classList.add("open");
  els.articleDrawer.setAttribute("aria-hidden", "false");

  const fields = els.articleForm.elements;
  if (article) {
    els.articleDrawerTitle.textContent = "编辑文章";
    els.articleDrawerKicker.textContent = `Article #${article.id}`;
    fields.id.value = article.id;
    fields.title.value = detail?.title || article.title || "";
    fields.summary.value = detail?.summary || article.summary || "";
    fields.content.value = detail?.content || "";
    fields.coverImage.value = detail?.coverImage || article.coverImage || "";
    fields.status.value = String(article.status ?? 1);
    if (article.categoryId) fields.categoryId.value = article.categoryId;
    const picked = new Set((detail?.tags || article.tags || []).map((tag) => String(tag.id)));
    $$('input[name="tagIds"]').forEach((input) => {
      input.checked = picked.has(input.value);
    });
  } else {
    els.articleDrawerTitle.textContent = "新建文章";
    els.articleDrawerKicker.textContent = "Article";
    fields.id.value = "";
  }
}

function closeArticleDrawer() {
  els.articleDrawer.classList.remove("open");
  els.articleDrawer.setAttribute("aria-hidden", "true");
}

function openTaxonomyDrawer(type, item = null) {
  els.taxonomyForm.reset();
  els.taxonomyDrawer.classList.add("open");
  els.taxonomyDrawer.setAttribute("aria-hidden", "false");
  els.taxonomyForm.elements.type.value = type;
  els.taxonomyForm.elements.id.value = item?.id || "";
  els.taxonomyForm.elements.name.value = item?.name || "";
  els.taxonomyForm.elements.description.value = item?.description || "";
  els.taxonomyTitle.textContent = item ? "编辑" : "新增";
  els.taxonomyKicker.textContent = type === "category" ? "Category" : "Tag";
  els.taxonomyDescriptionLabel.classList.toggle("hidden", type === "tag");
}

function closeTaxonomyDrawer() {
  els.taxonomyDrawer.classList.remove("open");
  els.taxonomyDrawer.setAttribute("aria-hidden", "true");
}

function formBody(data) {
  const body = new URLSearchParams();
  Object.entries(data).forEach(([key, value]) => {
    if (value !== undefined && value !== null) body.set(key, value);
  });
  return body;
}

async function saveArticle(event) {
  event.preventDefault();
  const form = new FormData(els.articleForm);
  const id = form.get("id");
  const tagIds = form.getAll("tagIds").map(Number);
  const payload = {
    title: form.get("title"),
    summary: form.get("summary"),
    content: form.get("content"),
    coverImage: form.get("coverImage"),
    categoryId: Number(form.get("categoryId")) || null,
    status: Number(form.get("status")),
    tagIds,
  };

  try {
    if (id) {
      await api(`/api/back/articles/${id}`, {
        method: "PUT",
        body: JSON.stringify(payload),
      });
      toast("文章已保存");
    } else {
      await api("/api/back/create", {
        method: "POST",
        body: JSON.stringify(payload),
      });
      toast("文章已创建");
    }
    closeArticleDrawer();
    await loadAll();
  } catch (error) {
    toast(error.message);
  }
}

async function saveTaxonomy(event) {
  event.preventDefault();
  const form = new FormData(els.taxonomyForm);
  const type = form.get("type");
  const id = form.get("id");
  const name = form.get("name");
  const description = form.get("description");
  const base = type === "category" ? "/api/back/categories" : "/api/back/tags";
  const body = type === "category" ? formBody({ name, description }) : formBody({ name });

  try {
    await api(id ? `${base}/${id}` : base, {
      method: id ? "PUT" : "POST",
      json: false,
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body,
    });
    closeTaxonomyDrawer();
    toast("已保存");
    await loadAll();
  } catch (error) {
    toast(error.message);
  }
}

async function deleteItem(path, message) {
  if (!window.confirm(message)) return;
  try {
    await api(path, { method: "DELETE" });
    toast("已删除");
    await loadAll();
  } catch (error) {
    toast(error.message);
  }
}

async function restoreArticle(id) {
  try {
    await api(`/api/back/articles/${id}/restore`, { method: "PUT" });
    toast("文章已恢复");
    await loadAll();
  } catch (error) {
    toast(error.message);
  }
}

async function editArticle(id) {
  const article = state.articles.find((item) => String(item.id) === String(id));
  let detail = null;
  try {
    detail = await api(`/api/back/articles/${id}`);
  } catch (error) {
    toast(error.message);
  }
  openArticleDrawer(article, detail);
}

function logout() {
  clearSession();
  setApiStatus("", "未连接", "等待登录");
  els.loginForm.reset();
  showLogin();
  toast("已退出登录");
}

document.addEventListener("click", (event) => {
  const target = event.target.closest("button");
  if (!target) return;

  if (target.dataset.view) switchView(target.dataset.view);
  if (target.dataset.missing) switchView("missing", target.dataset.missing);
  if (target.id === "refreshButton" || target.id === "noticeRefreshButton") loadAll();
  if (target.id === "newArticleButton" || target.id === "quickCreateArticle") openArticleDrawer();
  if (target.id === "logoutButton") logout();
  if (target.id === "newCategoryButton") openTaxonomyDrawer("category");
  if (target.id === "newTagButton") openTaxonomyDrawer("tag");
  if (target.id === "checkNoticeButton") toast("通知接口暂未接入");
  if (target.id === "prevPageButton" && state.page > 1) {
    state.page -= 1;
    loadAll();
  }
  if (target.id === "nextPageButton") {
    state.page += 1;
    loadAll();
  }
  if (target.dataset.closeDrawer !== undefined) closeArticleDrawer();
  if (target.dataset.closeTaxonomy !== undefined) closeTaxonomyDrawer();
  if (target.dataset.edit) editArticle(target.dataset.edit);
  if (target.dataset.trash) deleteItem(`/api/back/articles/${target.dataset.trash}`, "确认移入回收站？");
  if (target.dataset.restore) restoreArticle(target.dataset.restore);
  if (target.dataset.deleteForever) deleteItem(`/api/back/articles/${target.dataset.deleteForever}/permanent`, "确认永久删除？");
  if (target.dataset.editCategory) {
    const item = state.categories.find((category) => String(category.id) === target.dataset.editCategory);
    openTaxonomyDrawer("category", item);
  }
  if (target.dataset.deleteCategory) deleteItem(`/api/back/categories/${target.dataset.deleteCategory}`, "确认删除分类？");
  if (target.dataset.editTag) {
    const item = state.tags.find((tag) => String(tag.id) === target.dataset.editTag);
    openTaxonomyDrawer("tag", item);
  }
  if (target.dataset.deleteTag) deleteItem(`/api/back/tags/${target.dataset.deleteTag}`, "确认删除标签？");
});

document.addEventListener("keydown", (event) => {
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k") {
    event.preventDefault();
    els.searchInput.focus();
  }
  if (event.key === "Escape") {
    closeArticleDrawer();
    closeTaxonomyDrawer();
  }
});

els.loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  els.loginMessage.textContent = "";
  const form = new FormData(els.loginForm);
  try {
    await login(form.get("username"), form.get("password"));
  } catch (error) {
    els.loginMessage.textContent = error.message;
    setApiStatus("offline", "登录失败", error.message);
  }
});

els.articleForm.addEventListener("submit", saveArticle);
els.taxonomyForm.addEventListener("submit", saveTaxonomy);
els.searchInput.addEventListener("input", renderAll);

bootstrap();
