/*
 * Copyright 2026 JEuclid, http://jeuclid.sf.net
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.sourceforge.jeuclid.test.elements;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import net.sourceforge.jeuclid.DOMBuilder;
import net.sourceforge.jeuclid.MathMLParserSupport;
import net.sourceforge.jeuclid.layout.JEuclidView;

import org.junit.Assert;
import org.junit.Test;
import org.w3c.dom.mathml.MathMLDocument;
import org.w3c.dom.views.DocumentView;

/**
 * The menclose notations drawn as straight lines: each is drawn where MathML
 * puts it, alone and with others.
 */
public class MencloseTest {

    /** Pixels per point. */
    private static final int SCALE = 20;

    /** Space around the formula, in points. */
    private static final float PAD = 4.0f;

    /** How far into the formula an edge line may lie, in points. */
    private static final float BAND = 1.5f;

    /** The share of a row or column a line covers. */
    private static final double LINE = 0.9;

    /** The formula drawn, with its box's bounds in pixels. */
    private static final class Drawn {
        BufferedImage image;
        int left;
        int top;
        int right;
        int bottom;
    }

    private static Drawn draw(final String notation) throws Exception {
        final MathMLDocument doc = DOMBuilder.getInstance().createJeuclidDom(
                MathMLParserSupport.parseString("<math><menclose notation=\""
                        + notation + "\"><mi>x</mi></menclose></math>"));
        final JEuclidView view = (JEuclidView) ((DocumentView) doc)
                .getDefaultView();
        final float ascent = view.getAscentHeight();
        final float descent = view.getDescentHeight();
        final float width = view.getWidth();
        final Drawn d = new Drawn();
        d.image = new BufferedImage(
                (int) Math.ceil((width + 2 * MencloseTest.PAD)
                        * MencloseTest.SCALE), (int) Math
                        .ceil((ascent + descent + 2 * MencloseTest.PAD)
                                * MencloseTest.SCALE),
                BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = d.image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, d.image.getWidth(), d.image.getHeight());
        g.scale(MencloseTest.SCALE, MencloseTest.SCALE);
        view.draw(g, MencloseTest.PAD, MencloseTest.PAD + ascent);
        g.dispose();
        d.left = Math.round(MencloseTest.PAD * MencloseTest.SCALE);
        d.top = d.left;
        d.right = Math.round((MencloseTest.PAD + width) * MencloseTest.SCALE);
        d.bottom = Math.round((MencloseTest.PAD + ascent + descent)
                * MencloseTest.SCALE);
        return d;
    }

    private static boolean dark(final BufferedImage image, final int x,
            final int y) {
        final Color c = new Color(image.getRGB(x, y));
        return c.getRed() + c.getGreen() + c.getBlue() < 384;
    }

    /** Whether some row between y0 and y1 is dark across the box. */
    private static boolean row(final Drawn d, final int y0, final int y1) {
        for (int y = Math.max(0, y0); y <= y1 && y < d.image.getHeight(); y++) {
            int n = 0;
            for (int x = d.left; x < d.right; x++) {
                if (MencloseTest.dark(d.image, x, y)) {
                    n++;
                }
            }
            if (n >= MencloseTest.LINE * (d.right - d.left)) {
                return true;
            }
        }
        return false;
    }

    /** Whether some column between x0 and x1 is dark down the box. */
    private static boolean column(final Drawn d, final int x0, final int x1) {
        for (int x = Math.max(0, x0); x <= x1 && x < d.image.getWidth(); x++) {
            int n = 0;
            for (int y = d.top; y < d.bottom; y++) {
                if (MencloseTest.dark(d.image, x, y)) {
                    n++;
                }
            }
            if (n >= MencloseTest.LINE * (d.bottom - d.top)) {
                return true;
            }
        }
        return false;
    }

    private static int band() {
        return Math.round(MencloseTest.BAND * MencloseTest.SCALE);
    }

    private static boolean left(final Drawn d) {
        return MencloseTest.column(d, d.left, d.left + MencloseTest.band());
    }

    private static boolean right(final Drawn d) {
        return MencloseTest.column(d, d.right - MencloseTest.band(), d.right);
    }

