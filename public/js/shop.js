"use strict";

function initShop(table) {
    runAction(async () => {
        const items = await request("items");
        for (const item of items) {
            const row = addRow(table, [item.nom, item.descripcio, item.preu]);
            addItemAction(row, "Comprar", item.nom, () => {
                runAction(async () => {
                    await request(userPath + "/inventory", "POST", { itemId: item.id, quantitat: 1 });
                    showStatus("Objeto comprado. Puedes verlo en el inventario.");
                }, table.querySelectorAll("button"));
            });
        }
        if (!items.length) {
            showStatus("No hay objetos en la tienda.");
        } else {
            showStatus(userId ? "" : "Inicia sesión para comprar objetos.");
        }
    });
}

initShop(document.getElementById("shopItems"));
