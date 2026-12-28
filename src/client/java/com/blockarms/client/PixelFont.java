package com.blockarms.client;

import java.util.List;

/** A tiny blocky 3x5 font. Each digit of a glyph is one row, 4 = left, 2 = middle, 1 = right. */
final class PixelFont {
	private static final String LETTERS = "0123456789ABCDEFGHIKLMNOPRSU";
	private static final String[] GLYPHS = {
			"75557", "26227", "71747", "71717", "55711", "74717", "74757", "71111", "75757", "75717",
			"25755", "65656", "34443", "65556", "74647", "74644", "34553", "55755", "72227", "55655",
			"44447", "57755", "65555", "25552", "65644", "65655", "34216", "55557"};

	static float width(String text, float size) {
		return (text.length() * 4 - 1) * size;
	}

	static void text(List<Boxes.Rect> rects, String text, float x, float y, float size, float z, int color) {
		for (int i = 0; i < text.length(); i++) {
			int glyph = LETTERS.indexOf(text.charAt(i));

			if (glyph < 0) {
				continue;
			}

			for (int row = 0; row < 5; row++) {
				int bits = GLYPHS[glyph].charAt(row) - '0';

				for (int column = 0; column < 3; column++) {
					if ((bits & (4 >> column)) != 0) {
						float left = x + (i * 4 + column) * size;
						float top = y + row * size;
						rects.add(new Boxes.Rect(left, top, left + size, top + size, z, color));
					}
				}
			}
		}
	}

	private PixelFont() {
	}
}
