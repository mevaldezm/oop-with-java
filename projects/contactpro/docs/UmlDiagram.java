import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Renders ContactPro's UML diagrams to sharp, print-ready PNGs using plain Java2D
 * (no external libraries needed).
 *
 * Regenerate the project's class diagram from the project folder:
 *
 *   java docs/UmlDiagram.java docs/contactpro-class-diagram.png
 *
 * Spanish labels:
 *
 *   java -Dlang=es docs/UmlDiagram.java docs/contactpro-class-diagram-es.png
 *
 * Generate the full bilingual book diagram set (class diagram + rotated landscape
 * copy, plus focused layers, model, and views diagrams in EN and ES):
 *
 *   java docs/UmlDiagram.java --book C:\Devel\doc\book\images\contactpro
 */
public class UmlDiagram {

    static boolean ES = "es".equals(System.getProperty("lang"));

    static String t(String en, String es) {
        return ES ? es : en;
    }

    // --------------------------------------------------------- Shared styling

    static final double CLASS_SCALE = 2.0;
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
    static final Theme VIEWS = theme(0xE3F2FD, 0x1565C0);
    static final Theme CTRL = theme(0xE0F2F1, 0x00695C);
    static final Theme SVC = theme(0xFFF8E1, 0x8D6E63);
    static final Theme REPO = theme(0xE8F5E9, 0x2E7D32);
    static final Theme MODEL = theme(0xFFF3E0, 0xE65100);

    static Theme theme(int fill, int border) {
        Color b = new Color(border);
        return new Theme(new Color(fill), b, new Color(b.getRed(), b.getGreen(), b.getBlue(), 22));
    }

    static final Graphics2D G0 = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();

