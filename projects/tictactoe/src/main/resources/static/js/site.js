// Endpoints served by the Java WebUI (same server that serves this page)
const MOVE_URL = "/api/move";   // POST { cell }
const BOARD_URL = "/api/board"; // GET  -> { board: { "A1": "X" }, winningLine, message, yourTurn, gameOver }
const NEW_GAME_URL = "/api/new"; // POST, once the game is over
const POLL_MS = 1000;

let yourTurn = false;

document.addEventListener("DOMContentLoaded", initPage);

function initPage() {
    // One listener on the board handles clicks for every cell
    document.querySelector("#board tbody").addEventListener("click", (event) => {
        const td = event.target.closest("td");
        if (!td || !yourTurn || td.textContent !== "") return; // header, not your turn, or taken

        const cell = getCell(td);
        setMark(td, "X");   // show it right away; the next refresh shows the server's view
        yourTurn = false;
        document.querySelector("#board table").classList.remove("playable");
        submitMove(cell);
    });

    document.getElementById("new-game").addEventListener("click", async () => {
        await post(NEW_GAME_URL, {});
        refreshBoard();
    });

    // Keep the screen in sync with the Java game
    refreshBoard();
    setInterval(refreshBoard, POLL_MS);
}

// Work out the cell name ("A1".."C3") from its position in the table
function getCell(td) {
    const col = "ABC"[td.cellIndex - 1];              // cellIndex 0 is the row header <th>
    const row = td.parentElement.sectionRowIndex + 1; // row position inside <tbody>
    return col + row;                                 // e.g. "B2"
}

// Send the clicked cell to the server
async function submitMove(cell) {
    await post(MOVE_URL, { cell: cell });
    refreshBoard();
}

async function post(url, data) {
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data),
        });
        if (!response.ok) {
            console.error(url, "rejected:", response.status, await response.text());
        }
    } catch (err) {
        console.error("Could not reach server:", err);
    }
}

// Ask the server for the current game state and draw it
async function refreshBoard() {
    try {
        const response = await fetch(BOARD_URL);
        if (!response.ok) {
            console.error("Could not load board:", response.status);
            return;
        }
        render(await response.json());
    } catch (err) {
        document.getElementById("status").textContent = "Can't reach the game server. Is TicAppWeb still running?";
    }
}

function render(state) {
    const winningLine = state.winningLine || [];   // e.g. ["A1", "B2", "C3"]
    for (const td of document.querySelectorAll("#board tbody td")) {
        const cell = getCell(td);
        setMark(td, state.board[cell] || "");
        td.classList.toggle("win", winningLine.includes(cell));
    }

    yourTurn = state.yourTurn;
    document.querySelector("#board table").classList.toggle("playable", yourTurn);

    const status = document.getElementById("status");
    const fallback = state.yourTurn ? "Your turn: click a square"
        : (state.gameOver ? "" : "Waiting for the other player...");
    status.textContent = state.message || fallback;
    status.classList.toggle("your-turn", yourTurn);
    document.getElementById("new-game").hidden = !state.gameOver;
}

// Show "X", "O" or "" in a square, with its color; animate only when it changes
function setMark(td, mark) {
    if (td.textContent === mark) return;
    td.textContent = mark;
    td.classList.toggle("mark-x", mark === "X");
    td.classList.toggle("mark-o", mark === "O");
    td.classList.remove("placed");
    if (mark !== "") {
        void td.offsetWidth; // restart the CSS animation
        td.classList.add("placed");
    }
}
