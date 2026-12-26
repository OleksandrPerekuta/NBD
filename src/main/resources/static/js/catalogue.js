document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-quantity-control]').forEach((control) => {
        const output = control.querySelector('.quantity-value');
        const input = control.querySelector('input[name="quantity"]');
        const minimum = Number(input?.min || 1);

        const updateQuantity = (change) => {
            const current = Number(input.value || minimum);
            const next = Math.max(minimum, current + change);
            input.value = String(next);
            output.textContent = String(next);
        };

        control.querySelector('[data-action="increment"]')
            ?.addEventListener('click', () => updateQuantity(1));
        control.querySelector('[data-action="decrement"]')
            ?.addEventListener('click', () => updateQuantity(-1));
    });
});
