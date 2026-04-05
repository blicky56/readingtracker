'use strict';


function showToast(message, type = 'default') {
    let toast = document.getElementById('toast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'toast';
        toast.className = 'toast';
        document.body.appendChild(toast);
    }
    toast.textContent = message;
    toast.className = `toast ${type}`;
    requestAnimationFrame(() => toast.classList.add('show'));
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.remove('show'), 3000);
}


function initStarRating(container) {
    const stars = container.querySelectorAll('.star');
    const input = container.querySelector('input[type="hidden"]');
    const current = parseInt(input?.value || '0', 10);

    function setStars(n) {
        stars.forEach((s, i) => s.classList.toggle('filled', i < n));
    }

    setStars(current);

    stars.forEach((star, idx) => {
        star.addEventListener('mouseenter', () => setStars(idx + 1));
        star.addEventListener('mouseleave', () => setStars(parseInt(input?.value || '0', 10)));
        star.addEventListener('click', () => {
            const val = idx + 1;
            if (input) input.value = val;
            setStars(val);
        });
    });
}

document.querySelectorAll('.star-rating').forEach(initStarRating);

function initProgressSync() {
    const input = document.getElementById('pagesRead');
    const total = parseInt(document.getElementById('totalPages')?.textContent || '0', 10);
    const bar = document.getElementById('progressFill');
    const label = document.getElementById('progressLabel');

    if (!input || !bar) return;

    function update() {
        const val = Math.min(parseInt(input.value || '0', 10), total || 9999);
        const pct = total > 0 ? Math.min(100, Math.round((val / total) * 100)) : 0;
        bar.style.width = pct + '%';
        if (label) label.textContent = pct + '%';
    }

    input.addEventListener('input', update);
    update();
}

initProgressSync();


document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', e => {
        if (!confirm(el.dataset.confirm)) e.preventDefault();
    });
});


document.querySelectorAll('[data-autosubmit]').forEach(el => {
    el.addEventListener('change', () => el.closest('form').submit());
});


function debounce(fn, delay) {
    let timer;
    return (...args) => {
        clearTimeout(timer);
        timer = setTimeout(() => fn(...args), delay);
    };
}


function statusClass(status) {
    const map = {
        'TO_READ': 'badge-to-read',
        'CURRENTLY_READING': 'badge-reading',
        'READ': 'badge-read',
        'DID_NOT_FINISH': 'badge-dnf'
    };
    return map[status] || 'badge-to-read';
}

function statusLabel(status) {
    const map = {
        'TO_READ': 'To Read',
        'CURRENTLY_READING': 'Reading',
        'READ': 'Read',
        'DID_NOT_FINISH': 'Did Not Finish'
    };
    return map[status] || status;
}