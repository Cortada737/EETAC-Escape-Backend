"use strict";

function initRanking(table) {
    runAction(async () => {
        const games = await request("ranking");
        games.forEach((game, index) => {
            addRow(table, [index + 1, game.userId, game.puntuacio, game.tempsEmprat]);
        });
        showStatus(games.length ? "" : "Todavía no hay partidas en la clasificación.");
    });
}

initRanking(document.getElementById("ranking"));