    private static boolean top(final Drawn d) {
        return MencloseTest.row(d, d.top, d.top + MencloseTest.band());
    }

    private static boolean bottom(final Drawn d) {
        return MencloseTest.row(d, d.bottom - MencloseTest.band(), d.bottom);
    }

    private static boolean horizontalMiddle(final Drawn d) {
        final int middle = (d.top + d.bottom) / 2;
        return MencloseTest.row(d, middle - MencloseTest.band() / 2, middle
                + MencloseTest.band() / 2);
    }

    private static boolean verticalMiddle(final Drawn d) {
        final int middle = (d.left + d.right) / 2;
        return MencloseTest.column(d, middle - MencloseTest.band() / 2,
                middle + MencloseTest.band() / 2);
    }

    /**
     * Asserts which lines a notation draws: on the left, top, right and
     * bottom edges, and through the middle horizontally and vertically.
     */
    private static void assertLines(final String notation,
            final boolean left, final boolean top, final boolean right,
            final boolean bottom, final boolean horizontal,
            final boolean vertical) throws Exception {
        final Drawn d = MencloseTest.draw(notation);
        Assert.assertEquals(notation + ": left", left, MencloseTest.left(d));
        Assert.assertEquals(notation + ": top", top, MencloseTest.top(d));
        Assert.assertEquals(notation + ": right", right, MencloseTest.right(d));
        Assert.assertEquals(notation + ": bottom", bottom, MencloseTest
                .bottom(d));
        Assert.assertEquals(notation + ": horizontal strike", horizontal,
                MencloseTest.horizontalMiddle(d));
        Assert.assertEquals(notation + ": vertical strike", vertical,
                MencloseTest.verticalMiddle(d));
    }

    /**
     * Tests the box and edge notations.
     *
     * @throws Exception
     *             if the test fails.
     */
    @Test
    public void testEdges() throws Exception {
        MencloseTest.assertLines("box", true, true, true, true, false, false);
        MencloseTest.assertLines("left", true, false, false, false, false,
                false);
        MencloseTest.assertLines("right", false, false, true, false, false,
                false);
        MencloseTest.assertLines("top", false, true, false, false, false,
                false);
        MencloseTest.assertLines("bottom", false, false, false, true, false,
                false);
        MencloseTest.assertLines("madruwb", false, false, true, true, false,
                false);
    }

    /**
     * Tests the horizontal and vertical strikes.
     *
     * @throws Exception
     *             if the test fails.
     */
    @Test
    public void testStrikes() throws Exception {
        MencloseTest.assertLines("horizontalstrike", false, false, false,
                false, true, false);
        MencloseTest.assertLines("verticalstrike", false, false, false, false,
                false, true);
    }

    /**
     * Tests notations combined, each drawn.
     *
     * @throws Exception
     *             if the test fails.
     */
    @Test
    public void testCombined() throws Exception {
        MencloseTest.assertLines("box horizontalstrike", true, true, true,
                true, true, false);
        MencloseTest.assertLines("left right", true, false, true, false,
                false, false);
        MencloseTest.assertLines("horizontalstrike verticalstrike", false,
                false, false, false, true, true);
    }

    /**
     * Tests that a box takes room: the content does not touch its lines.
     *
     * @throws Exception
     *             if the test fails.
     */
    @Test
    public void testBoxTakesRoom() throws Exception {
        final JEuclidView plain = MencloseTest.view("horizontalstrike");
        final JEuclidView box = MencloseTest.view("box");
        Assert.assertTrue("wider", box.getWidth() > plain.getWidth());
        Assert.assertTrue("taller", box.getAscentHeight()
                + box.getDescentHeight() > plain.getAscentHeight()
                + plain.getDescentHeight());
    }

    private static JEuclidView view(final String notation) throws Exception {
        final MathMLDocument doc = DOMBuilder.getInstance().createJeuclidDom(
                MathMLParserSupport.parseString("<math><menclose notation=\""
                        + notation + "\"><mi>x</mi></menclose></math>"));
        return (JEuclidView) ((DocumentView) doc).getDefaultView();
    }
}
