const API_URL = '/api';

const getAuth = () => JSON.parse(localStorage.getItem('currentUser'));

// Глобальные переменные для чата и рейтинга
let currentChatMissionId = null;
let chatInterval = null;
let tempConfirmMissionId = null;
let selectedRating = 5;

document.addEventListener('DOMContentLoaded', async () => {
    const user = getAuth();
    const path = window.location.pathname;

    if (!user && !path.includes('login.html')) {
        window.location.href = 'login.html';
        return;
    }

    if (user) {
        await refreshUserData();
        if (path.includes('dashboard.html')) initDashboard();
        if (path.includes('missions.html')) initMissionsPage();
        if (path.includes('profile.html')) initProfilePage();
        if (path.includes('wallet.html')) initWalletPage();
        if (path.includes('task-detail.html')) initTaskDetail();
    }
});

// Обновление баланса и имени во всех шапках
async function refreshUserData() {
    const user = getAuth();
    try {
        const res = await fetch(`${API_URL}/users/${user.id}`);
        const fresh = await res.json();
        localStorage.setItem('currentUser', JSON.stringify(fresh));

        document.querySelectorAll('.balance-val').forEach(el => el.innerText = fresh.balance);
        const nameEl = document.getElementById('nav-user-name');
        if (nameEl) nameEl.innerText = fresh.name;

        const fiatDash = document.getElementById('wallet-fiat-dash');
        if (fiatDash) fiatDash.innerText = fresh.balance * 10;
    } catch (e) { console.error("Refresh user failed"); }
}

