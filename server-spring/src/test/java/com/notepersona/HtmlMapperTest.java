package com.notepersona;

import com.notepersona.mapper.HtmlMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests that problem HTML becomes readable plain text. */
class HtmlMapperTest {

    private final HtmlMapper htmlMapper = new HtmlMapper();

    @Test
    void keepsPowersAndIndexes() {
        assertThat(htmlMapper.toPlainText("<p>n &lt;= 10<sup>5</sup></p>")).isEqualTo("n <= 10^5");
        assertThat(htmlMapper.toPlainText("<p>-10<sup>-9</sup> and 2<sup>n-1</sup></p>")).isEqualTo("-10^-9 and 2^(n-1)");
        assertThat(htmlMapper.toPlainText("<p>a<sub>i</sub></p>")).isEqualTo("a_i");
        // A real GeeksforGeeks page has an empty tag like this
        assertThat(htmlMapper.toPlainText("<p>10<sup>5</sup><sup><br /></sup>1 ≤ k</p>")).isEqualTo("10^5\n1 ≤ k");
    }

    @Test
    void keepsLinesAndLists() {
        String html = "<p>First&nbsp;line</p>\n\n<p>&nbsp;</p>\n<ul>\n<li>one</li>\n<li>two</li>\n</ul><pre>a<br />b</pre>";

        assertThat(htmlMapper.toPlainText(html)).isEqualTo("First line\n\n- one\n\n- two\n\na\nb");
    }

    @Test
    void markdownStaysAsItIs() {
        String markdown = "Given $N$ and `vector<int> a`.\n\n- $1 \\leq N \\leq 10^5$";

        assertThat(htmlMapper.toPlainText(markdown)).isEqualTo(markdown);
    }

    @Test
    void missingTextIsEmpty() {
        assertThat(htmlMapper.toPlainText(null)).isEmpty();
    }
}
