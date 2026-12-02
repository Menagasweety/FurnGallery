// toast.js - Professional toast notification system for FurnGallery
// Place this file at: src/main/resources/static/js/toast.js
// And include it in every page BEFORE cart.js, wishlist.js, etc.

(function () {
    // ── Inject CSS once ────────────────────────────────────────────────────────
    if (!document.getElementById('fg-toast-style')) {
        const style = document.createElement('style');
        style.id = 'fg-toast-style';
        style.textContent = `
/* ── Toast Container ─────────────────────────────────────────── */
#fg-toast-container {
    position: fixed;
    top: 20px;
    right: 20px;
    z-index: 99999;
    display: flex;
    flex-direction: column;
    gap: 10px;
    pointer-events: none;
    max-width: 360px;
    width: 100%;
}

/* ── Individual Toast ────────────────────────────────────────── */
.fg-toast {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 14px 16px;
    border-radius: 12px;
    box-shadow: 0 8px 32px rgba(0,0,0,0.18), 0 2px 8px rgba(0,0,0,0.10);
    pointer-events: all;
    cursor: pointer;
    min-width: 280px;
    max-width: 360px;
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.18);
    transform: translateX(120%);
    opacity: 0;
    transition: transform 0.38s cubic-bezier(0.34,1.56,0.64,1), opacity 0.3s ease;
    position: relative;
    overflow: hidden;
    font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
}

.fg-toast.fg-toast-show {
    transform: translateX(0);
    opacity: 1;
}

.fg-toast.fg-toast-hide {
    transform: translateX(120%);
    opacity: 0;
}

/* ── Toast Types ─────────────────────────────────────────────── */
.fg-toast-success {
    background: linear-gradient(135deg, #1a7a4a 0%, #22c55e 100%);
    color: #fff;
}
.fg-toast-error {
    background: linear-gradient(135deg, #991b1b 0%, #ef4444 100%);
    color: #fff;
}
.fg-toast-warning {
    background: linear-gradient(135deg, #92400e 0%, #f59e0b 100%);
    color: #fff;
}
.fg-toast-info {
    background: linear-gradient(135deg, #1e3a5f 0%, #3b82f6 100%);
    color: #fff;
}
.fg-toast-confirm {
    background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
    color: #fff;
}

/* ── Icon ────────────────────────────────────────────────────── */
.fg-toast-icon {
    flex-shrink: 0;
    width: 28px;
    height: 28px;
    border-radius: 50%;
    background: rgba(255,255,255,0.2);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    margin-top: 1px;
}

/* ── Body ────────────────────────────────────────────────────── */
.fg-toast-body {
    flex: 1;
    min-width: 0;
}
.fg-toast-title {
    font-weight: 700;
    font-size: 13.5px;
    letter-spacing: 0.01em;
    margin-bottom: 2px;
    line-height: 1.3;
}
.fg-toast-message {
    font-size: 13px;
    opacity: 0.92;
    line-height: 1.45;
    word-break: break-word;
}

/* ── Close Button ────────────────────────────────────────────── */
.fg-toast-close {
    flex-shrink: 0;
    background: none;
    border: none;
    color: rgba(255,255,255,0.75);
    cursor: pointer;
    padding: 0;
    font-size: 16px;
    line-height: 1;
    align-self: flex-start;
    margin-top: 2px;
    transition: color 0.2s;
}
.fg-toast-close:hover { color: #fff; }

/* ── Progress Bar ────────────────────────────────────────────── */
.fg-toast-progress {
    position: absolute;
    bottom: 0;
    left: 0;
    height: 3px;
    background: rgba(255,255,255,0.5);
    border-radius: 0 0 12px 12px;
    animation: fgProgress linear forwards;
}
@keyframes fgProgress {
    from { width: 100%; }
    to   { width: 0%; }
}

/* ── Confirm Buttons ─────────────────────────────────────────── */
.fg-toast-actions {
    display: flex;
    gap: 8px;
    margin-top: 10px;
}
.fg-toast-btn {
    flex: 1;
    padding: 7px 10px;
    border-radius: 7px;
    border: none;
    cursor: pointer;
    font-size: 13px;
    font-weight: 600;
    transition: opacity 0.2s, transform 0.15s;
}
.fg-toast-btn:hover { opacity: 0.85; transform: scale(0.97); }
.fg-toast-btn-confirm {
    background: #ef4444;
    color: #fff;
}
.fg-toast-btn-cancel {
    background: rgba(255,255,255,0.18);
    color: #fff;
    border: 1px solid rgba(255,255,255,0.3);
}

/* ── Mobile ──────────────────────────────────────────────────── */
@media (max-width: 480px) {
    #fg-toast-container {
        top: auto;
        bottom: 16px;
        right: 12px;
        left: 12px;
        max-width: 100%;
    }
    .fg-toast {
        min-width: unset;
        max-width: 100%;
    }
}
        `;
        document.head.appendChild(style);
    }

    // ── Create container ────────────────────────────────────────────────────────
    function getContainer() {
        let c = document.getElementById('fg-toast-container');
        if (!c) {
            c = document.createElement('div');
            c.id = 'fg-toast-container';
            document.body.appendChild(c);
        }
        return c;
    }

    // ── Config map ──────────────────────────────────────────────────────────────
    const CONFIG = {
        success: { icon: '✓', title: 'Success'  },
        error:   { icon: '✕', title: 'Error'    },
        warning: { icon: '!', title: 'Warning'  },
        info:    { icon: 'i', title: 'Info'     },
    };

    // ── Core show function ───────────────────────────────────────────────────────
    /**
     * showToast(message, type, duration)
     * @param {string} message  - The message text
     * @param {string} type     - 'success' | 'error' | 'warning' | 'info'
     * @param {number} duration - Auto-dismiss ms (default 3500, 0 = no auto)
     */
    window.showToast = function (message, type = 'info', duration = 3500) {
        const cfg = CONFIG[type] || CONFIG.info;
        const container = getContainer();

        const toast = document.createElement('div');
        toast.className = `fg-toast fg-toast-${type}`;
        toast.setAttribute('role', 'alert');
        toast.setAttribute('aria-live', 'assertive');

        toast.innerHTML = `
            <div class="fg-toast-icon">${cfg.icon}</div>
            <div class="fg-toast-body">
                <div class="fg-toast-title">${cfg.title}</div>
                <div class="fg-toast-message">${message}</div>
            </div>
            <button class="fg-toast-close" aria-label="Close">&times;</button>
            ${duration > 0 ? `<div class="fg-toast-progress" style="animation-duration:${duration}ms"></div>` : ''}
        `;

        container.appendChild(toast);

        // Animate in
        requestAnimationFrame(() => {
            requestAnimationFrame(() => toast.classList.add('fg-toast-show'));
        });

        // Dismiss helper
        const dismiss = () => {
            toast.classList.remove('fg-toast-show');
            toast.classList.add('fg-toast-hide');
            toast.addEventListener('transitionend', () => toast.remove(), { once: true });
        };

        toast.querySelector('.fg-toast-close').addEventListener('click', dismiss);
        toast.addEventListener('click', dismiss);

        if (duration > 0) {
            setTimeout(dismiss, duration);
        }

        return dismiss; // Return so caller can dismiss manually
    };

    // ── Convenience aliases ──────────────────────────────────────────────────────
    window.toastSuccess = (msg, dur)  => window.showToast(msg, 'success', dur);
    window.toastError   = (msg, dur)  => window.showToast(msg, 'error',   dur);
    window.toastWarning = (msg, dur)  => window.showToast(msg, 'warning', dur);
    window.toastInfo    = (msg, dur)  => window.showToast(msg, 'info',    dur);

    // ── Confirm dialog (replaces browser confirm()) ──────────────────────────────
    /**
     * showConfirm(message, onConfirm, onCancel)
     * Returns Promise<boolean>
     */
    window.showConfirm = function (message, confirmLabel = 'Yes, Remove', cancelLabel = 'Cancel') {
        return new Promise((resolve) => {
            const container = getContainer();

            const toast = document.createElement('div');
            toast.className = 'fg-toast fg-toast-confirm';
            toast.setAttribute('role', 'alertdialog');
            toast.innerHTML = `
                <div class="fg-toast-icon" style="background:rgba(239,68,68,0.25);">⚠</div>
                <div class="fg-toast-body">
                    <div class="fg-toast-title">Confirm Action</div>
                    <div class="fg-toast-message">${message}</div>
                    <div class="fg-toast-actions">
                        <button class="fg-toast-btn fg-toast-btn-confirm">${confirmLabel}</button>
                        <button class="fg-toast-btn fg-toast-btn-cancel">${cancelLabel}</button>
                    </div>
                </div>
            `;

            container.appendChild(toast);
            requestAnimationFrame(() => {
                requestAnimationFrame(() => toast.classList.add('fg-toast-show'));
            });

            const dismiss = (result) => {
                toast.classList.remove('fg-toast-show');
                toast.classList.add('fg-toast-hide');
                toast.addEventListener('transitionend', () => toast.remove(), { once: true });
                resolve(result);
            };

            toast.querySelector('.fg-toast-btn-confirm').addEventListener('click', () => dismiss(true));
            toast.querySelector('.fg-toast-btn-cancel').addEventListener('click',  () => dismiss(false));
        });
    };

})();