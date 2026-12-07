// Every image is fetched with the current session; image URLs expose no tokens.
const attachmentViews = (() => {
    const urls = new Set();
    window.addEventListener("pagehide", () => { for (const url of urls) URL.revokeObjectURL(url); urls.clear(); });
    async function preview(parent, requestId, file, token) {
        const row = document.createElement("p");
        row.textContent = file.name + " — загружаем…";
        parent.append(row);
        try {
            const response = await fetch("/requests/" + encodeURIComponent(requestId) + "/attachments/" + encodeURIComponent(file.id), {
                headers: {Authorization: "Bearer " + token}
            });
            if (!response.ok) throw new Error();
            const url = URL.createObjectURL(await response.blob());
            urls.add(url);
            const link = document.createElement("a");
            link.href = url; link.target = "_blank"; link.rel = "noopener";
            link.textContent = file.name;
            const image = document.createElement("img");
            image.src = url; image.alt = file.name;
            image.style.cssText = "display:block;max-width:220px;max-height:140px;margin-top:8px";
            link.append(image); row.replaceChildren(link);
        } catch { row.textContent = file.name + " — не удалось загрузить изображение. Обновите страницу."; }
    }
    async function list(parent, requestId, token) {
        parent.textContent = "Загружаем изображения…";
        parent.setAttribute("aria-busy", "true");
        try {
            const response = await fetch("/requests/" + encodeURIComponent(requestId) + "/attachments", {headers: {Authorization: "Bearer " + token}});
            if (!response.ok) throw new Error();
            const files = await response.json();
            if (!files.length) { parent.textContent = "Изображения не приложены."; return 0; }
            parent.replaceChildren();
            await Promise.all(files.map(file => preview(parent, requestId, file, token)));
            return files.length;
        } catch { parent.textContent = "Не удалось загрузить вложения. Обновите страницу."; return -1; }
        finally { parent.setAttribute("aria-busy", "false"); }
    }
    return {preview, list};
})();