// === DASHBOARD (ЛОГИКА КАРТОЧЕК) ===
async function initDashboard() {
    const user = getAuth();
    try {
        const res = await fetch(`${API_URL}/missions/my`, { headers: { 'X-User-Id': user.id } });
        const missions = await res.json();

        const createdBox = document.getElementById('my-created');
        const takenBox = document.getElementById('my-taken');

        if(createdBox) createdBox.innerHTML = '';
        if(takenBox) takenBox.innerHTML = '';

        let cCount = 0; let tCount = 0;

        missions.forEach(m => {
            const isCompleted = m.status === 'DONE' || m.status === 'COMPLETED';
            const statusColor = isCompleted ? 'text-green-500' : 'text-indigo-400';

            // 1. Я ЗАКАЗЧИК
            if (m.creator && m.creator.id == user.id) {
                cCount++;
                const fileLink = m.resultFileName ? `
                    <div class="mt-4 p-3 bg-indigo-50 rounded-2xl flex items-center justify-between border border-indigo-100">
                        <span class="text-[10px] font-bold text-indigo-600 truncate max-w-[150px]">📄 Результат работы</span>
                        <a href="${API_URL}/missions/download/${m.resultFileName}" class="bg-indigo-600 text-white p-2 rounded-xl hover:bg-indigo-700 transition shadow-sm"><i class="fa-solid fa-download"></i></a>
                    </div>` : '';

                createdBox.innerHTML += `
                    <div class="bg-white p-6 rounded-[32px] border border-slate-100 shadow-sm mb-4">
                        <div class="flex justify-between items-start mb-2">
                            <span class="text-[9px] font-black ${statusColor} uppercase tracking-widest">${m.status}</span>
                            <div class="flex gap-2">
                                <button onclick="openChat(${m.id}, '${m.title}')" class="text-indigo-400 hover:text-indigo-600 transition"><i class="fa-solid fa-comment-dots"></i></button>
                                <span class="font-bold text-slate-900">${m.reward} 🪙</span>
                            </div>
                        </div>
                        <h4 class="font-extrabold text-slate-800 text-lg mb-1">${m.title}</h4>
                        ${fileLink}
                        <div class="flex gap-2 mt-4">
                            ${m.status === 'PENDING' ? `
                                <button onclick="confirmTask(${m.id})" class="flex-[2] bg-emerald-500 text-white py-3 rounded-2xl font-black text-[10px] uppercase hover:bg-emerald-600 shadow-lg shadow-emerald-100 transition-all">Approve & Pay</button>
                                <button onclick="rejectTask(${m.id})" class="flex-1 bg-rose-50 text-rose-500 py-3 rounded-2xl font-black text-[10px] uppercase hover:bg-rose-100 transition-all">Reject</button>
                            ` : ''}
                            ${m.status === 'OPEN' ? `<button onclick="deleteTask(${m.id})" class="text-rose-400 p-3 hover:bg-rose-50 rounded-2xl transition-all"><i class="fa-solid fa-trash-can"></i></button>` : ''}
                        </div>
                    </div>`;
            }
            // 2. Я ИСПОЛНИТЕЛЬ
            else if (m.helper && m.helper.id == user.id) {
                tCount++;
                const uploadUI = m.status === 'IN_PROGRESS' ? `
                    <div class="mt-4 space-y-2">
                        <label class="block w-full border-2 border-dashed border-slate-100 rounded-2xl p-4 text-center cursor-pointer bg-slate-50 hover:border-indigo-400 transition-all">
                            <input type="file" id="file-input-${m.id}" class="hidden" onchange="document.getElementById('fn-${m.id}').innerText = this.files[0].name">
                            <span id="fn-${m.id}" class="text-[10px] font-bold text-slate-400">Attach result file...</span>
                        </label>
                        <button onclick="completeTask(${m.id})" class="w-full bg-indigo-600 text-white py-3 rounded-2xl font-black text-[10px] uppercase shadow-lg shadow-indigo-100">Submit Work</button>
                    </div>` : `<div class="mt-4 text-center py-3 bg-slate-50 rounded-2xl text-[10px] font-bold text-slate-400 italic">Pending approval</div>`;

                takenBox.innerHTML += `
                    <div class="bg-white p-6 rounded-[32px] border border-slate-100 shadow-sm mb-4">
                        <div class="flex justify-between items-start mb-2">
                            <span class="text-[9px] font-black text-orange-400 uppercase tracking-widest">${m.status}</span>
                            <div class="flex gap-2">
                                <button onclick="openChat(${m.id}, '${m.title}')" class="text-indigo-400 hover:text-indigo-600 transition"><i class="fa-solid fa-comment-dots"></i></button>
                                <span class="font-bold text-slate-900">${m.reward} 🪙</span>
                            </div>
                        </div>
                        <h4 class="font-extrabold text-slate-800 text-lg">${m.title}</h4>
                        ${uploadUI}
                    </div>`;
            }
        });
        document.getElementById('count-created').innerText = cCount;
        document.getElementById('count-taken').innerText = tCount;
    } catch (e) { console.error("Dashboard error", e); }
}

// === СИСТЕМА РЕЙТИНГА И ОПЛАТЫ ===
function confirmTask(id) {
    tempConfirmMissionId = id;
    document.getElementById('rating-modal').classList.remove('hidden');
    setStars(5);
}

function setStars(val) {
    selectedRating = val;
    document.querySelectorAll('.star-btn').forEach((btn, idx) => {
        if (idx < val) {
            btn.classList.add('text-yellow-400');
            btn.classList.remove('text-slate-200');
        } else {
            btn.classList.remove('text-yellow-400');
            btn.classList.add('text-slate-200');
        }
    });
}

async function submitFinalPayment() {
    const feedback = document.getElementById('review-text').value;
    const user = getAuth();

    try {
        const res = await fetch(`${API_URL}/missions/${tempConfirmMissionId}/confirm?rating=${selectedRating}&feedback=${encodeURIComponent(feedback)}`, {
            method: 'POST',
            headers: { 'X-User-Id': user.id }
        });

        if (res.ok) {
            alert("✅ Payment released and review submitted!");
            location.reload();
        } else {
            alert("Payment failed. Please check your balance.");
        }
    } catch (e) { console.error(e); }
}

