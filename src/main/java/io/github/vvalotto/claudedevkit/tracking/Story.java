package io.github.vvalotto.claudedevkit.tracking;

/** Historia que se mide. */
record Story(String usId, String usTitle, int usPoints, String producto, String trackingVersion) {

    private static final String FORMAT_VERSION = "1.0";

    static Story of(String id, String title, int points, String product) {
        return new Story(id, title, points, product, FORMAT_VERSION);
    }
}
