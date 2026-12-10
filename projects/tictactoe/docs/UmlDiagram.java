import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Renders the Tic-Tac-Toe UML class diagram to a transparent PNG using plain Java2D
 * (no libraries needed). The classes, members and layout are written out by hand in main(),
 * so update them here when the code changes.
 *
 * Spanish labels: add -Dlang=es (java -Dlang=es docs/UmlDiagram.java out.png).
 *
 * Regenerate the diagram from the project folder:
 *
 *   java docs/UmlDiagram.java docs/tic-class-diagram.png
 *
 * Optional second argument: also write previews on light and dark backgrounds, e.g.
 *
 *   java docs/UmlDiagram.java docs/tic-class-diagram.png preview
 *   (creates preview-light.png and preview-dark.png)
 */
public class UmlDiagram {

    /** Labels in English, or in Spanish with -Dlang=es. Class and member names never change. */
    static final boolean ES = "es".equals(System.getProperty("lang"));

    static String t(String en, String es) {
        return ES ? es : en;
    }

    static final double SCALE = 2.0;
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    static final Font NAME = new Font("SansSerif", Font.BOLD, 14);
    static final Font NAME_I = new Font("SansSerif", Font.BOLD | Font.ITALIC, 14);
    static final Font SMALL = new Font("SansSerif", Font.ITALIC, 11);
    static final Font MEMBER = new Font("SansSerif", Font.PLAIN, 12);
    static final Font LABEL = new Font("SansSerif", Font.ITALIC, 11);
    static final Font PKG = new Font("SansSerif", Font.BOLD, 13);
    static final int LINE_H = 17;
    static final int PAD = 8;

    static final Color TEXT = new Color(0x212121);
    static final Color EDGE = new Color(0x546E7A);

    record Theme(Color fill, Color border, Color tint) {}
    static final Theme ROOT = theme(0xF3E5F5, 0x6A1B9A);
    static final Theme CORE = theme(0xFFF3E0, 0xE65100);
    static final Theme UI = theme(0xE3F2FD, 0x1565C0);
    static final Theme NET = theme(0xE8F5E9, 0x2E7D32);
    static final Theme PREFS = theme(0xE0F2F1, 0x00695C);
    static final Theme I18N = theme(0xFFF8E1, 0x8D6E63);

    static Theme theme(int fill, int border) {
        Color b = new Color(border);
        return new Theme(new Color(fill), b, new Color(b.getRed(), b.getGreen(), b.getBlue(), 22));
    }

    static FontMetrics fm(Font f) {
        return G0.getFontMetrics(f);
    }
    static final Graphics2D G0 = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();

    // ------------------------------------------------------------------ Box

    static class Box {
        String name, stereo, note;
        List<String> fields = new ArrayList<>(), methods = new ArrayList<>();
        Theme theme;
        boolean italic;
        double x, y, w, h;

        Box(String name, Theme theme) {
            this.name = name;
            this.theme = theme;
        }
        Box stereo(String s) { stereo = s; return this; }
        Box note(String s) { note = s; return this; }
        Box italic() { italic = true; return this; }
        Box f(String... s) { fields.addAll(List.of(s)); return this; }
        Box m(String... s) { methods.addAll(List.of(s)); return this; }

        int headerLines() { return 1 + (stereo != null ? 1 : 0) + (note != null ? 1 : 0); }

        void size() {
            double tw = fm(NAME).stringWidth(name);
            if (stereo != null) tw = Math.max(tw, fm(SMALL).stringWidth("«" + stereo + "»"));
            if (note != null) tw = Math.max(tw, fm(SMALL).stringWidth(note));
            for (String s : fields) tw = Math.max(tw, fm(MEMBER).stringWidth(clean(s)));
            for (String s : methods) tw = Math.max(tw, fm(MEMBER).stringWidth(clean(s)));
            w = Math.max(tw + 2 * PAD + 6, 130);
            h = headerH() + compH(fields) + compH(methods);
        }
        double headerH() { return headerLines() * LINE_H + 2 * PAD; }
        double compH(List<String> l) { return Math.max(l.size(), 0) * LINE_H + (l.isEmpty() ? 8 : 2 * PAD - 2); }

        Box at(double x, double y) { this.x = x; this.y = y; return this; }
        double cx() { return x + w / 2; }
        double cy() { return y + h / 2; }
        double right() { return x + w; }
        double bottom() { return y + h; }

