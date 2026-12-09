package com.tictactoe.ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GameOptions;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.SynchronousQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A GameUI that is played from a web browser.
 *
 * The game engine runs on its own thread and blocks in promptCell() /
 * promptKeepPlaying() until the browser sends a request. The browser polls
 * GET /api/board to see the board, status message and whose turn it is.
 *
 *   GET  /api/board  -> {"board":{"A1":"X"},"winningLine":["A1","B2","C3"],"message":"...",
 *                        "yourTurn":true,"gameOver":false}
 *   POST /api/move   <- {"cell":"B2"}
 *   POST /api/new    starts another game once the current one is over
 *   GET  /*          static files (index.html, js/site.js) from classpath /static
 */
public class WebUI implements GameUI {

    // Web files live in src/main/resources/static and end up on the classpath
    private static final String STATIC_ROOT = "/static";
    private static final int HTTP_THREADS = 4;

    private static final Pattern CELL_PATTERN = Pattern.compile("\"cell\"\\s*:\\s*\"([A-Za-z][0-9])\"");

    private final HttpServer server;
    private final ExecutorService executor;

    // Hand-off points between the HTTP threads and the game engine thread.
    // offer() on a SynchronousQueue only succeeds if the engine is waiting in take().
    private final SynchronousQueue<String> moves = new SynchronousQueue<>();
    private final SynchronousQueue<Boolean> newGameRequests = new SynchronousQueue<>();

    // State read by GET /api/board
    private volatile String boardJson = "{}";
    private volatile String winningLineJson = "[]";
    private volatile String message = "";
    private volatile boolean waitingForMove = false;
    private volatile boolean gameOver = false;

    public WebUI(int port) {
        try {
            // Loopback only: the browser UI is for this machine, not the whole network
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start web server on port " + port, e);
        }
        // Handlers never block, so a few threads are plenty and the count stays bounded
        executor = Executors.newFixedThreadPool(HTTP_THREADS);
        server.setExecutor(executor);
        server.createContext("/api/board", this::handleBoard);
        server.createContext("/api/move", this::handleMove);
        server.createContext("/api/new", this::handleNewGame);
        server.createContext("/", this::handleStatic);
        server.start();
        System.out.println("Open http://localhost:" + port + "/ to play.");
        System.out.println("Press Ctrl+C to stop the server.");
    }

    // ---------------------------------------------------------------- GameUI

    @Override
    public String promptCell() {
        waitingForMove = true;
        try {
            String cell = moves.take();
            message = ""; // clear any earlier "invalid cell" error
            return cell;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            waitingForMove = false;
        }
    }

    @Override
    public boolean promptKeepPlaying() {
        gameOver = true;
        try {
            return newGameRequests.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            gameOver = false;
        }
    }

    @Override
    public GameOptions promptOptions() {
        // Browser player is X and goes first
        message = "";
        return new GameOptions(Mark.Cross, true);
    }

    @Override
    public String promptText(String prompt) {
        // Only used by the console menu; the web version starts from command-line flags
        return null;
    }

    @Override
    public void showBoard(GameBoard board) {
        StringBuilder sb = new StringBuilder("{");
        for (int r = 0; r < GameBoard.ROWS; r++) {
            for (int c = 0; c < GameBoard.COLS; c++) {
                Mark mark = board.getMark(r, c);
                if (mark != Mark.Empty) {
                    if (sb.length() > 1) {
                        sb.append(',');
                    }
                    sb.append('"').append(GameBoard.toCellName(r, c)).append("\":\"").append(mark).append('"');
                }
            }
        }
        boolean anyMoves = sb.length() > 1;
        boardJson = sb.append('}').toString();

        // Cells of the winning line, e.g. ["A1","B2","C3"], or [] while nobody has won
        StringBuilder line = new StringBuilder("[");
        for (GamePiece piece : board.getWinningLine()) {
            if (line.length() > 1) {
                line.append(',');
            }
            line.append('"').append(GameBoard.toCellName(piece.getRow(), piece.getCol())).append('"');
        }
        winningLineJson = line.append(']').toString();

        if (anyMoves) {
            message = ""; // a move was made, so "Waiting for..." etc. no longer applies
        }
    }

    @Override
    public void showMessage(String message) {
        this.message = message;
    }

    @Override
    public void showGoodbye() {
        // Keep the result ("You win!") visible instead of replacing it
        message = message.isEmpty() ? "Thanks for playing!" : message + " Thanks for playing!";
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }

    // ------------------------------------------------------------- Handlers

    private void handleBoard(HttpExchange ex) throws IOException {
        String json = "{\"board\":" + boardJson
            + ",\"winningLine\":" + winningLineJson
            + ",\"message\":\"" + escapeJson(message) + "\""
            + ",\"yourTurn\":" + waitingForMove
            + ",\"gameOver\":" + gameOver + "}";
        send(ex, 200, "application/json", json);
    }

    private void handleMove(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            send(ex, 405, "text/plain", "Use POST");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher m = CELL_PATTERN.matcher(body);
        if (!m.find()) {
            send(ex, 400, "text/plain", "Expected {\"cell\":\"A1\"}");
            return;
        }
        // The engine validates the cell; an occupied cell just triggers an error message
        if (moves.offer(m.group(1).toUpperCase())) {
            send(ex, 200, "text/plain", "OK");
        } else {
            send(ex, 409, "text/plain", "Not your turn");
        }
    }

    private void handleNewGame(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            send(ex, 405, "text/plain", "Use POST");
            return;
        }
        if (newGameRequests.offer(true)) {
            send(ex, 200, "text/plain", "OK");
        } else {
            send(ex, 409, "text/plain", "Game still in progress");
        }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        // Only real files with a known type: rules out "..", folders (which would
        // return a file listing) and anything else on the classpath
        String type = contentType(path);
        if (path.contains("..") || type == null) {
            send(ex, 404, "text/plain", "Not found");
            return;
        }
        byte[] bytes;
        try (InputStream in = WebUI.class.getResourceAsStream(STATIC_ROOT + path)) {
            if (in == null) {
                send(ex, 404, "text/plain", "Not found");
                return;
            }
            bytes = in.readAllBytes();
        }
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    // --------------------------------------------------------------- Helpers

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String contentType(String path) {
        String name = path.toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return null; // not something we serve
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        return sb.toString();
    }
}
