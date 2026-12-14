/**
 * UAI GLOBAL - Widget Flotante del Chatbot de Orientacion Academica (M14)
 * Consume POST /api/chat usando fetch() y muestra botones rapidos.
 */
(function () {
    document.addEventListener("DOMContentLoaded", function () {
        const launcher = document.getElementById("uaiChatLauncher");
        const panel = document.getElementById("uaiChatPanel");
        const closeBtn = document.getElementById("uaiChatClose");
        const messagesEl = document.getElementById("uaiChatMessages");
        const formEl = document.getElementById("uaiChatForm");
        const inputEl = document.getElementById("uaiChatInput");
        const quickButtons = document.querySelectorAll(".uai-chat-quick-btn");

        if (!launcher || !panel || !messagesEl || !formEl || !inputEl) {
            return;
        }

        const userEmail = panel.dataset.userEmail || null;

        function toggleChat(forceState) {
            const shouldOpen = typeof forceState === "boolean"
                ? forceState
                : !panel.classList.contains("open");
            panel.classList.toggle("open", shouldOpen);
            if (shouldOpen) {
                inputEl.focus();
            }
        }

        function appendBubble(text, sender, meta) {
            const bubble = document.createElement("div");
            bubble.className = "uai-chat-bubble " + sender;
            bubble.textContent = text;

            if (meta && meta.derivadoAContacto && meta.contactoInstitucional) {
                const contactDiv = document.createElement("div");
                contactDiv.className = "mt-2 pt-2 border-top small fw-semibold text-uai-blue";
                contactDiv.textContent = "Contacto oficial: " + meta.contactoInstitucional;
                bubble.appendChild(contactDiv);
            }

            messagesEl.appendChild(bubble);
            messagesEl.scrollTop = messagesEl.scrollHeight;
            return bubble;
        }

        async function sendMessage(rawText) {
            const mensaje = (rawText || "").trim();
            if (!mensaje) {
                return;
            }

            appendBubble(mensaje, "user");
            inputEl.value = "";
            const loadingBubble = appendBubble("Consultando informacion institucional en vivo...", "bot");

            try {
                const response = await fetch("/api/chat", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json"
                    },
                    body: JSON.stringify({
                        mensaje: mensaje,
                        contextoUsuarioEmail: userEmail
                    })
                });

                if (!response.ok) {
                    throw new Error("HTTP " + response.status);
                }

                const data = await response.json();
                loadingBubble.remove();
                appendBubble(
                    data.respuesta || "No se obtuvo respuesta del asistente.",
                    "bot",
                    data
                );
            } catch (err) {
                loadingBubble.remove();
                appendBubble(
                    "No se pudo conectar con el asistente en este momento. "
                    + "Comunicate con Vinculacion UAI: vinculacion@autonomadeica.edu.pe",
                    "bot"
                );
            }
        }

        launcher.addEventListener("click", function () {
            toggleChat();
        });

        if (closeBtn) {
            closeBtn.addEventListener("click", function () {
                toggleChat(false);
            });
        }

        formEl.addEventListener("submit", function (e) {
            e.preventDefault();
            sendMessage(inputEl.value);
        });

        quickButtons.forEach(function (btn) {
            btn.addEventListener("click", function () {
                const query = btn.dataset.query || btn.textContent;
                toggleChat(true);
                sendMessage(query);
            });
        });
    });
})();