// === ЛОГИКА ДЕЙСТВИЙ (REJECT, DELETE, SUBMIT) ===
async function rejectTask(id) {
    if (!confirm("Are you sure you want to reject this work? The helper will be removed.")) return;
    const user = getAuth();
    const res = await fetch(`${API_URL}/missions/${id}/reject`, { method: 'POST', headers: { 'X-User-Id': user.id } });
    if (res.ok) { alert("❌ Work rejected."); location.reload(); }
}

async function deleteTask(id) {
    if (!confirm("Delete this mission?")) return;
    const res = await fetch(`${API_URL}/missions/${id}`, { method: 'DELETE', headers: { 'X-User-Id': getAuth().id } });
    if (res.ok) location.reload();
}

async function completeTask(id) {
    const fileInput = document.getElementById(`file-input-${id}`);
    if (!fileInput || !fileInput.files[0]) { alert("Please attach a file!"); return; }
    const formData = new FormData();
    formData.append("file", fileInput.files[0]);
    const res = await fetch(`${API_URL}/missions/${id}/complete`, { method: 'POST', headers: { 'X-User-Id': getAuth().id }, body: formData });
    if (res.ok) { alert("✅ Work submitted!"); location.reload(); }
}

// === ЛОГИКА ЧАТА ===
function openChat(missionId, title) {
    currentChatMissionId = missionId;
    document.getElementById('chat-mission-title').innerText = title;
    document.getElementById('chat-modal').classList.remove('hidden');
    loadMessages();
    if (chatInterval) clearInterval(chatInterval);
    chatInterval = setInterval(loadMessages, 3000);
}

function closeChat() { document.getElementById('chat-modal').classList.add('hidden'); clearInterval(chatInterval); }

async function loadMessages() {
    if (!currentChatMissionId) return;
    const res = await fetch(`${API_URL}/chat/${currentChatMissionId}`);
    const messages = await res.json();
    const box = document.getElementById('chat-messages');
    const user = getAuth();

    box.innerHTML = messages.map(msg => {
        const isMe = msg.senderId == user.id;
        return `
            <div class="flex ${isMe ? 'justify-end' : 'justify-start'} animate-fade-in">
                <div class="max-w-[85%]">
                    <p class="text-[8px] font-black text-slate-400 uppercase mb-1 ${isMe ? 'text-right mr-1' : 'ml-1'}">${isMe ? 'You' : msg.senderName}</p>
                    <div class="${isMe ? 'bg-indigo-600 text-white rounded-2xl rounded-tr-none shadow-md' : 'bg-white text-slate-700 rounded-2xl rounded-tl-none border border-slate-100 shadow-sm'} p-4">
                        <p class="text-sm font-medium leading-relaxed">${msg.text}</p>
                    </div>
                </div>
            </div>`;
    }).join('');
    box.scrollTop = box.scrollHeight;
}

async function sendChatMessage() {
    const input = document.getElementById('chat-input');
    const text = input.value.trim();
    if (!text || !currentChatMissionId) return;
    const user = getAuth();
    await fetch(`${API_URL}/chat/${currentChatMissionId}?senderName=${encodeURIComponent(user.name)}`, {
        method: 'POST',
        headers: { 'X-User-Id': user.id, 'Content-Type': 'text/plain' },
        body: text
    });
    input.value = ''; loadMessages();
}

// === EXPLORE И ДЕТАЛИ ===
async function initMissionsPage() {
    const res = await fetch(`${API_URL}/missions`);
    const missions = await res.json();
    const grid = document.getElementById('missions-grid');
    if (!grid) return;
    grid.innerHTML = missions.filter(m => m.status === 'OPEN').map(m => `
        <div class="bg-white p-8 rounded-[40px] border border-slate-100 shadow-sm hover:shadow-xl transition-all">
            <h3 class="font-extrabold text-slate-800 text-xl mb-2">${m.title}</h3>
            <p class="text-slate-400 text-sm mb-6 line-clamp-2">${m.description}</p>
            <div class="flex justify-between items-center pt-6 border-t border-slate-50">
                <span class="text-indigo-600 font-black text-lg">${m.reward} 🪙</span>
                <button onclick="viewTask(${m.id})" class="bg-slate-900 text-white px-6 py-3 rounded-2xl text-xs font-black uppercase hover:bg-indigo-600 transition-all">Take</button>
            </div>
        </div>`).join('');
}

