package com.tictactoe.net;

import com.tictactoe.core.GameBoard;
import com.tictactoe.core.GamePiece;
import com.tictactoe.core.Mark;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.nio.channels.Channels;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class SocketTransport implements GameTransport {

    private final SocketChannel channel;
    private final Scanner in;
    private final OutputStreamWriter writer;
    private final PrintWriter out;

    public SocketTransport(SocketChannel channel) {
        this.channel = channel;
        this.in = new Scanner(Channels.newInputStream(channel), StandardCharsets.UTF_8);
        this.writer = new OutputStreamWriter(Channels.newOutputStream(channel), StandardCharsets.UTF_8);
        this.out = new PrintWriter(writer, true);
    }

    public static SocketTransport connect(String host, int port) throws IOException {
        SocketChannel channel = SocketChannel.open(new InetSocketAddress(host, port));
        return new SocketTransport(channel);
    }

    public static SocketTransport listen(int port) throws IOException {
        try (ServerSocketChannel server = ServerSocketChannel.open()) {
            server.bind(new InetSocketAddress(port));
            SocketChannel client = server.accept();
            return new SocketTransport(client);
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
        if (board == null || !in.hasNext()) {
            return null;
        }
        String cell = in.next().trim().toUpperCase();
        if ("QUIT".equals(cell) || !board.canMarkCell(cell)) {
            return null;
        }
        return new GamePiece(board.getRow(cell), board.getCol(cell), mark);
    }

    @Override
    public void close() {
        in.close();
        out.close();
        try {
            channel.close();
        } catch (IOException ignored) {
            // Closing channel on shutdown
        }
    }
}
