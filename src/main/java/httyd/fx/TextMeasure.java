package httyd.fx;

/**
 * Something that can tell how wide a piece of text is. {@link Draw#wrap} takes one as a parameter,
 * so the tests can use a fake measure (for example 10 pixels per character) without a real font.
 */
public interface TextMeasure {

    /**
     * @param text the text
     * @return its width in pixels
     */
    double width(String text);
}
