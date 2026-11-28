const $ = id => document.getElementById(id);
let user = JSON.parse(localStorage.getItem('user') || 'null');
let categories = [];
let queue = [];

function say(text, isError) {
  const m = $('message');
  m.textContent = text || '';
  m.className = isError ? 'error' : 'ok';
}

function el(tag, text, cls) {
  const e = document.createElement(tag);
  if (text !== undefined) e.textContent = text;
  if (cls) e.className = cls;
  return e;
}

const money = n => '₹' + Number(n).toLocaleString('en-IN');

async function api(path, options = {}) {
  const res = await fetch(path, options);
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch (e) { data = null; }
  if (!res.ok) throw new Error((data && data.error) || 'Request failed (' + res.status + ')');
  return data;
}

function send(path, body, method = 'POST') {
  return api(path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
}

/* ---------- auth ---------- */
async function authenticate(kind) {
  try {
    const email = $('email').value;
    const password = $('password').value;
    if (kind === 'register') {
      await send('/api/auth/register', { name: $('name').value, email, password });
    }
    user = await send('/api/auth/login', { email, password });
    localStorage.setItem('user', JSON.stringify(user));
    say('');
    start();
  } catch (e) { say(e.message, true); }
}
$('login').onclick = () => authenticate('login');
$('register').onclick = () => authenticate('register');
$('logout').onclick = () => { localStorage.removeItem('user'); location.reload(); };

/* ---------- income ---------- */
$('saveIncome').onclick = async () => {
  try {
    if ($('income').value === '') throw new Error('Enter your monthly income');
    await send('/api/users/' + user.id + '/income', { monthlyIncome: Number($('income').value) }, 'PUT');
    say('Income saved');
    await loadSummary();
  } catch (e) { say(e.message, true); }
};

/* ---------- goals ---------- */
async function loadGoals() {
  const goals = await api('/api/goals?userId=' + user.id);
  const list = $('goalList');
  list.innerHTML = '';
  if (!goals.length) list.appendChild(el('li', 'No goals yet'));
  goals.forEach(g => {
    const li = el('li');
    const target = g.targetAmount ? ' (target ' + money(g.targetAmount) + ')' : '';
    li.appendChild(el('span', g.title + ' · ' + money(g.monthlyAmount) + ' / month' + target));
    const b = el('button', 'Delete', 'secondary');
    b.onclick = async () => {
      try {
        await api('/api/goals/' + g.id + '?userId=' + user.id, { method: 'DELETE' });
        await loadGoals();
        await loadSummary();
      } catch (e) { say(e.message, true); }
    };
    li.appendChild(b);
    list.appendChild(li);
  });
}

$('addGoal').onclick = async () => {
  try {
    const monthly = $('goalMonthly').value;
    const target = $('goalTarget').value;
    await send('/api/goals?userId=' + user.id, {
      title: $('goalTitle').value,
      monthlyAmount: monthly === '' ? null : Number(monthly),
      targetAmount: target === '' ? null : Number(target)
    });
    $('goalTitle').value = ''; $('goalMonthly').value = ''; $('goalTarget').value = '';
    say('Goal added');
    await loadGoals();
    await loadSummary();
  } catch (e) { say(e.message, true); }
};

/* ---------- upload ---------- */
$('upload').onclick = async () => {
  const f = $('file').files[0];
  if (!f) { say('Choose a CSV file first', true); return; }
  const fd = new FormData();
  fd.append('file', f);
  try {
    const r = await api('/api/statements/upload?userId=' + user.id, { method: 'POST', body: fd });
    say(r.imported + ' transactions imported');
    $('file').value = '';
    await loadQueue();
    await loadSummary();
  } catch (e) { say(e.message, true); }
};

/* ---------- categorize ---------- */
async function loadQueue() {
  queue = await api('/api/transactions?userId=' + user.id + '&categorized=false');
  renderCard();
}

function renderCard() {
  const box = $('card');
  box.innerHTML = '';
  $('left').textContent = queue.length ? '(' + queue.length + ' left)' : '';
  if (!queue.length) { box.appendChild(el('p', 'Nothing to categorize.', 'muted')); return; }
  const t = queue[0];
  box.appendChild(el('div', t.date, 'muted'));
  box.appendChild(el('div', t.description, 'merchant'));
  box.appendChild(el('div', money(t.amount), 'amount'));
  const row = el('div', undefined, 'choices');
  categories.forEach(c => {
    const b = el('button', c.name, c.id === t.suggestedCategoryId ? 'suggested' : 'secondary');
    b.onclick = async () => {
      try {
        await send('/api/transactions/' + t.id + '/category?userId=' + user.id, { categoryId: c.id }, 'PUT');
        await loadQueue();
        await loadSummary();
      } catch (e) { say(e.message, true); }
    };
    row.appendChild(b);
  });
  box.appendChild(row);
  if (t.suggestedCategory) box.appendChild(el('p', 'Suggested: ' + t.suggestedCategory + ' (green)', 'muted'));
}

/* ---------- summary ---------- */
async function loadSummary() {
  const box = $('summary');
  try {
    const s = await api('/api/summary?userId=' + user.id + '&month=' + $('month').value);
    box.innerHTML = '';
    const grid = el('div', undefined, 'metrics');
    [['Income', s.income], ['Goals set aside', s.goalsTotal], ['Spent', s.spent], ['Left to spend', s.remaining]]
      .forEach(([label, value]) => {
        const d = el('div', undefined, 'metric');
        d.appendChild(el('span', label, 'muted'));
        d.appendChild(el('strong', money(value)));
        grid.appendChild(d);
      });
    box.appendChild(grid);
    if (Number(s.uncategorized) > 0) box.appendChild(el('p', money(s.uncategorized) + ' not categorized yet', 'muted'));
    const max = Math.max(...s.byCategory.map(c => Number(c.amount)), 1);
    s.byCategory.forEach(c => {
      const r = el('div', undefined, 'bar-row');
      r.appendChild(el('span', c.category));
      const track = el('div', undefined, 'track');
      const fill = el('div', undefined, 'fill');
      fill.style.width = (Number(c.amount) / max * 100) + '%';
      track.appendChild(fill);
      r.appendChild(track);
      r.appendChild(el('span', money(c.amount)));
      box.appendChild(r);
    });
  } catch (e) { box.textContent = e.message; }
}
$('refresh').onclick = loadSummary;
$('month').onchange = loadSummary;

/* ---------- start ---------- */
async function start() {
  $('auth').hidden = true;
  $('app').hidden = false;
  $('userbar').hidden = false;
  $('who').textContent = user.name || user.email;
  $('month').value = new Date().toISOString().slice(0, 7);
  try {
    categories = (await api('/api/categories')).sort((a, b) => a.id - b.id);
    await loadGoals();
    await loadQueue();
    await loadSummary();
  } catch (e) { say(e.message, true); }
}

if (user) start();