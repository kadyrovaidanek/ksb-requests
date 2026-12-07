// Цвет ссылки зависит от просмотренной версии заявки и её статуса.
const analystSeen = (() => {
    let prefix = null;
    return {
        async init(token) {
            try {
                const response = await fetch("/auth/me", { headers: { Authorization: "Bearer " + token } });
                if (!response.ok) { prefix = null; return; }
                const user = await response.json();
                prefix = user.role === "analyst" ? "analyst-seen:" + user.id + ":" : null;
            } catch { prefix = null; }
        },
        has(id, version, status) {
            // Обработанные заявки считаем просмотренными.
            // После изменений сотрудника статус снова становится «Новая».
            if (["clarify", "work", "done", "rejected"].includes(status)) return true;
            if (!prefix || version == null) return false;
            try { return localStorage.getItem(prefix + id) === String(version); }
            catch { return false; }
        },
        mark(id, version) {
            if (!prefix || version == null) return;
            try { localStorage.setItem(prefix + id, String(version)); } catch { }
        }
    };
})();
