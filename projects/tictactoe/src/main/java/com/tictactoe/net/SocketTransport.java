package com.tictactoe.net;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SocketTransport implements GameTransport {

    /** How long to wait for an opponent to connect, or for them to make a move. */
    private static final int WAIT_TIMEOUT_MS = 5 * 60 * 1000;
    private static final int CONNECT_TIMEOUT_MS = 10 * 1000;

    /** A move is a cell like "B2" or the word "QUIT"; anything longer is rejected. */
    private static final int MAX_LINE_LENGTH = 16;

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    private SocketTransport(Socket socket) throws IOException {
        this.socket = socket;
        socket.setSoTimeout(WAIT_TIMEOUT_MS);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
            true
        );
    }

    public static SocketTransport connect(String host, int port) throws IOException {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            return new SocketTransport(socket);
        } catch (IOException | RuntimeException e) {
            socket.close();
            throw e;
        }
    }

    public static SocketTransport listen(int port) throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            server.setSoTimeout(WAIT_TIMEOUT_MS);
            Socket client = server.accept();
            try {
                return new SocketTransport(client);
            } catch (IOException | RuntimeException e) {
                client.close();
                throw e;
            }
        }
    }

    @Override
    public void sendMove(GamePiece piece) {
        if (piece == null || !piece.isValid()) {
            return;
        }
        String cell = GameBoard.toCellName(piece.getRow(), piece.getCol());
        if (cell != null) {
            out.println(cell);
        }
    }

    @Override
    public GamePiece receiveMove(GameBoard board, Mark mark) {
        if (board == null) {
            return null;
        }
        String cell;
        try {
            cell = readLine();
        } catch (IOException e) {
            // Timed out, disconnected, or sent an over-long line: end the game
            return null;
        }
        if (cell == null) {
            return null;
        }
        cell = cell.trim().toUpperCase();
        if ("QUIT".equals(cell) || !board.canMarkCell(cell)) {
            return null;
        }
        return new GamePiece(board.getRow(cell), board.getCol(cell), mark);
    }

    /**
     * Reads one line, but never buffers more than MAX_LINE_LENGTH characters,
     * so a misbehaving peer cannot make us use unbounded memory.
     * Returns null when the peer closed the connection.
     */
    private String readLine() throws IOException {
        StringBuilder sb = new StringBuilder();
        while (true) {
            int ch = in.read();
            if (ch == -1) {
                return sb.isEmpty() ? null : sb.toString();
            }
            if (ch == '\n') {
                return sb.toString();
            }
            if (ch == '\r') {
                continue;
            }
            if (sb.length() >= MAX_LINE_LENGTH) {
                throw new IOException("Line too long");
            }
            sb.append((char) ch);
        }
    }

    @Override
    public void close() {
        out.close();
        try {
            socket.close();
        } catch (IOException ignored) {
            // Closing socket on shutdown
        }
    }
}