    static FontMetrics fm(Font f) {
        return G0.getFontMetrics(f);
    }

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
            w = Math.max(tw + 2 * PAD + 8, 130);
            h = headerH() + compH(fields) + compH(methods);
        }
        double headerH() { return headerLines() * LINE_H + 2 * PAD; }
        double compH(List<String> l) { return l.size() * LINE_H + (l.isEmpty() ? 8 : 2 * PAD - 2); }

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
                if (raw.startsWith("_")) {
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

    enum Kind { REALIZE, EXTEND, ASSOC, COMPOSE, DEPEND }

    record Edge(Kind kind, List<Point2D.Double> pts, String label, int labelSeg, double lx, double ly) {}

    static List<Edge> edges;

    static void edge(Kind kind, String label, int labelSeg, double lx, double ly, Point2D.Double... pts) {
        edges.add(new Edge(kind, List.of(pts), label, labelSeg, lx, ly));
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
            case COMPOSE -> {
                open(g, end, ang);
                Point2D.Double start = p.get(0), next = p.get(1);
                diamond(g, start, Math.atan2(start.y - next.y, start.x - next.x), true);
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
        AffineTransform tr = new AffineTransform();
        tr.translate(at.x, at.y);
        tr.rotate(ang);
        return tr.createTransformedShape(s);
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

    static void diamond(Graphics2D g, Point2D.Double tip, double ang, boolean filled) {
        Path2D d = new Path2D.Double();
        d.moveTo(0, 0);
        d.lineTo(-9, -6);
        d.lineTo(-18, 0);
        d.lineTo(-9, 6);
        d.closePath();
        Shape s = rotated(d, tip, ang);
        g.setColor(filled ? EDGE : Color.WHITE);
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

    // ------------------------------------------------- Full Class Diagram

    static BufferedImage renderFullClassDiagram() {
        edges = new ArrayList<>();

        // ---- root
        Box app = new Box("ContactProApplication", ROOT)
            .f("_~CONTACTS_FILE: Path")
            .m("_+main(args: String[]): void", "_~parseArgs(args: String[]): Options");

        // ---- views
        Box menuOption = new Box("MenuOption", VIEWS).stereo("enumeration")
            .f("LIST", "VIEW", "ADD", "EDIT", "DELETE", "QUIT");
        Box contactView = new Box("ContactView", VIEWS).stereo("interface").italic()
            .m("+promptMenu(): MenuOption",
               "+promptContactId(): Integer",
               "+promptNewContact(): ContactDto",
               "+promptNewContact(initial: ContactDto): ContactDto «default»",
               "+promptContactChanges(current: ContactDto): ContactDto",
               "+confirmDelete(contact: ContactDto): boolean",
               "+showContacts(contacts: List<ContactDto>): void",
               "+showContact(contact: ContactDto): void",
               "+showMessage(message: String): void",
               "+showError(message: String): void",
               "+showGoodbye(): void");
        Box consoleView = new Box("ConsoleContactView", VIEWS)
            .f("-in: Scanner", "-out: PrintStream")
            .m("+showBanner(): void");
        Box swingView = new Box("SwingContactView", VIEWS)
            .f("-actions: BlockingQueue<MenuOption>", "-frame: JFrame", "-table: JTable", "-tableModel: ContactTableModel");
        Box formPanel = new Box("ContactFormPanel", VIEWS).note("extends JPanel")
            .m("~toDto(id: Integer): ContactDto", "~setReadOnly(): void");
        Box tableModel = new Box("ContactTableModel", VIEWS).note("extends AbstractTableModel")
            .f("-contacts: List<ContactDto>")
            .m("~setContacts(List<ContactDto>): void", "~getContactAt(row: int): ContactDto");
        Box icon = new Box("ContactIcon", VIEWS)
            .m("_~images(): List<Image>", "_~draw(size: int): BufferedImage");

        // ---- controllers
        Box controller = new Box("ContactController", CTRL)
            .f("-service: ContactService", "-view: ContactView")
            .m("+start(): void",
               "+handle(option: MenuOption): void",
               "+listContacts(): void",
               "+viewContact(): void",
               "+addContact(): void",
               "+editContact(): void",
               "+deleteContact(): void");

        // ---- services
        Box service = new Box("ContactService", SVC)
            .f("-repository: ContactRepository")
            .m("+create(dto: ContactDto): ContactDto",
               "+findById(id: int): Optional<ContactDto>",
               "+findAll(): List<ContactDto>",
               "+update(id: int, dto: ContactDto): ContactDto",
               "+delete(id: int): void");
        Box mapper = new Box("ContactMapper", SVC)
            .m("_~toDto(c: Contact): ContactDto",
               "_~toNewEntity(dto: ContactDto): Contact",
               "_~toUpdatedEntity(c: Contact, dto: ContactDto): Contact");
        Box notFound = new Box("ContactNotFoundException", SVC).note("extends RuntimeException")
            .f("-contactId: int")
            .m("+getContactId(): int");

        // ---- repositories
        Box repo = new Box("Repository<T, ID>", REPO).stereo("interface").italic()
            .m("+save(entity: T): T",
               "+findById(id: ID): Optional<T>",
               "+findAll(): List<T>",
               "+existsById(id: ID): boolean",
               "+deleteById(id: ID): boolean",
               "+count(): long");
        Box contactRepo = new Box("ContactRepository", REPO).stereo("interface").italic()
            .note("T = Contact, ID = Integer");
        Box memRepo = new Box("InMemoryContactRepository", REPO)
            .f("-store: Map<Integer, Contact>", "-sequence: AtomicInteger");
        Box fileRepo = new Box("FileContactRepository", REPO)
            .f("-file: Path", "-contacts: InMemoryContactRepository")
            .m("-load(): void", "-write(): void");

        // ---- models
        Box person = new Box("Person", MODEL).stereo("abstract").italic()
            .f("-id: Integer", "-firstName: String", "-lastName: String", "-email: String",
               "-phoneNumber: String", "-notes: String", "-active: boolean",
               "-createdAt: Instant", "-updatedAt: Instant")
            .m("+isNew(): boolean", "+assignId(id: int): void", t("+getters & setters", "+getters y setters"));
        Box contact = new Box("Contact", MODEL)
            .f("-jobTitle: String", "-companyName: String", "-contactType: ContactType", "-contactCategory: ContactCategory")
            .m(t("+getters & setters", "+getters y setters"));
        Box dto = new Box("ContactDto", MODEL).stereo("record")
            .f("id: Integer", "firstName: String", "lastName: String", "email: String", "phoneNumber: String",
               "notes: String", "active: boolean", "jobTitle: String", "companyName: String",
               "contactType: ContactType", "contactCategory: ContactCategory");
        Box cType = new Box("ContactType", MODEL).stereo("enumeration").f("HOME", "WORK");
        Box cCat = new Box("ContactCategory", MODEL).stereo("enumeration").f("CUSTOMER", "SUPPLIER", "CONTACT");

        Box[] all = { app, menuOption, contactView, consoleView, swingView, formPanel, tableModel, icon,
            controller, service, mapper, notFound, repo, contactRepo, memRepo, fileRepo,
            person, contact, dto, cType, cCat };
        for (Box b : all) b.size();

        // ---------------------------------------------------------- Layout
        // Left: views package
        menuOption.at(40, 130);
        contactView.at(menuOption.right() + 45, 95);
        double implY = contactView.bottom() + 65;
        consoleView.at(40, implY);
        swingView.at(consoleView.right() + 50, implY);
        double helperY = Math.max(consoleView.bottom(), swingView.bottom()) + 65;
        formPanel.at(40, helperY);
        tableModel.at(formPanel.right() + 30, helperY);
        icon.at(tableModel.right() + 30, helperY);

        double viewsRight = Math.max(contactView.right(), Math.max(swingView.right(), icon.right()));

        // Center: ContactProApplication, controllers, services
        double centerX = viewsRight + 115;
        app.at(centerX + 30, 68);
        controller.at(centerX + 20, app.bottom() + 72);
        double svcTop = controller.bottom() + 92;
        service.at(centerX + 10, svcTop);
        mapper.at(centerX - 30, service.bottom() + 58);
        notFound.at(centerX + 35, mapper.bottom() + 45);

        double centerRight = Math.max(controller.right(), Math.max(service.right(), Math.max(mapper.right(), notFound.right())));

        // Top-right: repositories package
        double repoX = centerRight + 125;
        repo.at(repoX, 95);
        contactRepo.at(repo.right() + 75, 135);
        double repoImplY = repo.bottom() + 68;
        memRepo.at(repoX, repoImplY);
        fileRepo.at(memRepo.right() + 80, repoImplY);

        // Bottom-right: models package
        double modelY = Math.max(memRepo.bottom(), fileRepo.bottom()) + 105;
        dto.at(repoX, modelY);
        contact.at(dto.right() + 55, modelY);
        cType.at(contact.x, contact.bottom() + 55);
        cCat.at(cType.right() + 30, contact.bottom() + 55);
        person.at(Math.max(contact.right(), cCat.right()) + 65, modelY);

        // ---------------------------------------------------------- Edges
        // ContactView <-> MenuOption
        double moY = menuOption.cy();
        edge(Kind.DEPEND, t("«uses»", "«usa»"), 0, -14, -6, pt(contactView.x, moY), pt(menuOption.right(), moY));

        // ConsoleContactView & SwingContactView implement ContactView
        double viewBusY = contactView.bottom() + 32;
        edge(Kind.REALIZE, consoleView.p('N', 0.5), pt(consoleView.cx(), viewBusY), pt(contactView.cx(), viewBusY), contactView.p('S', 0.5));
        edge(Kind.REALIZE, swingView.p('N', 0.5), pt(swingView.cx(), viewBusY), pt(contactView.cx(), viewBusY), contactView.p('S', 0.5));

        // SwingContactView -> ContactFormPanel, ContactTableModel, ContactIcon
        double helperBusY = swingView.bottom() + 32;
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 1, -24, -6,
            swingView.p('S', 0.25), pt(swingView.x + swingView.w * 0.25, helperBusY), pt(formPanel.cx(), helperBusY), formPanel.p('N', 0.5));
        edge(Kind.COMPOSE, "-tableModel  1", 2, 6, 4,
            swingView.p('S', 0.55), pt(swingView.x + swingView.w * 0.55, helperBusY), pt(tableModel.cx(), helperBusY), tableModel.p('N', 0.5));
        edge(Kind.DEPEND, t("«uses»", "«usa»"), 1, -10, -6,
            swingView.p('S', 0.85), pt(swingView.x + swingView.w * 0.85, helperBusY), pt(icon.cx(), helperBusY), icon.p('N', 0.5));

        // ContactProApplication wires layers
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, 8, -14, app.p('S', 0.5), pt(app.cx(), controller.y));
        double appLeftY = app.y + app.h * 0.5;
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, -24, -6, pt(app.x, appLeftY), pt(viewsRight + 22, appLeftY));
        edge(Kind.DEPEND, t("«creates»", "«crea»"), 0, -22, -6, pt(app.right(), appLeftY), pt(repoX - 22, appLeftY));

        // ContactController -> ContactView & ContactService
        double ctrlViewY = controller.y + 55;
        edge(Kind.ASSOC, "-view  1", 0, -24, -6, pt(controller.x, ctrlViewY), pt(contactView.right(), ctrlViewY));
        edge(Kind.ASSOC, "-service  1", 0, 8, 4, pt(controller.cx(), controller.bottom()), pt(controller.cx(), service.y));

        // ContactService -> ContactRepository, ContactMapper, ContactNotFoundException, ContactDto
        double srX = centerRight + 65;
        edge(Kind.ASSOC, "-repository  1", 1, -78, 0,
            service.p('E', 0.3), pt(srX, service.y + service.h * 0.3),
            pt(srX, repo.bottom() + 26), pt(contactRepo.cx() - 18, repo.bottom() + 26),
            pt(contactRepo.cx() - 18, contactRepo.bottom()));
        edge(Kind.DEPEND, t("«uses»", "«usa»"), 0, 8, 4, service.p('S', 0.35), pt(service.x + service.w * 0.35, mapper.y));
        double nfX = mapper.right() + 20;
        edge(Kind.DEPEND, t("«throws»", "«lanza»"), 1, -18, -6,
            service.p('S', 0.85), pt(service.x + service.w * 0.85, service.bottom() + 26),
            pt(nfX, service.bottom() + 26), pt(nfX, notFound.cy()), notFound.p('E', 0.5));
        double sdY = dto.y + 76;
        edge(Kind.DEPEND, t("«uses»", "«usa»"), 0, -18, -6, pt(service.right(), sdY), pt(dto.x, sdY));

        // Repositories relationships
        double crY = contactRepo.cy();
        edge(Kind.EXTEND, pt(contactRepo.x, crY), pt(repo.right(), crY));
        double rBusY = memRepo.y - 30;
        edge(Kind.REALIZE, memRepo.p('N', 0.5), pt(memRepo.cx(), rBusY), pt(contactRepo.cx() + 28, rBusY), pt(contactRepo.cx() + 28, contactRepo.bottom()));
        edge(Kind.REALIZE, fileRepo.p('N', 0.5), pt(fileRepo.cx(), rBusY), pt(contactRepo.cx() + 28, rBusY), pt(contactRepo.cx() + 28, contactRepo.bottom()));
        double fcY = memRepo.cy();
        edge(Kind.COMPOSE, "-contacts  1", 0, -34, -8, pt(fileRepo.x, fcY), pt(memRepo.right(), fcY));

        // Repository -> Contact
        double mcY = modelY - 52;
        edge(Kind.ASSOC, "-store  *", 1, 8, -6,
            memRepo.p('S', 0.65), pt(memRepo.x + memRepo.w * 0.65, mcY),
            pt(contact.cx(), mcY), contact.p('N', 0.5));

        // Models relationships
        double cpY = contact.cy();
        edge(Kind.EXTEND, pt(contact.right(), cpY), pt(person.x, cpY));
        edge(Kind.ASSOC, "-contactType", 0, -72, 4, pt(cType.cx(), contact.bottom()), cType.p('N', 0.5));
        double catBusY = contact.bottom() + 24;
        edge(Kind.ASSOC, "-contactCategory", 2, 6, 4,
            contact.p('S', 0.82), pt(contact.x + contact.w * 0.82, catBusY),
            pt(cCat.cx(), catBusY), cCat.p('N', 0.5));

        Pkg[] pkgs = {
            around("com.contactpro.views", VIEWS, 22, menuOption, contactView, consoleView, swingView, formPanel, tableModel, icon),
            around("com.contactpro.controllers", CTRL, 22, controller),
            around("com.contactpro.services", SVC, 22, service, mapper, notFound),
            around("com.contactpro.repositories", REPO, 22, repo, contactRepo, memRepo, fileRepo),
            around("com.contactpro.models", MODEL, 22, person, contact, dto, cType, cCat),
        };

        // Legend under views package
        double viewsBottom = Math.max(formPanel.bottom(), Math.max(tableModel.bottom(), icon.bottom())) + 22;
        double legX = 40, legY = viewsBottom + 36;

        double W = 0, H = 0;
        for (Pkg p : pkgs) {
            W = Math.max(W, p.x + p.w);
            H = Math.max(H, p.y + p.h);
        }
        W += 40;
        H = Math.max(H, legY + 185) + 30;

        BufferedImage img = new BufferedImage((int) (W * CLASS_SCALE), (int) (H * CLASS_SCALE), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        setupHints(g);
        g.scale(CLASS_SCALE, CLASS_SCALE);

        g.setFont(TITLE);
        g.setColor(EDGE);
        g.drawString(t("ContactPro — class diagram (com.contactpro)", "ContactPro — diagrama de clases (com.contactpro)"), 40, 36);

        for (Pkg p : pkgs) p.draw(g);
        for (Edge e : edges) drawEdge(g, e);
        for (Box b : all) b.draw(g);
        legend(g, legX, legY);
        g.dispose();
        return img;
    }

    static void legend(Graphics2D g, double x, double y) {
        String[][] rows = {
            { "EXTEND", t("extends (inheritance)", "extiende (herencia)") },
            { "REALIZE", t("implements (interface)", "implementa (interfaz)") },
            { "COMPOSE", t("composition (owns)", "composición (posee)") },
            { "ASSOC", t("has a (field)", "tiene un (campo)") },
            { "DEPEND", t("uses / creates", "usa / crea") },
        };
        double w = 300, h = 32 + rows.length * 24;
        g.setColor(EDGE);
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 8, 8));
        g.setFont(PKG);
        g.drawString(t("Legend", "Leyenda"), (float) (x + 12), (float) (y + 20));
        double ry = y + 42;
        for (String[] r : rows) {
            Point2D.Double a = pt(x + 16, ry - 4), b = pt(x + 96, ry - 4);
            drawEdge(g, new Edge(Kind.valueOf(r[0]), List.of(a, b), null, 0, 0, 0));
            g.setFont(MEMBER);
            g.setColor(EDGE);
            g.drawString(r[1], (float) (x + 112), (float) ry);
            ry += 24;
        }
        g.setFont(SMALL);
        g.drawString(t("+ public   - private   ~ package   underlined = static",
                       "+ público   - privado   ~ paquete   subrayado = static"),
                     (float) x, (float) (y + h + 18));
    }

    static BufferedImage rotate90CCW(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        g.translate(0, w);
        g.rotate(-Math.PI / 2);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return dst;
    }

    // ----------------------------------------- Focused Book Figures (3x)

    static final double BOOK_SCALE = 3.0;
    static final Color B_INK = new Color(0x263238);
    static final Color B_LINE = new Color(0x37474F);
    static final Color B_CLASS = new Color(0xE3EDFB);
    static final Color B_BASE = new Color(0xC9DCF8);
    static final Color B_IFACE = new Color(0xE3F1E5);
    static final Color B_ENUM = new Color(0xFCF0D2);
    static final Color B_SWING = new Color(0xECEFF1);
    static final Color B_GEN = new Color(0x1A56A8);
    static final Color B_REAL = new Color(0x2E7D32);
    static final Color B_AGG = new Color(0xB26A00);
    static final Color B_ASSOC = new Color(0x37474F);
    static final Color B_DEP = new Color(0x78909C);
    static final Font B_TEXT = new Font("SansSerif", Font.PLAIN, 12);
    static final Font B_BOLD = new Font("SansSerif", Font.BOLD, 12);
    static final Font B_BOLD_I = new Font("SansSerif", Font.BOLD | Font.ITALIC, 12);
    static final Font B_SMALL_I = new Font("SansSerif", Font.ITALIC, 10);
    static final int B_ROW = 18, B_PAD = 7;

    interface BookDrawing { void draw(Graphics2D g); }

    static void saveBookFigure(Path out, int w, int h, BookDrawing drawing) throws Exception {
        BufferedImage img = new BufferedImage((int) (w * BOOK_SCALE), (int) (h * BOOK_SCALE), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        setupHints(g);
        g.scale(BOOK_SCALE, BOOK_SCALE);
        drawing.draw(g);
        g.dispose();
        ImageIO.write(img, "png", out.toFile());
        System.out.printf("wrote %s (%dx%d)%n", out, img.getWidth(), img.getHeight());
    }

    static void drawLayersFigure(Graphics2D g) {
        double top = 100, bodyH = 160, w = 175;
        double[] xs = { 10, 225, 440, 655 };
        Rectangle2D views = bPkg(g, xs[0], top, w, bodyH, "views", t("View", "Vista"),
            List.of("ContactView", "ConsoleContactView", "SwingContactView", "ContactFormPanel",
                    "ContactTableModel", "ContactIcon", "MenuOption"));
        Rectangle2D controllers = bPkg(g, xs[1], top, w, bodyH, "controllers", t("Controller", "Controlador"),
            List.of("ContactController"));
        Rectangle2D services = bPkg(g, xs[2], top, w, bodyH, "services", t("Model: rules", "Modelo: reglas"),
            List.of("ContactService", "ContactMapper", "ContactNotFoundException"));
        Rectangle2D repositories = bPkg(g, xs[3], top, w, bodyH, "repositories",
            t("Model: storage", "Modelo: almacenamiento"),
            List.of("Repository<T, ID>", "ContactRepository", "InMemoryContactRepository", "FileContactRepository"));
        Rectangle2D models = bPkg(g, 10, 320, 820, 50, "models", t("Model: data", "Modelo: datos"),
            List.of("Person,  Contact,  ContactType,  ContactCategory,  ContactDto"));

        Rectangle2D app = bCls(g, B_CLASS, 335, 10, 180, null, "ContactProApplication", false, List.of(), null);
        double bus = 72;
        bLine(g, B_DEP, true, pt(app.getCenterX(), app.getMaxY()), pt(app.getCenterX(), bus));
        bLine(g, B_DEP, true, pt(xs[0] + w / 2, bus), pt(xs[3] + w / 2, bus));
        for (double x : xs) {
            bDepend(g, pt(x + w / 2, bus), pt(x + w / 2, top - 18));
        }
        bLabel(g, t("«create»", "«crea»"), app.getCenterX() + 40, bus - 9);

        double y = top + 95;
        bDepend(g, pt(controllers.getX(), y), pt(views.getMaxX(), y));
        bDepend(g, pt(controllers.getMaxX(), y), pt(services.getX(), y));
        bDepend(g, pt(services.getMaxX(), y), pt(repositories.getX(), y));
        for (Rectangle2D r : List.of(views, controllers, services, repositories)) {
            double x = r == views ? r.getCenterX() + 40 : r.getCenterX();
            bDepend(g, pt(x, r.getMaxY()), pt(x, models.getY() + 18));
        }
    }

    static void drawModelFigure(Graphics2D g) {
        Rectangle2D repository = bCls(g, B_IFACE, 10, 10, 210, "interface", "Repository<T, ID>", true,
            List.of(), List.of("+ save(T): T", "+ findById(ID): Optional<T>", "+ findAll(): List<T>",
                               "+ existsById(ID): boolean", "+ deleteById(ID): boolean", "+ count(): long"));
        Rectangle2D contactRepository = bCls(g, B_IFACE, 10, 220, 210, "interface", "ContactRepository", true,
            List.of(), null);
        Rectangle2D service = bCls(g, B_CLASS, 250, 10, 250, null, "ContactService", false,
            List.of("- repository: ContactRepository"),
            List.of("+ create(ContactDto): ContactDto", "+ findById(int): Optional<ContactDto>",
                    "+ findAll(): List<ContactDto>", "+ update(int, ContactDto): ContactDto", "+ delete(int): void"));
        Rectangle2D dto = bCls(g, B_CLASS, 530, 10, 220, "record", "ContactDto", false,
            List.of("id: Integer", "firstName: String", "lastName: String", "email: String",
                    t("… 5 more components", "… 5 componentes más"),
                    "contactType: ContactType", "contactCategory: ContactCategory"), null);

        Rectangle2D memory = bCls(g, B_CLASS, 10, 320, 210, null, "InMemoryContactRepository", false,
            List.of("- store: Map<Integer, Contact>", "- sequence: AtomicInteger"), null);
        Rectangle2D file = bCls(g, B_CLASS, 250, 320, 260, null, "FileContactRepository", false,
            List.of("- file: Path", "- contacts: InMemoryContactRepository"),
            List.of("+ FileContactRepository(Path)", "- load(): void", "- write(): void"));

        Rectangle2D person = bCls(g, B_BASE, 10, 500, 210, "abstract", "Person", true,
            List.of("- id: Integer", "- firstName: String", "- lastName: String", "- email: String",
                    t("… 5 more attributes", "… 5 atributos más")),
            List.of("+ isNew(): boolean", "+ assignId(int): void", t("+ getters and setters", "+ getters y setters")));
        Rectangle2D contact = bCls(g, B_CLASS, 250, 500, 260, null, "Contact", false,
            List.of("- contactType: ContactType", "- contactCategory: ContactCategory",
                    "- jobTitle: String", "- companyName: String"),
            List.of(t("+ getters and setters", "+ getters y setters")));
        Rectangle2D type = bCls(g, B_ENUM, 540, 500, 210, "enumeration", "ContactType", false,
            List.of("HOME", "WORK"), null);
        Rectangle2D category = bCls(g, B_ENUM, 540, 610, 210, "enumeration", "ContactCategory", false,
            List.of("CUSTOMER", "SUPPLIER", "CONTACT"), null);

        bGeneralize(g, pt(repository.getCenterX(), contactRepository.getY()), pt(repository.getCenterX(), repository.getMaxY()));
        g.setFont(B_SMALL_I);
        g.setColor(B_GEN);
        g.drawString("T = Contact, ID = Integer", (float) (repository.getCenterX() + 6),
            (float) ((repository.getMaxY() + contactRepository.getY()) / 2 + 4));

        double bus = 295;
        bLine(g, B_REAL, true, pt(memory.getCenterX(), memory.getY()), pt(memory.getCenterX(), bus),
            pt(file.getCenterX(), bus), pt(file.getCenterX(), file.getY()));
        bRealize(g, pt(contactRepository.getCenterX() + 40, bus), pt(contactRepository.getCenterX() + 40, contactRepository.getMaxY()));

        double cy = memory.getY() + 50;
        bCompose(g, pt(file.getX(), cy), pt(memory.getMaxX(), cy));
        bText(g, "1", B_TEXT, memory.getMaxX() + 4, cy - 12);

        double sx = service.getX() + 40;
        bAssoc(g, pt(sx, service.getMaxY()), pt(sx, contactRepository.getCenterY()),
            pt(contactRepository.getMaxX(), contactRepository.getCenterY()));
        bDepend(g, pt(service.getMaxX(), service.getY() + 60), pt(dto.getX(), service.getY() + 60));

        double hy = 478;
        bAssoc(g, pt(memory.getCenterX() + 60, memory.getMaxY()), pt(memory.getCenterX() + 60, hy),
            pt(contact.getCenterX(), hy), pt(contact.getCenterX(), contact.getY()));
        bText(g, "*", B_TEXT, contact.getCenterX() + 6, contact.getY() - 6);

        bGeneralize(g, pt(contact.getX(), person.getY() + 60), pt(person.getMaxX(), person.getY() + 60));
        bAssoc(g, pt(contact.getMaxX(), type.getCenterY()), pt(type.getX(), type.getCenterY()));
        bAssoc(g, pt(contact.getMaxX(), contact.getMaxY() - 12), pt(category.getX() - 15, contact.getMaxY() - 12),
            pt(category.getX() - 15, category.getCenterY()), pt(category.getX(), category.getCenterY()));
    }

    static void drawViewsFigure(Graphics2D g) {
        Rectangle2D controller = bCls(g, B_CLASS, 10, 10, 225, null, "ContactController", false,
            List.of("- service: ContactService", "- view: ContactView"),
            List.of("+ start(): void", "+ handle(MenuOption): void", "+ listContacts(): void", "+ viewContact(): void",
                    "+ addContact(): void", "+ editContact(): void", "+ deleteContact(): void"));
        Rectangle2D view = bCls(g, B_IFACE, 260, 10, 345, "interface", "ContactView", true, List.of(),
            List.of("+ promptMenu(): MenuOption",
                    "+ promptContactId(): Integer",
                    "+ promptNewContact(): ContactDto",
                    "+ promptNewContact(ContactDto): ContactDto «default»",
                    "+ promptContactChanges(ContactDto): ContactDto",
                    "+ confirmDelete(ContactDto): boolean",
                    "+ showContacts(List<ContactDto>): void",
                    "+ showContact(ContactDto): void",
                    "+ showMessage(String): void",
                    "+ showError(String): void",
                    "+ showGoodbye(): void"));
        Rectangle2D menu = bCls(g, B_ENUM, 635, 10, 145, "enumeration", "MenuOption", false,
            List.of("LIST", "VIEW", "ADD", "EDIT", "DELETE", "QUIT"), null);
        Rectangle2D service = bCls(g, B_CLASS, 10, 320, 225, null, "ContactService", false, List.of(), null);

        Rectangle2D console = bCls(g, B_CLASS, 260, 340, 220, null, "ConsoleContactView", false,
            List.of("- in: Scanner", "- out: PrintStream"), List.of("+ showBanner(): void"));
        Rectangle2D swing = bCls(g, B_CLASS, 510, 340, 270, null, "SwingContactView", false,
            List.of("- actions: BlockingQueue<MenuOption>", "- frame: JFrame", "- tableModel: ContactTableModel"), null);
        Rectangle2D form = bCls(g, B_CLASS, 260, 500, 220, null, "ContactFormPanel", false, List.of(), null);
        Rectangle2D tableModel = bCls(g, B_CLASS, 550, 500, 230, null, "ContactTableModel", false, List.of(), null);
        Rectangle2D jpanel = bCls(g, B_SWING, 260, 600, 220, "Swing", "JPanel", false, List.of(), null);
        Rectangle2D abstractModel = bCls(g, B_SWING, 550, 600, 230, "Swing", "AbstractTableModel", true, List.of(), null);

        double vy = view.getY() + 70;
        bAssoc(g, pt(controller.getMaxX(), vy), pt(view.getX(), vy));
        bAssoc(g, pt(controller.getCenterX(), controller.getMaxY()), pt(controller.getCenterX(), service.getY()));
        bDepend(g, pt(view.getMaxX(), menu.getY() + 60), pt(menu.getX(), menu.getY() + 60));

        double bus = 315;
        bLine(g, B_REAL, true, pt(console.getCenterX(), console.getY()), pt(console.getCenterX(), bus),
            pt(swing.getCenterX(), bus), pt(swing.getCenterX(), swing.getY()));
        bRealize(g, pt(view.getCenterX(), bus), pt(view.getCenterX(), view.getMaxY()));

        bCompose(g, pt(tableModel.getCenterX(), swing.getMaxY()), pt(tableModel.getCenterX(), tableModel.getY()));
        double fy = 475;
        bDepend(g, pt(swing.getX() + 30, swing.getMaxY()), pt(swing.getX() + 30, fy), pt(form.getCenterX(), fy),
            pt(form.getCenterX(), form.getY()));
        bLabel(g, t("«create»", "«crea»"), (swing.getX() + 30 + form.getCenterX()) / 2, fy - 9);

        bGeneralize(g, pt(form.getCenterX(), form.getMaxY()), pt(form.getCenterX(), jpanel.getY()));
        bGeneralize(g, pt(tableModel.getCenterX(), tableModel.getMaxY()), pt(tableModel.getCenterX(), abstractModel.getY()));
    }

    // ---- Book-figure primitives

    static Rectangle2D bPkg(Graphics2D g, double x, double y, double w, double bodyH, String name, String note, List<String> classes) {
        FontMetrics fm = g.getFontMetrics(B_BOLD);
        double tabW = fm.stringWidth(name) + 20, tabH = 18;
        Rectangle2D tab = new Rectangle2D.Double(x, y - tabH, tabW, tabH);
        Rectangle2D body = new Rectangle2D.Double(x, y, w, bodyH);
        for (Rectangle2D r : List.of(tab, body)) {
            g.setColor(r == tab ? B_CLASS : Color.WHITE);
            g.fill(r);
            g.setColor(B_LINE);
            g.setStroke(new BasicStroke(1.3f));
            g.draw(r);
        }
        bText(g, name, B_BOLD, x + 10, y - 5);
        if (classes.size() == 1 && bodyH < 60) {
            bText(g, note, B_SMALL_I, x + 10, y + 20);
            bText(g, classes.get(0), B_TEXT, x + 10, y + 38);
        } else {
            bText(g, note, B_SMALL_I, x + 10, y + 18);
            bRows(g, classes, x, y + 20);
        }
        return new Rectangle2D.Double(x, y - tabH, w, bodyH + tabH);
    }

    static Rectangle2D bCls(Graphics2D g, Color fill, double x, double y, double w, String stereo, String name,
                            boolean italic, List<String> fields, List<String> methods) {
        double header = stereo != null ? 40 : 28;
        double fieldsH = fields.isEmpty() ? 10 : fields.size() * B_ROW + 2 * B_PAD - 4;
        double methodsH = methods == null ? 0 : methods.size() * B_ROW + 2 * B_PAD - 4;
        Rectangle2D r = new Rectangle2D.Double(x, y, w, header + fieldsH + methodsH);
        g.setColor(Color.WHITE);
        g.fill(r);
        g.setColor(fill);
        g.fill(new Rectangle2D.Double(x + 0.7, y + 0.7, w - 1.4, header - 0.7));
        g.setColor(B_LINE);
        g.setStroke(new BasicStroke(1.3f));
        g.draw(r);
        if (stereo != null) {
            bCentered(g, "«" + stereo + "»", B_SMALL_I, x + w / 2, y + 13);
            bCentered(g, name, italic ? B_BOLD_I : B_BOLD, x + w / 2, y + 28);
        } else {
            bCentered(g, name, italic ? B_BOLD_I : B_BOLD, x + w / 2, y + header / 2);
        }
        g.setStroke(new BasicStroke(1f));
        g.setColor(B_LINE);
        g.draw(new Line2D.Double(x, y + header, x + w, y + header));
        bRows(g, fields, x, y + header);
        if (methods != null) {
            double my = y + header + fieldsH;
            g.setColor(B_LINE);
            g.draw(new Line2D.Double(x, my, x + w, my));
            bRows(g, methods, x, my);
        }
        return r;
    }

    static void bRows(Graphics2D g, List<String> rows, double x, double top) {
        FontMetrics fm = g.getFontMetrics(B_TEXT);
        double y = top + B_PAD - 2 + fm.getAscent();
        for (String s : rows) {
            bText(g, s, B_TEXT, x + 8, y);
            y += B_ROW;
        }
    }

    static void bText(Graphics2D g, String s, Font f, double x, double baseline) {
        g.setFont(f);
        g.setColor(B_INK);
        g.drawString(s, (float) x, (float) baseline);
    }

    static void bCentered(Graphics2D g, String s, Font f, double cx, double cy) {
        g.setFont(f);
        g.setColor(B_INK);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0), (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0));
    }

    static void bLabel(Graphics2D g, String s, double cx, double cy) {
        g.setFont(B_SMALL_I);
        FontMetrics fm = g.getFontMetrics();
        double w = fm.stringWidth(s) + 6, h = fm.getHeight();
        g.setColor(Color.WHITE);
        g.fill(new Rectangle2D.Double(cx - w / 2, cy - h / 2 - 2, w, h));
        bCentered(g, s, B_SMALL_I, cx, cy - 2);
    }

    static void bLine(Graphics2D g, Color c, boolean dashed, Point2D.Double... pts) {
        g.setColor(c);
        g.setStroke(dashed
            ? new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 5, 4 }, 0)
            : new BasicStroke(1.3f));
        Path2D path = new Path2D.Double();
        path.moveTo(pts[0].x, pts[0].y);
        for (int i = 1; i < pts.length; i++) path.lineTo(pts[i].x, pts[i].y);
        g.draw(path);
        g.setStroke(new BasicStroke(1.3f));
    }

    static void bOpenHead(Graphics2D g, Color c, Point2D.Double tip, double ang) {
        Path2D h = new Path2D.Double();
        h.moveTo(-11, -6);
        h.lineTo(0, 0);
        h.lineTo(-11, 6);
        g.setColor(c);
        g.setStroke(new BasicStroke(1.3f));
        g.draw(rotated(h, tip, ang));
    }

    static void bHollowTriangle(Graphics2D g, Color c, Point2D.Double tip, double ang) {
        Path2D h = new Path2D.Double();
        h.moveTo(0, 0);
        h.lineTo(-14, -8);
        h.lineTo(-14, 8);
        h.closePath();
        Shape s = rotated(h, tip, ang);
        g.setColor(Color.WHITE);
        g.fill(s);
        g.setColor(c);
        g.setStroke(new BasicStroke(1.3f));
        g.draw(s);
    }

    static void bGeneralize(Graphics2D g, Point2D.Double... pts) {
        bLine(g, B_GEN, false, pts);
        Point2D.Double a = pts[pts.length - 2], b = pts[pts.length - 1];
        bHollowTriangle(g, B_GEN, b, Math.atan2(b.y - a.y, b.x - a.x));
    }

    static void bRealize(Graphics2D g, Point2D.Double... pts) {
        bLine(g, B_REAL, true, pts);
        Point2D.Double a = pts[pts.length - 2], b = pts[pts.length - 1];
        bHollowTriangle(g, B_REAL, b, Math.atan2(b.y - a.y, b.x - a.x));
    }

    static void bDepend(Graphics2D g, Point2D.Double... pts) {
        bLine(g, B_DEP, true, pts);
        Point2D.Double a = pts[pts.length - 2], b = pts[pts.length - 1];
        bOpenHead(g, B_DEP, b, Math.atan2(b.y - a.y, b.x - a.x));
    }

    static void bAssoc(Graphics2D g, Point2D.Double... pts) {
        bLine(g, B_ASSOC, false, pts);
        Point2D.Double a = pts[pts.length - 2], b = pts[pts.length - 1];
        bOpenHead(g, B_ASSOC, b, Math.atan2(b.y - a.y, b.x - a.x));
    }

    static void bCompose(Graphics2D g, Point2D.Double whole, Point2D.Double part) {
        bLine(g, B_AGG, false, whole, part);
        Path2D d = new Path2D.Double();
        d.moveTo(0, 0);
        d.lineTo(-9, -6);
        d.lineTo(-18, 0);
        d.lineTo(-9, 6);
        d.closePath();
        Shape s = rotated(d, whole, Math.atan2(whole.y - part.y, whole.x - part.x));
        g.setColor(B_AGG);
        g.fill(s);
        g.draw(s);
        bOpenHead(g, B_AGG, part, Math.atan2(part.y - whole.y, part.x - whole.x));
    }

    static void setupHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ----------------------------------------------------------------- Main

    public static void main(String[] args) throws Exception {
        if (args.length >= 2 && "--book".equals(args[0])) {
            Path dir = Path.of(args[1]);
            Files.createDirectories(dir);
            for (String lang : new String[] { "en", "es" }) {
                ES = "es".equals(lang);
                BufferedImage full = renderFullClassDiagram();
                Path fullPath = dir.resolve("class-diagram-" + lang + ".png");
                ImageIO.write(full, "png", fullPath.toFile());
                System.out.printf("wrote %s (%dx%d)%n", fullPath, full.getWidth(), full.getHeight());

                BufferedImage rot = rotate90CCW(full);
                Path rotPath = dir.resolve("class-diagram-" + lang + "-rot.png");
                ImageIO.write(rot, "png", rotPath.toFile());
                System.out.printf("wrote %s (%dx%d)%n", rotPath, rot.getWidth(), rot.getHeight());

                saveBookFigure(dir.resolve("layers-" + lang + ".png"), 840, 382, UmlDiagram::drawLayersFigure);
                saveBookFigure(dir.resolve("model-" + lang + ".png"), 760, 724, UmlDiagram::drawModelFigure);
                saveBookFigure(dir.resolve("views-" + lang + ".png"), 790, 662, UmlDiagram::drawViewsFigure);
            }
            return;
        }

        String out = args.length > 0 ? args[0] : "docs/contactpro-class-diagram.png";
        Path outPath = Path.of(out);
        if (outPath.getParent() != null) {
            Files.createDirectories(outPath.getParent());
        }
        BufferedImage img = renderFullClassDiagram();
        ImageIO.write(img, "png", outPath.toFile());
        System.out.printf("wrote %s (%dx%d)%n", outPath, img.getWidth(), img.getHeight());
    }
}