        Point2D.Double p(char side, double f) {
            return switch (side) {
                case 'N' -> new Point2D.Double(x + w * f, y);
                case 'S' -> new Point2D.Double(x + w * f, y + h);
                case 'W' -> new Point2D.Double(x, y + h * f);
                default -> new Point2D.Double(x + w, y + h * f);
            };
        }

        void draw(Graphics2D g) {
            RoundRectangle2D r = new RoundRectangle2D.Double(x, y, w, h, 6, 6);
            g.setColor(theme.fill);
            g.fill(r);
            g.setColor(theme.border);
            g.setStroke(new BasicStroke(1.4f));
            g.draw(r);

            double ty = y + PAD;
            if (stereo != null) {
                ty = centered(g, "«" + stereo + "»", SMALL, ty);
            }
            ty = centered(g, name, italic ? NAME_I : NAME, ty);
            if (note != null) {
                ty = centered(g, note, SMALL, ty);
            }
            double sep1 = y + headerH();
            g.setColor(theme.border);
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(x, sep1, x + w, sep1));
            double sep2 = sep1 + compH(fields);
            g.draw(new Line2D.Double(x, sep2, x + w, sep2));
            members(g, fields, sep1);
            members(g, methods, sep2);
        }

        double centered(Graphics2D g, String s, Font f, double ty) {
            g.setFont(f);
            g.setColor(TEXT);
            FontMetrics m = g.getFontMetrics();
            g.drawString(s, (float) (cx() - m.stringWidth(s) / 2.0), (float) (ty + m.getAscent()));
            return ty + LINE_H;
        }

