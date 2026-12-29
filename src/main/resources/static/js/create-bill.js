function updateTotal() {
    let total = 0;
    document.querySelectorAll('.admin-table tbody tr').forEach(function (row) {
        const price = Number(row.cells[1].textContent.replace(/[^0-9]/g,''));
        const quantity = Number(row.querySelector('input[name="quantities"]').value);
        total += price * quantity;
    });
    document.getElementById('total').textContent = total.toLocaleString('en-IN');
}
document.addEventListener('input',updateTotal);
updateTotal();