async function initTaskDetail() {
    const taskId = localStorage.getItem('selectedTaskId');
    const res = await fetch(`${API_URL}/missions`);
    const all = await res.json();
    const task = all.find(t => t.id == taskId);
    if (!task) return;
    document.getElementById('t-title').innerText = task.title;
    document.getElementById('t-reward').innerText = task.reward;
    document.getElementById('t-desc').innerText = task.description;
    document.getElementById('t-creator').innerText = task.creator.name;
    const btn = document.getElementById('accept-btn');
    if (task.creator.id == getAuth().id) {
        btn.innerText = "YOUR MISSION"; btn.disabled = true; btn.className = "w-full bg-slate-100 text-slate-400 py-4 rounded-[20px] font-black text-xs cursor-not-allowed";
    } else { btn.onclick = () => acceptTask(task.id); }
}

async function acceptTask(id) {
    const res = await fetch(`${API_URL}/missions/${id}/accept`, { method: 'POST', headers: { 'X-User-Id': getAuth().id } });
    if (res.ok) window.location.href = 'dashboard.html';
}

// === HELPERS ===
function viewTask(id) { localStorage.setItem('selectedTaskId', id); window.location.href = 'task-detail.html'; }
function logout() { localStorage.clear(); window.location.href = 'login.html'; }
function initProfilePage() { document.getElementById('prof-name').innerText = getAuth().name; }
function initWalletPage() { const u = getAuth(); document.getElementById('wallet-balance').innerText = u.balance; document.getElementById('wallet-fiat').innerText = u.balance * 10; }

// === ЛОГИН И РЕГИСТРАЦИЯ (ОБНОВЛЕННЫЙ БЛОК С ОЧИСТКОЙ) ===
document.getElementById('login-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    // Чистим email от пробелов и делаем маленьким регистром, чистим пароль от пробелов
    const email = document.getElementById('login-email').value.trim().toLowerCase();
    const password = document.getElementById('login-pass').value.trim();

    try {
        const res = await fetch(`${API_URL}/users/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (res.ok) {
            localStorage.setItem('currentUser', JSON.stringify(await res.json()));
            window.location.href = 'dashboard.html';
        } else {
            // Теперь ошибка выведет текст, который отдал сервер
            const errText = await res.text();
            alert("❌ Ошибка входа: " + (errText || "Неверный email или пароль!"));
        }
    } catch (e) { console.error("Login failed", e); }
});

document.getElementById('register-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();

    // Чистим все поля при регистрации
    const data = {
        name: document.getElementById('reg-name').value.trim(),
        email: document.getElementById('reg-email').value.trim().toLowerCase(),
        password: document.getElementById('reg-pass').value.trim(),
        skills: document.getElementById('reg-skills').value.trim()
    };

    try {
        const res = await fetch(`${API_URL}/users/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (res.ok) {
            // При успешной регистрации сразу логинимся
            localStorage.setItem('currentUser', JSON.stringify(await res.json()));
            window.location.href = 'dashboard.html';
        } else {
            // Выводим реальную причину ошибки из бэкенда
            const errText = await res.text();
            alert("❌ Ошибка регистрации: " + (errText || "Возможно, этот Email уже занят."));
        }
    } catch (e) { console.error("Registration failed", e); }
});

document.getElementById('create-mission-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    await fetch(`${API_URL}/missions`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'X-User-Id': getAuth().id },
        body: JSON.stringify({ title: document.getElementById('m-title').value, reward: document.getElementById('m-reward').value, description: document.getElementById('m-desc').value })
    });
    location.reload();
});