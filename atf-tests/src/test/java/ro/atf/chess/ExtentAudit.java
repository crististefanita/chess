package ro.atf.chess;

/** Compatibility adapter; all lifecycle, assertion and session behavior belongs to audit.ExtentAudit. */
final class ExtentAudit extends ro.atf.chess.audit.ExtentAudit {
    @Override protected Class<? extends ro.atf.chess.audit.Checks> checksType() { return Checks.class; }

    @Override protected ro.atf.chess.audit.Checks createChecks() { return new Checks(); }
}
