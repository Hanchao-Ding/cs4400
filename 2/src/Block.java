import java.util.List;

public final class Block implements Stmt {
    public final List<Decl> decls;
    public final List<Stmt> stmts;

    public Block(List<Decl> decls, List<Stmt> stmts) {
        this.decls = List.copyOf(decls);
        this.stmts = List.copyOf(stmts);
    }
}
