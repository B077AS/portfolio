package com.williamsolari.docs;

/** The HTML that each site wants for the parts of a page that are its own. What it gets is escaped already, except for code. */
public interface Look {

    /** The address of a page without its name: where a link from one page to another leads. */
    default String base() {
        return "/docs/";
    }

    String heading(String tag, String id);

    String headingEnd(String tag);

    /**
     * @param language such as {@code java}. Empty if the page does not say
     * @param file     the name of the file. Empty if it has none
     * @param code     as it was written, not escaped
     */
    String code(String language, String file, String code);

    /** What a link to another website has besides its address, with a space before it. */
    default String outside() {
        return "";
    }

    String table();

    String tableEnd();

    /** @param title {@code Note}, {@code Tip} or {@code Careful} */
    String note(String title);

    String noteEnd();
}