        void members(Graphics2D g, List<String> list, double top) {
            g.setFont(MEMBER);
            FontMetrics m = g.getFontMetrics();
            double ty = top + PAD - 2;
            for (String raw : list) {
                String s = clean(raw);
                float bx = (float) (x + PAD + 2), by = (float) (ty + m.getAscent());
                g.setColor(TEXT);
                g.drawString(s, bx, by);
                if (raw.startsWith("_")) { // static: underlined
                    g.draw(new Line2D.Double(bx, by + 2, bx + m.stringWidth(s), by + 2));
                }
                ty += LINE_H;
            }
        }
    }

    static String clean(String s) {
        return s.startsWith("_") ? s.substring(1) : s;
    }

    // ---------------------------------------------------------------- Edges

    enum Kind { REALIZE, EXTEND, ASSOC, AGGREGATE, DEPEND }

    record Edge(Kind kind, List<Point2D.Double> pts, String label, int labelSeg, double lx, double ly) {}

    static final List<Edge> EDGES = new ArrayList<>();

    static void edge(Kind kind, String label, int labelSeg, double lx, double ly, Point2D.Double... pts) {
        EDGES.add(new Edge(kind, List.of(pts), label, labelSeg, lx, ly));
    }
    static void edge(Kind kind, Point2D.Double... pts) {
        edge(kind, null, 0, 0, 0, pts);
    }
    static Point2D.Double pt(double x, double y) {
        return new Point2D.Double(x, y);
    }

    static void drawEdge(Graphics2D g, Edge e) {
        boolean dashed = e.kind == Kind.REALIZE || e.kind == Kind.DEPEND;
        g.setColor(EDGE);
        g.setStroke(dashed
            ? new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 6, 4 }, 0)
            : new BasicStroke(1.3f));
        Path2D path = new Path2D.Double();
        List<Point2D.Double> p = e.pts;
        path.moveTo(p.get(0).x, p.get(0).y);
        for (int i = 1; i < p.size(); i++) path.lineTo(p.get(i).x, p.get(i).y);
        g.draw(path);
        g.setStroke(new BasicStroke(1.3f));

        Point2D.Double end = p.get(p.size() - 1), before = p.get(p.size() - 2);
        double ang = Math.atan2(end.y - before.y, end.x - before.x);
        switch (e.kind) {
            case REALIZE, EXTEND -> triangle(g, end, ang);
            case ASSOC, DEPEND -> open(g, end, ang);
            case AGGREGATE -> {
                open(g, end, ang);
                Point2D.Double start = p.get(0), next = p.get(1);
                diamond(g, start, Math.atan2(start.y - next.y, start.x - next.x));
            }
        }
        if (e.label != null) {
            Point2D.Double a = p.get(e.labelSeg), b = p.get(e.labelSeg + 1);
            g.setFont(LABEL);
            g.setColor(EDGE);
            g.drawString(e.label, (float) ((a.x + b.x) / 2 + e.lx), (float) ((a.y + b.y) / 2 + e.ly));
        }
    }

    static Shape rotated(Shape s, Point2D.Double at, double ang) {
        AffineTransform t = new AffineTransform();
        t.translate(at.x, at.y);
        t.rotate(ang);
        return t.createTransformedShape(s);
    }

    static void triangle(Graphics2D g, Point2D.Double tip, double ang) {
        Path2D tri = new Path2D.Double();
        tri.moveTo(0, 0);
        tri.lineTo(-15, -8);
        tri.lineTo(-15, 8);
        tri.closePath();
        Shape s = rotated(tri, tip, ang);
        g.setColor(Color.WHITE);
        g.fill(s);
        g.setColor(EDGE);
        g.draw(s);
    }

    static void open(Graphics2D g, Point2D.Double tip, double ang) {
        Path2D a = new Path2D.Double();
        a.moveTo(-12, -6);
        a.lineTo(0, 0);
        a.lineTo(-12, 6);
        g.draw(rotated(a, tip, ang));
    }

    static void diamond(Graphics2D g, Point2D.Double tip, double ang) {
        Path2D d = new Path2D.Double();
        d.moveTo(0, 0);
        d.lineTo(-9, -6);
        d.lineTo(-18, 0);
        d.lineTo(-9, 6);
        d.closePath();
        Shape s = rotated(d, tip, ang);
        g.setColor(Color.WHITE);
        g.fill(s);
        g.setColor(EDGE);
        g.draw(s);
    }

    // ------------------------------------------------------------- Packages

    record Pkg(String name, Theme theme, double x, double y, double w, double h) {
        void draw(Graphics2D g) {
            g.setFont(PKG);
            int tabW = g.getFontMetrics().stringWidth(name) + 20;
            Shape tab = new Rectangle2D.Double(x, y - 22, tabW, 22);
            Shape body = new Rectangle2D.Double(x, y, w, h);
            g.setColor(theme.tint);
            g.fill(tab);
            g.fill(body);
            g.setColor(theme.border);
            g.setStroke(new BasicStroke(1.4f));
            g.draw(tab);
            g.draw(body);
            g.drawString(name, (float) (x + 10), (float) (y - 6));
        }
    }

    static Pkg around(String name, Theme t, double pad, Box... boxes) {
        double x1 = Double.MAX_VALUE, y1 = Double.MAX_VALUE, x2 = 0, y2 = 0;
        for (Box b : boxes) {
            x1 = Math.min(x1, b.x);
            y1 = Math.min(y1, b.y);
            x2 = Math.max(x2, b.right());
            y2 = Math.max(y2, b.bottom());
        }
        return new Pkg(name, t, x1 - pad, y1 - pad, x2 - x1 + 2 * pad, y2 - y1 + 2 * pad);
    }

    // ----------------------------------------------------------------- Main

    public static void main(String[] args) throws Exception {
        // ---- com.tictactoe (launchers + engine)
        Box console = new Box("TicAppConsole", ROOT).m("_+main(args: String[]): void");
        Box gui = new Box("TicAppGui", ROOT).m("_+main(args: String[]): void");
        Box web = new Box("TicAppWeb", ROOT).m("_+main(args: String[]): void");
        Box ticApp = new Box("TicApp", ROOT).m(
            "_+main(args: String[]): void",
            "_~run(ui: GameUI, args: String[], useMenu: boolean): void",
            "_-runMenu(ui: GameUI): void",
            "_-runHost(ui: GameUI, port: int): void",
            "_-runClient(ui: GameUI, host: String, port: int): void");
        Box engine = new Box("GameEngine", ROOT)
            .f("-ui: GameUI", "-preferences: GamePreferences", "-gamesPlayed: int")
            .m("+start(): void", "-chooseOptions(): GameOptions", "+play(options: GameOptions): boolean",
               "+play(first: Player, second: Player): boolean");
        Box messages = new Box("Messages", I18N).note(t("used by most classes", "usado por la mayoría de las clases"))
            .f("_-bundle: ResourceBundle")
            .m("_+get(key: String, args: Object...): String");
        Box prefs = new Box("GamePreferences", PREFS)
            .f("-file: Path")
            .m("+load(): Optional<GameOptions>", "+save(options: GameOptions): boolean", "+getFile(): Path");

        // ---- ui
        Box gameUI = new Box("GameUI", UI).stereo("interface").note("extends AutoCloseable").italic().m(
            "+promptOptions(): GameOptions",
            "+promptCell(): String",
            "+promptKeepPlaying(): boolean",
            "+promptText(prompt: String): String",
            "+showBoard(board: GameBoard): void",
            "+showMessage(message: String): void",
            "+showGoodbye(): void",
            "+promptYesNo(question: String): boolean «default»",
            "+close(): void");
        Box consoleUI = new Box("ConsoleUI", UI).f("-scan: Scanner");
        Box guiUI = new Box("GuiUI", UI).f("-frame: JFrame", "-cells: JButton[][]", "-clicks: BlockingQueue<String>");
        Box webUI = new Box("WebUI", UI).f("-server: HttpServer", "-moves: SynchronousQueue<String>", "-boardJson: String");

        // ---- core
        Box player = new Box("Player", CORE).stereo("interface").italic().m(
            "+getName(): String",
            "+getMark(): Mark",
            "+nextMove(board: GameBoard): GamePiece",
            "+onOpponentMove(move: GamePiece): void «default»",
            "+winMessage(): String «default»");
        Box userPlayer = new Box("UserPlayer", CORE)
            .f("-name: String", "-mark: Mark", "-moveSupplier: Supplier<String>", "-errorReporter: Consumer<String>")
            .m("+nextMove(board: GameBoard): GamePiece", "+winMessage(): String");
        Box computer = new Box("ComputerPlayer", CORE)
            .f("-name: String", "-mark: Mark")
            .m("+nextMove(board: GameBoard): GamePiece", "-findCompletingMove(board, target): GamePiece");
        Box board = new Box("GameBoard", CORE)
            .f("_+ROWS: int = 3", "_+COLS: int = 3", "-grid: Mark[][]")
            .m("+placePiece(piece: GamePiece): boolean",
               "+canMarkCell(cell: String): boolean",
               "+getMark(row: int, col: int): Mark",
               "+getWinningMark(): Mark",
               "+getWinningLine(): List<GamePiece>",
               "+isFull(): boolean",
               "_+toCellName(row: int, col: int): String",
               "+getRow(cell: String): int",
               "+getCol(cell: String): int",
               "+reset(): void");
        Box piece = new Box("GamePiece", CORE)
            .f("-row: int", "-col: int", "-mark: Mark")
            .m("+getRow(): int", "+getCol(): int", "+getMark(): Mark", "+isValid(): boolean");
        Box mark = new Box("Mark", CORE).stereo("enumeration").f("Empty", "Nought", "Cross").m("+toString(): String");
        Box options = new Box("GameOptions", CORE).stereo("record").f("userMark: Mark", "userStarts: boolean");
        Box winner = new Box("Winner", CORE).stereo("enumeration").f("None", "Game", "User", "Draw");

        // ---- net
        Box transport = new Box("GameTransport", NET).stereo("interface").note("extends AutoCloseable").italic().m(
            "+sendMove(piece: GamePiece): void",
            "+receiveMove(board: GameBoard, mark: Mark): GamePiece",
            "+close(): void");
        Box socket = new Box("SocketTransport", NET)
            .f("-socket: Socket", "-in: BufferedReader", "-out: PrintWriter")
            .m("_+listen(port: int): SocketTransport", "_+connect(host: String, port: int): SocketTransport");
        Box remote = new Box("RemotePlayer", NET)
            .f("-name: String", "-mark: Mark", "-transport: GameTransport", "-statusReporter: Consumer<String>")
            .m("+nextMove(board: GameBoard): GamePiece", "+onOpponentMove(move: GamePiece): void");

        Box[] all = { console, gui, web, ticApp, engine, prefs, messages, gameUI, consoleUI, guiUI, webUI, player, userPlayer,
            computer, board, piece, mark, options, winner, transport, socket, remote };
        for (Box b : all) b.size();

        // ---------------------------------------------------------- Layout
        // Top-left: ui package, launchers underneath
        gameUI.at(150, 110);
        consoleUI.at(40, 420);
        guiUI.at(consoleUI.right() + 30, 420);
        webUI.at(guiUI.right() + 30, 420);
        double launchY = 650;
        console.at(consoleUI.cx() - console.w / 2 - 10, launchY);
        gui.at(guiUI.cx() - gui.w / 2, launchY);
        web.at(webUI.cx() - web.w / 2, launchY);

        // Center: engine
        engine.at(webUI.right() + 110, 150);
        prefs.at(engine.x + 70, engine.bottom() + 130);
        messages.at(prefs.x, prefs.bottom() + 90);

        // Right: core package
        double coreX = engine.right() + 130;
        userPlayer.at(coreX, 300);
        computer.at(userPlayer.right() + 40, 300);
        player.at((userPlayer.x + computer.right()) / 2 - player.w / 2, 90);
        board.at(coreX, 530);
        piece.at(board.right() + 40, 530);
        mark.at(piece.right() + 70, 530);
        winner.at(piece.x, piece.bottom() + 40);
        options.at(mark.x, mark.bottom() + 40);
        double coreBottom = Math.max(board.bottom(), Math.max(winner.bottom(), options.bottom()));

        // Bottom right: net package; bottom center: TicApp
        double netY = coreBottom + 100;
        socket.at(coreX, netY);
        transport.at(socket.right() + 70, netY);
        remote.at(transport.right() + 110, netY);
        ticApp.at(coreX - 110 - ticApp.w, netY + 10);

        // ---------------------------------------------------------- Edges
        // implements GameUI
        for (Box impl : new Box[] { consoleUI, guiUI, webUI }) {
            double topY = gameUI.bottom() + 45;
            edge(Kind.REALIZE, impl.p('N', 0.5), pt(impl.cx(), topY), pt(gameUI.cx(), topY), gameUI.p('S', 0.5));
        }
        // launchers create their UI
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, 6, 4, console.p('N', 0.55), pt(console.x + console.w * 0.55, consoleUI.bottom()));
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, 6, 4, gui.p('N', 0.5), guiUI.p('S', 0.5));
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, 6, 4, web.p('N', 0.5), webUI.p('S', 0.5));
        // launchers call TicApp.run
        double busY = ticApp.y + ticApp.h * 0.4;
        edge(Kind.DEPEND, console.p('S', 0.5), pt(console.cx(), busY), pt(ticApp.x, busY));
        edge(Kind.DEPEND, gui.p('S', 0.5), pt(gui.cx(), busY), pt(ticApp.x, busY));
        edge(Kind.DEPEND, t("«uses» run(...)", "«usa» run(...)"), 1, -40, -6, web.p('S', 0.5), pt(web.cx(), busY), pt(ticApp.x, busY));
        // TicApp creates the engine and the socket
        double engX = Math.max(ticApp.x + 30, engine.x + 40);
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, -58, 0, pt(engX, ticApp.y), pt(engX, engine.bottom()));
        double sockY = ticApp.y + ticApp.h * 0.3;
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, -28, -6, pt(ticApp.right(), sockY), pt(socket.x, sockY));
        // engine has preferences
        edge(Kind.ASSOC, "-preferences  1", 0, 8, 0, pt(prefs.cx(), engine.bottom()), prefs.p('N', 0.5));
        // engine has a GameUI
        double uiY = engine.y + engine.h * 0.35;
        edge(Kind.ASSOC, "-ui  1", 0, -40, -6, pt(engine.x, uiY), pt(gameUI.right(), uiY));
        // engine uses players and creates a board
        double plY = Math.min(engine.y + engine.h * 0.2, player.bottom() - 15);
        edge(Kind.DEPEND, t("«uses»", "«usa»"), 0, -20, -6, pt(engine.right(), plY), pt(player.x, plY));
        double routeX = coreX - 45;
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 1, -62, -100, engine.p('E', 0.8), pt(routeX, engine.y + engine.h * 0.8),
            pt(routeX, board.y + 30), pt(board.x, board.y + 30));
        // implements Player
        double pY = player.bottom() + 45;
        edge(Kind.REALIZE, userPlayer.p('N', 0.5), pt(userPlayer.cx(), pY), pt(player.cx(), pY), player.p('S', 0.5));
        edge(Kind.REALIZE, computer.p('N', 0.5), pt(computer.cx(), pY), pt(player.cx(), pY), player.p('S', 0.5));
        double farX = Math.max(remote.right(), mark.right()) + 40;
        edge(Kind.REALIZE, remote.p('E', 0.25), pt(farX, remote.y + remote.h * 0.25), pt(farX, player.cy()),
            player.p('E', 0.5));
        // net
        double stY = socket.y + socket.h * 0.35;
        edge(Kind.REALIZE, pt(socket.right(), stY), pt(transport.x, stY));
        double trY = transport.y + transport.h * 0.35;
        edge(Kind.AGGREGATE, "-transport  1", 0, -38, -8, pt(remote.x, trY), pt(transport.right(), trY));
        // core value types
        double gridY = board.y - 20;
        edge(Kind.ASSOC, "-grid", 1, -20, -6, board.p('N', 0.8), pt(board.x + board.w * 0.8, gridY),
            pt(mark.x + mark.w * 0.5, gridY), mark.p('N', 0.5));
        double pmY = piece.y + piece.h * 0.35;
        edge(Kind.ASSOC, "-mark", 0, -18, -6, pt(piece.right(), pmY), pt(mark.x, pmY));
        edge(Kind.ASSOC, "-userMark", 0, 6, 4, options.p('N', 0.5), pt(options.cx(), mark.bottom()));

        Pkg[] pkgs = {
            around("com.tictactoe.ui", UI, 22, gameUI, consoleUI, guiUI, webUI),
            around("com.tictactoe.core", CORE, 22, player, userPlayer, computer, board, piece, mark, options, winner),
            around("com.tictactoe.net", NET, 22, transport, socket, remote),
            around("com.tictactoe.prefs", PREFS, 22, prefs),
            around("com.tictactoe.i18n", I18N, 22, messages),
        };

        // Legend under the launchers
        double legX = 40, legY = busY + 50;

        // ---------------------------------------------------------- Render
        double W = farX + 30, H = 0;
        for (Box b : all) H = Math.max(H, b.bottom());
        H = Math.max(H, legY + 130) + 30;
        BufferedImage img = new BufferedImage((int) (W * SCALE), (int) (H * SCALE), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(SCALE, SCALE);

        g.setFont(TITLE);
        g.setColor(EDGE);
        g.drawString(t("Tic-Tac-Toe — class diagram (com.tictactoe)", "Tic-Tac-Toe — diagrama de clases (com.tictactoe)"), 40, 34);

        for (Pkg p : pkgs) p.draw(g);
        for (Edge e : EDGES) drawEdge(g, e);
        for (Box b : all) b.draw(g);
        legend(g, legX, legY);
        g.dispose();

        ImageIO.write(img, "png", new File(args[0]));
        System.out.printf("wrote %s (%dx%d)%n", args[0], img.getWidth(), img.getHeight());

        // Previews on light and dark backgrounds (for checking only)
        if (args.length > 1) {
            for (String[] bg : new String[][] { { "light", "FFFFFF" }, { "dark", "1E1E1E" } }) {
                BufferedImage pv = new BufferedImage(img.getWidth() / 2, img.getHeight() / 2, BufferedImage.TYPE_INT_RGB);
                Graphics2D pg = pv.createGraphics();
                pg.setColor(new Color(Integer.parseInt(bg[1], 16)));
                pg.fillRect(0, 0, pv.getWidth(), pv.getHeight());
                pg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                pg.drawImage(img, 0, 0, pv.getWidth(), pv.getHeight(), null);
                pg.dispose();
                ImageIO.write(pv, "png", new File(args[1] + "-" + bg[0] + ".png"));
            }
        }
    }

    static void legend(Graphics2D g, double x, double y) {
        String[][] rows = {
            { "REALIZE", t("implements (interface)", "implementa (interfaz)") },
            { "ASSOC", t("has a (field)", "tiene un (campo)") },
            { "AGGREGATE", t("has a (shared, passed in)", "tiene un (compartido, recibido)") },
            { "DEPEND", t("uses / creates", "usa / crea") },
        };
        double w = 290, h = 32 + rows.length * 24;
        g.setColor(new Color(0x546E7A));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 8, 8));
        g.setFont(PKG);
        g.drawString(t("Legend", "Leyenda"), (float) (x + 12), (float) (y + 20));
        double ry = y + 42;
        for (String[] r : rows) {
            Point2D.Double a = pt(x + 16, ry - 4), b = pt(x + 96, ry - 4);
            drawEdge(g, new Edge(Kind.valueOf(r[0]), List.of(a, b), null, 0, 0, 0));
            g.setFont(MEMBER);
            g.setColor(new Color(0x546E7A));
            g.drawString(r[1], (float) (x + 112), (float) ry);
            ry += 24;
        }
        g.setFont(SMALL);
        g.drawString(t("+ public   - private   ~ package   underlined = static", "+ público   - privado   ~ paquete   subrayado = static"), (float) x, (float) (y + h + 18));
    }
}
